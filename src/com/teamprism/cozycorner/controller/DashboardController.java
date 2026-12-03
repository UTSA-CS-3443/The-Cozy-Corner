package com.teamprism.cozycorner.controller;

import com.teamprism.cozycorner.model.Note;
import com.teamprism.cozycorner.view.EmptyState;
import com.teamprism.cozycorner.view.StickyNoteCard;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.FlowPane;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * CONTROLLER for dashboard-view.fxml - "My Notes" (the Read in CRUD).
 * Shows every note as a sticky, newest first, with search and type filters.
 */
public class DashboardController extends ViewController {

    @FXML private Label subtitle;
    @FXML private TextField searchField;
    @FXML private Button clearSearchButton;
    @FXML private ToggleGroup filterGroup;
    @FXML private ScrollPane gridScroll;
    @FXML private FlowPane grid;

    private int highlightId = -1;

    @FXML
    private void initialize() {
        filterGroup.selectedToggleProperty().addListener((obs, previous, now) -> {
            if (now == null) previous.setSelected(true); // one filter is always on
            else render();
        });
        searchField.textProperty().addListener((obs, oldText, text) -> {
            boolean hasText = !text.isEmpty();
            clearSearchButton.setVisible(hasText);
            clearSearchButton.setManaged(hasText);
            render();
        });
        render();
    }

    /** Outlines the note that was just saved, for a few seconds. Called by MainController. */
    void highlight(int noteId) {
        if (noteId < 0) return;
        highlightId = noteId;
        render();
        PauseTransition wait = new PauseTransition(Duration.seconds(4.5));
        wait.setOnFinished(e -> grid.getChildren().forEach(n -> {
            if (n instanceof StickyNoteCard) ((StickyNoteCard) n).setHighlighted(false);
        }));
        wait.play();
    }

    /** Rebuilds the grid from the model, applying the search text and the type filter. */
    private void render() {
        List<Note> notes = noteManager.getNotes();
        int count = notes.size();
        subtitle.setText(count == 0
                ? "Your corner is empty \u2014 let\u2019s make it cozy."
                : count + (count == 1 ? " little note" : " little notes") + ", all saved and cozy.");

        if (notes.isEmpty()) {
            grid.getChildren().setAll(EmptyState.create(
                    "Nothing here yet \u2014 a fresh page!",
                    "Jot down a reminder, a list, or a little thought.",
                    "+  Write your first note", true, mainController::loadCreateNoteView));
            return;
        }

        String filter = (String) filterGroup.getSelectedToggle().getUserData();
        String query = searchField.getText().strip().toLowerCase(Locale.ROOT);
        List<StickyNoteCard> cards = new ArrayList<>();
        for (Note note : notes) {
            if (!"All".equals(filter) && !note.getCategory().equals(filter)) continue;
            String haystack = (note.getTitle() + " " + note.getContent() + " " + note.getCategory()).toLowerCase(Locale.ROOT);
            if (!query.isEmpty() && !haystack.contains(query)) continue;

            StickyNoteCard card = new StickyNoteCard(note);
            card.setOnOpen(() -> mainController.loadUpdateNoteView(note));
            card.setHighlighted(note.getId() == highlightId);
            cards.add(card);
        }

        if (cards.isEmpty()) {
            String what = "All".equals(filter) ? "notes" : filter.toLowerCase(Locale.ROOT) + "s";
            String heading = query.isEmpty() ? "No " + what + " yet" : "No " + what + " match \u201c" + searchField.getText().strip() + "\u201d";
            grid.getChildren().setAll(EmptyState.create(heading, "Try a different word or filter.",
                    "Show all notes", false, this::resetFilters));
        } else {
            grid.getChildren().setAll(cards);
        }
    }

    private void resetFilters() {
        searchField.clear();
        filterGroup.selectToggle(filterGroup.getToggles().get(0));
        render();
    }

    @FXML
    private void handleNewNote() {
        mainController.loadCreateNoteView();
    }

    @FXML
    private void handleClearSearch() {
        searchField.clear();
        searchField.requestFocus();
    }

    /** Ctrl+F search, Ctrl+N new note, Esc clears the search. */
    @Override
    public void handleKey(KeyEvent event) {
        if (event.isShortcutDown() && event.getCode() == KeyCode.F) {
            searchField.requestFocus();
            event.consume();
        } else if (event.isShortcutDown() && event.getCode() == KeyCode.N) {
            event.consume();
            handleNewNote();
        } else if (event.getCode() == KeyCode.ESCAPE && !searchField.getText().isEmpty()) {
            searchField.clear();
            event.consume();
        }
    }
}
