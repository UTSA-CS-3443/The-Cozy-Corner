package com.teamprism.cozycorner.model;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * MODEL - FileIOHandler handles file serialisation and persistent storage
 * (FileWriter / BufferedReader), so everything stays right on the user's computer.
 *
 * <p>Format: a header line, then one note per line with tab-separated fields:
 * {@code id, title, content, category, createdAt, color, updatedAt}. Backslashes,
 * tabs and line breaks inside fields are escaped, so multi-line notes are safe.</p>
 */
public class FileIOHandler {

    private static final String HEADER = "# The Cozy Corner notes v1";

    /** Default location: ~/CozyCorner/notes.txt */
    private final String DATA_FILE;

    public FileIOHandler() {
        this(Paths.get(System.getProperty("user.home"), "CozyCorner", "notes.txt").toString());
    }

    /** Lets tests (or a future settings screen) point at a different file. */
    public FileIOHandler(String dataFile) {
        this.DATA_FILE = dataFile;
    }

    public String getDataFile() {
        return DATA_FILE;
    }

    public boolean dataFileExists() {
        return Files.exists(Paths.get(DATA_FILE));
    }

    /** Writes every note to disk. Writes to a temp file first so a crash can't leave half a file. */
    public void saveNotes(List<Note> notes) {
        Path target = Paths.get(DATA_FILE);
        try {
            if (target.getParent() != null) Files.createDirectories(target.getParent());
            Path tmp = target.resolveSibling(target.getFileName() + ".tmp");
            try (FileWriter writer = new FileWriter(tmp.toFile(), StandardCharsets.UTF_8)) {
                writer.write(HEADER);
                writer.write('\n');
                for (Note n : notes) {
                    writer.write(String.join("\t",
                            String.valueOf(n.getId()),
                            escape(n.getTitle()),
                            escape(n.getContent()),
                            escape(n.getCategory()),
                            escape(n.getCreatedAt()),
                            escape(n.getColor()),
                            escape(n.getUpdatedAt())));
                    writer.write('\n');
                }
            }
            try {
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException atomicNotSupported) {
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Couldn't save notes to " + DATA_FILE, e);
        }
    }

    /** Reads notes back from disk. Returns an empty list if the file doesn't exist yet. */
    public List<Note> loadNotes() {
        List<Note> notes = new ArrayList<>();
        if (!dataFileExists()) return notes;

        try (BufferedReader reader = new BufferedReader(new FileReader(DATA_FILE, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] f = line.split("\t", -1);
                if (f.length < 5) continue; // skip anything we can't make sense of
                try {
                    notes.add(new Note(
                            Integer.parseInt(f[0].trim()),
                            unescape(f[1]),
                            unescape(f[2]),
                            unescape(f[3]),
                            unescape(f[4]),
                            f.length > 5 ? unescape(f[5]) : "pink",
                            f.length > 6 ? unescape(f[6]) : unescape(f[4])));
                } catch (NumberFormatException badId) {
                    // ignore a corrupt line rather than losing every other note
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Couldn't read notes from " + DATA_FILE, e);
        }
        return notes;
    }

    static String escape(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '\\' -> sb.append("\\\\");
                case '\t' -> sb.append("\\t");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }

    static String unescape(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char next = s.charAt(++i);
                switch (next) {
                    case 't' -> sb.append('\t');
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    default -> sb.append(next);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
