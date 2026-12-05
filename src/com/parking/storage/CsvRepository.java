package com.parking.storage;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Template-method base class for CSV file storage.
 * Subclasses only describe how one object maps to and from a row of fields.
 */
public abstract class CsvRepository<T> implements Repository<T> {

    private final Path file;
    private final String header;

    protected CsvRepository(Path file, String header) {
        this.file = file;
        this.header = header;
    }

    protected abstract String[] toFields(T item);

    protected abstract T fromFields(String[] fields);

    @Override
    public List<T> loadAll() throws IOException {
        List<T> out = new ArrayList<>();
        if (!Files.exists(file)) return out;
        try (BufferedReader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line = r.readLine(); // header
            while ((line = r.readLine()) != null) {
                if (line.isBlank()) continue;
                try {
                    out.add(fromFields(split(line)));
                } catch (RuntimeException badRow) {
                    System.err.println("Skipping corrupt row in " + file.getFileName() + ": " + line);
                }
            }
        }
        return out;
    }

    @Override
    public void saveAll(List<T> items) throws IOException {
        Files.createDirectories(file.getParent());
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        try (BufferedWriter w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
            w.write(header);
            w.newLine();
            for (T item : items) {
                w.write(join(toFields(item)));
                w.newLine();
            }
        }
        Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
    }

    public boolean exists() { return Files.exists(file); }

    // ---- minimal RFC-4180 style quoting ----
    static String join(String[] fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) sb.append(',');
            String f = fields[i] == null ? "" : fields[i];
            sb.append('"').append(f.replace("\"", "\"\"")).append('"');
        }
        return sb.toString();
    }

    static String[] split(String line) {
        List<String> parts = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (quoted) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') { cur.append('"'); i++; }
                    else quoted = false;
                } else cur.append(c);
            } else if (c == '"') quoted = true;
            else if (c == ',') { parts.add(cur.toString()); cur.setLength(0); }
            else cur.append(c);
        }
        parts.add(cur.toString());
        return parts.toArray(new String[0]);
    }
}
