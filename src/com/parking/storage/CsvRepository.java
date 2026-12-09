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

/*
 * CsvRepository<T> - CSV file padhne aur likhne ka SARA kaam yahin hai (ABSTRACT + GENERIC class).
 * Child classes (SlotRepository, TicketRepository, UserRepository) sirf do cheezein batati hain:
 *    toFields   : ek object ko text ke tukdon (columns) me kaise todna hai
 *    fromFields : text ke tukdon se wapas object kaise banana hai
 * Ye TEMPLATE METHOD jaisa idea hai: file wala kaam parent me, object wala kaam child me.
 *
 * CSV matlab Comma Separated Values: har line ek record, columns comma se alag.
 * Hum split(",") use karte hain kyunki Validator naam me comma allow hi nahi karta.
 */
public abstract class CsvRepository<T> implements Repository<T> {

    private final Path file;       // file ka path, jaise data/slots.csv
    private final String header;   // pehli line (column ke naam)

    protected CsvRepository(Path file, String header) {
        this.file = file;
        this.header = header;
    }

    // Child class likhegi: object -> columns
    protected abstract String[] toFields(T item);

    // Child class likhegi: columns -> object (row kharab ho to IllegalArgumentException)
    protected abstract T fromFields(String[] fields);

    // File maujood hai ya nahi (pehli baar run par nahi hoti)
    public boolean exists() {
        return Files.exists(file);
    }

    @Override
    public List<T> loadAll() throws IOException {
        List<T> items = new ArrayList<>();
        if (!Files.exists(file)) {
            return items;                       // file nahi hai to khaali list
        }
        // try-with-resources: kaam ke baad file apne aap band ho jati hai
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            reader.readLine();                  // pehli line (header) chhod do
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;                   // khaali line skip
                }
                try {
                    String[] fields = line.split(",", -1);   // -1: khaali last column bhi rakho
                    items.add(fromFields(fields));
                } catch (RuntimeException e) {
                    // Ek kharab line poore program ko na roke, bas skip karke console me likh do
                    System.err.println("Bad row skipped in " + file.getFileName() + ": " + line);
                }
            }
        }
        return items;
    }

    @Override
    public void saveAll(List<T> items) throws IOException {
        Files.createDirectories(file.getParent());     // data folder na ho to bana do

        // SAFE SAVE: pehle temporary file me likho, phir usse asli file par move kar do.
        // Agar beech me light chali jaye to purani file poori bachi rehti hai.
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        try (BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
            writer.write(header);
            writer.newLine();
            for (T item : items) {
                writer.write(String.join(",", toFields(item)));   // columns ko comma se jodo
                writer.newLine();
            }
        }
        Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
    }
}
