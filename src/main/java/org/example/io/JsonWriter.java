package org.example.io;

// io/JsonWriter.java


import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.example.pipeline.util.FileUtils;

public class JsonWriter {
    private final ObjectMapper mapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT); // pretty

    public void write(Object data, String outputPath) throws Exception {
        FileUtils.ensureParentDir(outputPath);
        mapper.writeValue(new java.io.File(outputPath), data);
    }
}
