package com.teamprism.cozycorner.controller;

import com.teamprism.cozycorner.model.Note;
import com.teamprism.cozycorner.view.EmptyState;
import com.teamprism.cozycorner.view.NoteFormat;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * CONTROLLER for edit-note.fxml - "Edit a Note" (the Update in CRUD).
 * Pick a note from the list on the left, change it in the form, then save.
 */
public class EditNoteController extends ViewController {

    @FXML private StackPane bodyHolder;
    @FXML private ListView<Note> noteList;
    @FXML private NoteFormController formController;
    @FXML private Label lastEdited;

    @FXML
    private void initialize() {
        List<Note> notes = noteManager.getNotes();
        if (notes.isEmpty()) {
            bodyHolder.getChildren().setAll(EmptyState.create(
                    "No notes to edit yet",
                    "Once you\u2019ve written a note, you can come back here to change it.",
                    "+  New Note", true, mainController::loadCreateNoteView));
            StackPane.setAlignment(bodyHolder.getChildren().get(0), Pos.TOP_LEFT);
            return;
        }

        noteList.getItems().setAll(notes);
        noteList.setCellFactory(list -> new NoteRowCell());
        noteList.getSelectionModel().selectedItemProperty().addListener((obs, previous, note) -> {
            if (note != null) showNote(note);
        });
        noteList.getSelectionModel().selectFirst();
    }

    /** Called by MainController.loadUpdateNoteView(n). -1 keeps the newest note selected. */
    void selectNote(int noteId) {
        for (Note note : noteList.getItems()) {
            if (note.getId() == noteId) {
                noteList.getSelectionModel().select(note);
                noteList.scrollTo(note);
                return;
            }
        }
    }

    private void showNote(Note note) {
        formController.setNote(note.getTitle(), note.getContent(), note.getCategory(), note.getColor());
        lastEdited.setText("Last edited " + NoteFormat.longDate(note.getUpdatedAt()));
    }

    /** Save changes: validate, update through the model, then back to the dashboard. */
    @FXML
    private void handleSave() {
        Note selected = noteList.getSelectionModel().getSelectedItem();
        if (selected == null || !formController.validate()) return;
        try {
            noteManager.updateNote(selected.getId(), formController.getTitle(), formController.getContent(),
                    formController.getCategory(), formController.getColor());
            mainController.loadDashboardView("Changes saved to \u201c" + formController.getTitle() + "\u201d", selected.getId());
        } catch (RuntimeException e) {
            mainController.showToast("Couldn't save your changes: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        mainController.loadDashboardView();
    }

    /** Ctrl+S saves, Esc cancels. */
    @Override
    public void handleKey(KeyEvent event) {
        if (noteList.getItems().isEmpty()) return;
        if (event.isShortcutDown() && event.getCode() == KeyCode.S) {
            event.consume();
            handleSave();
        } else if (event.getCode() == KeyCode.ESCAPE) {
            event.consume();
            handleCancel();
        }
    }

    /** One row in the "Your notes" list: colour dot, title, and "Type - date". */
    private static final class NoteRowCell extends ListCell<Note> {
        private final Region dot = new Region();
        private final Label title = new Label();
        private final Label meta = new Label();
        private final HBox row;

        NoteRowCell() {
            dot.getStyleClass().add("row-dot");
            title.getStyleClass().add("row-title");
            meta.getStyleClass().add("row-meta");
            VBox text = new VBox(1, title, meta);
            row = new HBox(14, dot, text);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("note-row");
        }

        @Override
        protected void updateItem(Note note, boolean empty) {
            super.updateItem(note, empty);
            setText(null);
            if (empty || note == null) {
                setGraphic(null);
                return;
            }
            title.setText(note.getTitle());
            meta.setText(note.getCategory() + " \u00b7 " + NoteFormat.shortDate(note.getCreatedAt()));
            dot.getStyleClass().removeIf(c -> c.startsWith("c-"));
            dot.getStyleClass().add("c-" + note.getColor());
            setGraphic(row);
        }
    }
}
