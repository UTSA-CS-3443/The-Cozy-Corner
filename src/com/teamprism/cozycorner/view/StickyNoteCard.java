package com.teamprism.cozycorner.view;

import com.teamprism.cozycorner.model.Note;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * VIEW component - one pastel sticky note, as drawn on the dashboard and in the
 * New Note live preview. All colours, fonts and shadows come from cozy.css
 * (classes .sticky, .c-pink, .badge, ...); this class only arranges the pieces.
 *
 * <pre>
 *   [ tape ]
 *   REMINDER                Oct 2
 *   Pick up film photos
 *   Camera shop closes at 6...
 *   Click to edit
 * </pre>
 */
public class StickyNoteCard extends StackPane {

    public static final double WIDTH = 280;

    private final Label badge = new Label();
    private final Label date = new Label();
    private final Label title = new Label();
    private final Label body = new Label();
    private final Label hint = new Label("Click to edit");

    public StickyNoteCard() {
        getStyleClass().add("sticky");
        setPrefWidth(WIDTH);
        setMaxWidth(WIDTH);
        setMinHeight(218);

        badge.getStyleClass().add("badge");
        date.getStyleClass().add("sticky-date");
        title.getStyleClass().add("sticky-title");
        body.getStyleClass().add("sticky-body");
        hint.getStyleClass().add("sticky-hint");

        title.setWrapText(true);
        body.setWrapText(true);
        title.setAlignment(Pos.TOP_LEFT);
        body.setAlignment(Pos.TOP_LEFT);
        title.setMinHeight(Region.USE_PREF_SIZE);
        body.setMaxHeight(92); // about four handwritten lines, then "..."

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox top = new HBox(badge, spacer, date);
        top.setAlignment(Pos.CENTER_LEFT);

        VBox content = new VBox(top, title, body, hint);
        VBox.setMargin(top, new Insets(0, 0, 14, 0));
        VBox.setMargin(title, new Insets(0, 0, 8, 0));
        VBox.setMargin(hint, new Insets(12, 0, 0, 0));
        content.setFillWidth(true);
        StackPane.setAlignment(content, Pos.TOP_LEFT);

        // A strip of washi tape across the top edge.
        Region tape = new Region();
        tape.getStyleClass().add("tape");
        tape.setPrefSize(78, 22);
        tape.setMaxSize(78, 22);
        tape.setMouseTransparent(true);
        StackPane.setAlignment(tape, Pos.TOP_LEFT);
        tape.setTranslateX(WIDTH * 0.36 - 20);
        tape.setTranslateY(-32);

        getChildren().addAll(content, tape);
    }

    public StickyNoteCard(Note note) {
        this();
        show(note.getTitle(), note.getContent(), note.getCategory(), note.getColor(), note.getCreatedAt());
    }

    /** Fills the card. Empty title/content show soft placeholders (used by the live preview). */
    public void show(String noteTitle, String content, String category, String color, String createdAt) {
        badge.setText(category.toUpperCase());
        date.setText(NoteFormat.shortDate(createdAt));

        boolean hasTitle = noteTitle != null && !noteTitle.isBlank();
        title.setText(hasTitle ? noteTitle : "Untitled note");

        boolean hasBody = content != null && !content.isBlank();
        body.setText(hasBody ? content : "Your words will show up here\u2026");
        body.getStyleClass().remove("placeholder");
        if (!hasBody) body.getStyleClass().add("placeholder");

        getStyleClass().removeIf(c -> c.startsWith("c-"));
        getStyleClass().add("c-" + color);
    }

    /** Makes the whole card a button: click, Enter or Space runs {@code action}. */
    public void setOnOpen(Runnable action) {
        getStyleClass().add("clickable");
        setFocusTraversable(true);
        setOnMouseClicked(e -> action.run());
        setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.SPACE) action.run();
        });
    }

    /** Outlines the card in rose, e.g. the note that was just saved. */
    public void setHighlighted(boolean on) {
        getStyleClass().remove("highlight");
        if (on) getStyleClass().add("highlight");
    }
}
