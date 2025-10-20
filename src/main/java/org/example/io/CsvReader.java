package org.example.io;

import org.apache.commons.csv.*;
import org.example.domain.BaseRecord;

import java.io.BufferedReader;
import java.io.FileReader;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Lector CSV genérico:
 * - Soporta delimitador configurable (p. ej. ';')
 * - Respeta comillas dobles y saltos de línea dentro de campos
 * - Usa cabecera del archivo para referenciar columnas por nombre
 *
 * @param <T> Tu POJO que implementa BaseRecord
 */
public class CsvReader<T extends BaseRecord> {

    private final char delimiter;
    private final Charset charset;

    /**
     * @param delimiter delimitador (p. ej. ';')
     * @param charset   p. ej. UTF-8
     */
    public CsvReader(char delimiter, Charset charset) {
        this.delimiter = delimiter;
        this.charset = charset;
    }

    /**
     * @param path ruta del CSV
     * @param mapper función que mapea un CSVRecord a tu POJO T
     */
    public List<T> read(String path, Function<CSVRecord, T> mapper) throws Exception {
        List<T> out = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(path, charset));
             CSVParser parser = CSVFormat.DEFAULT
                     .withDelimiter(delimiter)
                     .withFirstRecordAsHeader()
                     .withTrim()
                     .withQuote('"')
                     .withIgnoreEmptyLines()
                     .parse(br)) {
            for (CSVRecord r : parser) {
                out.add(mapper.apply(r)); // Aquí adaptas nombres de columnas a tus campos
            }
        }
        return out;
    }
}
