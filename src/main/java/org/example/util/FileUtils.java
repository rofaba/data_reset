package org.example.util;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public final class FileUtils {
    private FileUtils() {}

    public static Charset UTF8 = StandardCharsets.UTF_8;

    /** Garantiza que exista el directorio padre antes de escribir un archivo. */
    public static void ensureParentDir(String outPath) throws Exception {
        Path p = Path.of(outPath);
        Path parent = p.getParent();
        if (parent != null) Files.createDirectories(parent);
    }

    /** Valida existencia de archivo de entrada. Lanza excepción si no existe. */
    public static void assertFileExists(String path) throws Exception {
        if (!Files.exists(Path.of(path))) {
            throw new IllegalArgumentException("No existe el archivo: " + path);
        }
    }
}
