package org.example.io;

// io/TextWriter.java

import org.example.util.FileUtils;

import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;

/** Útil para logs/resúmenes en texto plano. */
public class TextWriter {
    private final Charset charset;

    public TextWriter(Charset charset) { this.charset = charset; }

    public void write(String path, String content) throws Exception {
        FileUtils.ensureParentDir(path);
        Files.writeString(Path.of(path), content, charset);
    }
}
