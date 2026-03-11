package com.jpmc.midascore;

import org.springframework.stereotype.Component;
import org.testcontainers.shaded.org.apache.commons.io.IOUtils;

import java.io.InputStream;

@Component
public class FileLoader {
    public String[] loadStrings(String path) {
        try {
            InputStream inputStream = this.getClass().getResourceAsStream(path);
            String fileText = IOUtils.toString(inputStream, "UTF-8");
            // Split explicitly on common line endings to be robust across OSes and mixed line endings.
            return fileText.split("\r\n|\r|\n");
        } catch (Exception e) {
            return null;
        }
    }
}
