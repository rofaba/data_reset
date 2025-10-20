package org.example.io;

// io/CsvWriter.java
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.nio.charset.Charset;
import java.util.List;

/**
 * Escritor CSV genérico:
 * - Requiere lista de cabeceras y filas (cada fila = lista de valores en orden)
 * - No impone un POJO, tú decides cómo proyectar tus objetos a celdas
 */
public class CsvWriter {

    private final char delimiter;
    private final Charset charset;

    public CsvWriter(char delimiter, Charset charset) {
        this.delimiter = delimiter;
        this.charset = charset;
    }

    public void write(String path, List<String> headers, List<List<Object>> rows) throws Exception {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(path, charset));
             CSVPrinter printer = new CSVPrinter(bw,
                     CSVFormat.DEFAULT
                             .withDelimiter(delimiter)
                             .withHeader(headers.toArray(new String[0])))) {
            for (List<Object> row : rows) {
                printer.printRecord(row);
            }
        }
    }
}
