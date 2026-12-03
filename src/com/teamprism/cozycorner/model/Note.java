package com.teamprism.cozycorner.model;

/**
 * MODEL - one sticky note.
 *
 * <p>Holds the UML fields ({@code id, title, content, category, createdAt}) plus two
 * fields the prototype needs: the sticky {@code color} picked on the New/Edit screens and
 * {@code updatedAt} for the "Last edited ..." line. Timestamps are ISO-8601 local
 * date-times such as {@code 2026-10-02T14:12}, which sort correctly as plain text.</p>
 *
 * <p>This class knows nothing about JavaFX: it is plain data, so the views and
 * controllers can change without touching it.</p>
 */
public class Note {

    /** The three note types offered on the New/Edit screens. */
    public static final String[] CATEGORIES = {"Note", "Reminder", "Thought"};

    /** The five sticky colours offered on the New/Edit screens. */
    public static final String[] COLORS = {"pink", "lavender", "yellow", "mint", "peach"};

    private final int id;
    private String title;
    private String content;
    private String category;
    private final String createdAt;
    private String color;
    private String updatedAt;

    public Note(int id, String title, String content, String category,
                String createdAt, String color, String updatedAt) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.category = normaliseCategory(category);
        this.createdAt = createdAt;
        this.color = normaliseColor(color);
        this.updatedAt = (updatedAt == null || updatedAt.isEmpty()) ? createdAt : updatedAt;
    }

    public int getId() { return id; }

    public String getTitle() { return title; }
    public void setTitle(String t) { this.title = t; }

    public String getContent() { return content; }
    public void setContent(String c) { this.content = c; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = normaliseCategory(category); }

    public String getCreatedAt() { return createdAt; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = normaliseColor(color); }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    /** Any unknown type (for example from a hand-edited data file) falls back to "Note". */
    static String normaliseCategory(String c) {
        for (String known : CATEGORIES) {
            if (known.equalsIgnoreCase(c)) return known;
        }
        return "Note";
    }

    /** Any unknown colour falls back to pink. */
    static String normaliseColor(String c) {
        for (String known : COLORS) {
            if (known.equalsIgnoreCase(c)) return known;
        }
        return "pink";
    }

    @Override
    public String toString() {
        return title;
    }
}
