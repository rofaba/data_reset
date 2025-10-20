package org.example;

import org.apache.commons.csv.CSVRecord;
import org.example.domain.BaseRecord;
import org.example.io.CsvReader;
import org.example.service.Merger;
import org.example.service.Processor;
import org.example.util.FileUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
import java.nio.charset.StandardCharsets;
import org.example.io.CsvWriter;
import org.example.io.JsonWriter;
import org.example.io.TextWriter;

    /**
     * Cómo usar:
     * 1) Crea tus POJOs concretos que implementen BaseRecord (p.ej. UserEvent, ErrorLog).
     * 2) Define mapper(s) de CSVRecord -> tu POJO.
     * 3) Lee archivos con CsvReader.
     * 4) Unifica con Merger (si procede).
     * 5) Procesa con Processor (contar, agrupar, ratios, DTOs).
     * 6) Escribe resultados (JSON/CSV/TXT).
     */
    public class Main {
        public static void main(String[] args) {
            // Ejemplo de valores por defecto; pásalos por args si quieres parametrizar.
            String inputA = args.length > 0 ? args[0] : "input_a.csv";
            String inputB = args.length > 1 ? args[1] : "input_b.csv";
            String outJson = args.length > 2 ? args[2] : "out/report.json";
            String outCsv  = args.length > 3 ? args[3] : "out/report.csv";
            char delimiter = ';';

            try {
                FileUtils.assertFileExists(inputA);
                // inputB podría ser opcional según el caso
                if (new java.io.File(inputB).exists()) FileUtils.assertFileExists(inputB);

                // =======================
                // 1) Define tus clases y mappers
                // =======================
                // EJEMPLO: POJO simple in situ (normalmente lo pondrías en /domain)
                class Item implements BaseRecord {
                    String key;       // p.ej. appName, categoría, etc.
                    String field1;    // libre
                    String field2;    // libre
                    // getters/setters si los necesitas
                }

                // Mapper de CSVRecord -> Item para input A
                Function<CSVRecord, Item> mapA = r -> {
                    Item it = new Item();
                    // Ajusta estos nombres a las cabeceras reales del CSV
                    it.key    = r.get("key");
                    it.field1 = r.get("field1");
                    it.field2 = r.get("field2");
                    return it;
                };

                // Mapper de CSVRecord -> Item para input B (si tiene esquema distinto, adáptalo)
                Function<CSVRecord, Item> mapB = r -> {
                    Item it = new Item();
                    it.key    = r.get("key");      // o "appName", etc.
                    it.field1 = r.get("valueA");
                    it.field2 = r.get("valueB");
                    return it;
                };

                // =======================
                // 2) Lectura
                // =======================
                CsvReader<Item> reader = new CsvReader<>(delimiter, StandardCharsets.UTF_8);
                List<Item> listA = reader.read(inputA, mapA);
                List<Item> listB = new java.io.File(inputB).exists()
                        ? reader.read(inputB, mapB)
                        : List.of();

                // =======================
                // 3) Unificación (si procede)
                // =======================
                Merger merger = new Merger();
                List<Item> unified = merger.merge(listA, listB);

                // =======================
                // 4) Procesamiento genérico
                // =======================
                Processor processor = new Processor();

                // 4.1 Contar por clave (p.ej. cuántos registros por key)
                Map<String, Long> countByKey = processor.countBy(unified, it -> it.key);

                // 4.2 Agrupar por clave para operar más adelante
                Map<String, List<Item>> grouped = processor.groupBy(unified, it -> it.key);

                // 4.3 Proyección a DTO de salida (define tu DTO aquí mismo o en /domain)
                class SummaryDTO {
                    public String key;
                    public long total;
                    public String note; // ejemplo
                    SummaryDTO(String key, long total) { this.key = key; this.total = total; }
                }

                List<SummaryDTO> summary = new ArrayList<>();
                for (var e : countByKey.entrySet()) {
                    SummaryDTO dto = new SummaryDTO(e.getKey(), e.getValue());
                    dto.note = "grupos=" + grouped.getOrDefault(e.getKey(), List.of()).size();
                    summary.add(dto);
                }

                // =======================
                // 5) Salida JSON y CSV
                // =======================
                new JsonWriter().write(summary, outJson);

                // Para CSV, proyecta cada DTO a lista de columnas en orden
                var headers = List.of("key", "total", "note");
                var rows = new ArrayList<List<Object>>();
                for (SummaryDTO s : summary) {
                    rows.add(List.of(s.key, s.total, s.note));
                }
                new CsvWriter(delimiter, StandardCharsets.UTF_8).write(outCsv, headers, rows);

                // =======================
                // 6) Mensajes por consola
                // =======================
                System.out.println("Registros A: " + listA.size());
                System.out.println("Registros B: " + listB.size());
                System.out.println("Unificados : " + unified.size());
                System.out.println("Claves     : " + countByKey.size());
                System.out.println("JSON       : " + outJson);
                System.out.println("CSV        : " + outCsv);

                // =======================
                // 7) (Opcional) Resumen TXT
                // =======================
                StringBuilder sb = new StringBuilder("RESUMEN\n");
                countByKey.entrySet().stream()
                        .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                        .limit(10)
                        .forEach(e -> sb.append(e.getKey()).append(": ").append(e.getValue()).append('\n'));
                new TextWriter(StandardCharsets.UTF_8).write("out/summary.txt", sb.toString());

            } catch (Exception ex) {
                System.err.println("Error: " + ex.getMessage());
                ex.printStackTrace();
                System.exit(1);
            }
        }
    }

}