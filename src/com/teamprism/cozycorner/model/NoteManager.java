package com.teamprism.cozycorner.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * MODEL - NoteManager manages the in-memory list of notes (CRUD) and triggers persistence
 * through {@link FileIOHandler} after every change, so the file on disk always matches
 * what the user sees. Controllers call this class; it never calls a controller or a view.
 */
public class NoteManager {

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
    private static final int MAX_TITLE = 80;
    private static final int MAX_CONTENT = 2000;

    private final List<Note> notes;
    private final FileIOHandler fileHandler;
    private int nextId;

    public NoteManager(FileIOHandler fileHandler) {
        this.fileHandler = fileHandler;
        boolean firstRun = !fileHandler.dataFileExists();
        this.notes = new ArrayList<>(fileHandler.loadNotes());
        if (firstRun) {
            addSampleNotes();
            fileHandler.saveNotes(notes);
        }
        this.nextId = notes.stream().mapToInt(Note::getId).max().orElse(0) + 1;
    }

    /** All notes, newest first (the order the dashboard shows them in). */
    public List<Note> getNotes() {
        List<Note> sorted = new ArrayList<>(notes);
        sorted.sort(Comparator.comparing(Note::getCreatedAt).reversed()
                .thenComparing(Comparator.comparingInt(Note::getId).reversed()));
        return Collections.unmodifiableList(sorted);
    }

    public Note getNote(int id) {
        for (Note n : notes) {
            if (n.getId() == id) return n;
        }
        return null;
    }

    /** UML signature: a plain note in the default colour. */
    public Note addNote(String title, String text) {
        return addNote(title, text, "Note", "pink");
    }

    public Note addNote(String title, String text, String category, String color) {
        String cleanTitle = clean(title, MAX_TITLE);
        if (cleanTitle.isEmpty()) throw new IllegalArgumentException("A note needs a title.");
        String now = now();
        Note note = new Note(nextId++, cleanTitle, clean(text, MAX_CONTENT), category, now, color, now);
        notes.add(note);
        fileHandler.saveNotes(notes);
        return note;
    }

    public Note updateNote(int id, String title, String content, String category, String color) {
        Note note = getNote(id);
        if (note == null) throw new IllegalArgumentException("No note with id " + id);
        String cleanTitle = clean(title, MAX_TITLE);
        if (cleanTitle.isEmpty()) throw new IllegalArgumentException("A note needs a title.");
        note.setTitle(cleanTitle);
        note.setContent(clean(content, MAX_CONTENT));
        note.setCategory(category);
        note.setColor(color);
        note.setUpdatedAt(now());
        fileHandler.saveNotes(notes);
        return note;
    }

    public boolean deleteNote(int id) {
        boolean removed = notes.removeIf(n -> n.getId() == id);
        if (removed) fileHandler.saveNotes(notes);
        return removed;
    }

    /** Deletes several notes with a single save. Returns how many were removed. */
    public int deleteNotes(Collection<Integer> ids) {
        int before = notes.size();
        notes.removeIf(n -> ids.contains(n.getId()));
        int removed = before - notes.size();
        if (removed > 0) fileHandler.saveNotes(notes);
        return removed;
    }


    private static String clean(String s, int max) {
        if (s == null) return "";
        String t = s.strip();
        return t.length() > max ? t.substring(0, max) : t;
    }

    private static String now() {
        return LocalDateTime.now().format(STAMP);
    }

    /** The six sample stickies from the prototype, so a first launch doesn't feel empty. */
    private void addSampleNotes() {
        int year = LocalDateTime.now().getYear();
        String[][] samples = {
                {"Little wins today", "Watered the plants, finished chapter 4, called grandma", "Thought", "pink", "09-27T19:40"},
                {"Grocery list", "Oat milk, strawberries, earl grey, honey, sourdough", "Note", "peach", "09-28T10:05"},
                {"Bio essay due Friday", "Outline the intro and cite 3 sources. You\u2019ve got this!", "Reminder", "mint", "09-29T08:30"},
                {"Cozy weekend plan", "Bake cinnamon rolls, light the vanilla candle, rewatch Pride & Prejudice", "Thought", "yellow", "09-30T16:12"},
                {"Reading list", "Little Women, Anne of Green Gables, The Secret Garden", "Note", "lavender", "10-01T21:15"},
                {"Pick up film photos", "Camera shop closes at 6. Ask about the 35mm rolls!", "Reminder", "pink", "10-02T09:00"},
        };
        int id = 1;
        for (String[] s : samples) {
            String stamp = year + "-" + s[4];
            notes.add(new Note(id++, s[0], s[1], s[2], stamp, s[3], stamp));
        }
    }
}
