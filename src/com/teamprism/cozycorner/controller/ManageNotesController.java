package com.teamprism.cozycorner.controller;

import com.teamprism.cozycorner.model.Note;
import com.teamprism.cozycorner.view.EmptyState;
import com.teamprism.cozycorner.view.NoteFormat;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * CONTROLLER for manage-notes.fxml - "Manage Notes" (the Delete in CRUD).
 * Tick the notes you're done with, then delete them all at once after a confirmation.
 */
public class ManageNotesController extends ViewController {

    @FXML private StackPane tableHolder;
    @FXML private VBox rowsBox;
    @FXML private CheckBox selectAllBox;
    @FXML private Button deleteButton;
    @FXML private HBox headsUp;

    private List<Note> notes;
    private final Set<Integer> selectedIds = new LinkedHashSet<>();
    private final Map<Integer, HBox> rows = new LinkedHashMap<>();
    private final Map<Integer, CheckBox> checks = new LinkedHashMap<>();

    @FXML
    private void initialize() {
        notes = noteManager.getNotes();
        if (notes.isEmpty()) {
            tableHolder.getChildren().setAll(EmptyState.create("All clear!",
                    "There aren\u2019t any notes to manage right now.",
                    "+  New Note", true, mainController::loadCreateNoteView));
            StackPane.setAlignment(tableHolder.getChildren().get(0), Pos.TOP_LEFT);
            headsUp.setVisible(false);
            headsUp.setManaged(false);
            sync();
            return;
        }
        for (Note note : notes) rowsBox.getChildren().add(buildRow(note));
        sync();
    }

    /** One table row: checkbox, colour dot + title, type, created date, handwritten preview. */
    private HBox buildRow(Note note) {
        CheckBox check = new CheckBox();
        check.getStyleClass().add("check");
        check.setMouseTransparent(true); // the whole row is the click target
        check.setFocusTraversable(false);
        StackPane checkCell = new StackPane(check);
        checkCell.getStyleClass().add("col-check");
        checkCell.setAlignment(Pos.CENTER_LEFT);

        Region dot = new Region();
        dot.getStyleClass().addAll("row-dot", "c-" + note.getColor());
        Label title = new Label(note.getTitle());
        title.getStyleClass().add("cell-title");
        HBox titleCell = new HBox(14, dot, title);
        titleCell.setAlignment(Pos.CENTER_LEFT);
        titleCell.setMinWidth(0);
        HBox.setHgrow(titleCell, Priority.ALWAYS);

        Label type = new Label(note.getCategory());
        type.getStyleClass().addAll("cell-muted", "col-type");
        Label created = new Label(NoteFormat.shortDate(note.getCreatedAt()));
        created.getStyleClass().addAll("cell-muted", "col-date");
        Label preview = new Label(note.getContent().isEmpty() ? "-" : note.getContent().replace('\n', ' '));
        preview.getStyleClass().addAll("cell-preview", "col-prev");

        HBox row = new HBox(checkCell, titleCell, type, created, preview);
        row.getStyleClass().add("mrow");
        row.setAlignment(Pos.CENTER_LEFT);
        row.setFocusTraversable(true);
        row.setOnMouseClicked(e -> toggle(note.getId()));
        row.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.SPACE) toggle(note.getId());
        });

        rows.put(note.getId(), row);
        checks.put(note.getId(), check);
        return row;
    }

    private void toggle(int id) {
        if (!selectedIds.remove(id)) selectedIds.add(id);
        sync();
    }

    /** "Select all" ticks everything, or clears everything if all were already ticked. */
    @FXML
    private void handleSelectAll() {
        boolean selectEverything = selectedIds.size() != notes.size();
        selectedIds.clear();
        if (selectEverything) notes.forEach(n -> selectedIds.add(n.getId()));
        sync();
    }

    /** Makes the checkboxes, row colours and the delete button match {@link #selectedIds}. */
    private void sync() {
        int count = selectedIds.size();
        deleteButton.setText("Delete selected (" + count + ")");
        deleteButton.setDisable(count == 0);

        boolean all = !notes.isEmpty() && count == notes.size();
        selectAllBox.setSelected(all);
        selectAllBox.setIndeterminate(count > 0 && !all);
        selectAllBox.setDisable(notes.isEmpty());

        rows.forEach((id, row) -> {
            boolean on = selectedIds.contains(id);
            checks.get(id).setSelected(on);
            row.getStyleClass().remove("on");
            if (on) row.getStyleClass().add("on");
        });
    }

    /** Delete selected: ask first, because deleted notes are gone for good. */
    @FXML
    private void handleDelete() {
        int count = selectedIds.size();
        if (count == 0) return;
        String noun = count == 1 ? "1 note" : count + " notes";
        mainController.showConfirm(
                "Clear away " + noun + "?",
                "Deleted notes are gone for good \u2014 there\u2019s no undo.",
                count == 1 ? "Yes, delete it" : "Yes, delete them",
                () -> {
                    try {
                        int removed = noteManager.deleteNotes(selectedIds);
                        String done = removed == 1 ? "1 note" : removed + " notes";
                        mainController.loadDashboardView(done + " cleared away. Fresh start!", -1);
                    } catch (RuntimeException e) {
                        mainController.showToast("Couldn't delete those notes: " + e.getMessage());
                    }
                });
    }

    @FXML
    private void handleBack() {
        mainController.loadDashboardView();
    }

    /** Ctrl+A selects all, Delete deletes the selected notes. */
    @Override
    public void handleKey(KeyEvent event) {
        if (event.isShortcutDown() && event.getCode() == KeyCode.A) {
            event.consume();
            handleSelectAll();
        } else if ((event.getCode() == KeyCode.DELETE || event.getCode() == KeyCode.BACK_SPACE) && !selectedIds.isEmpty()) {
            event.consume();
            handleDelete();
        }
    }
}
