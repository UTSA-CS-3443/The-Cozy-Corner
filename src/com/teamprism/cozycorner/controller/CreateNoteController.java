package com.teamprism.cozycorner.controller;

import com.teamprism.cozycorner.model.Note;
import com.teamprism.cozycorner.view.NoteFormat;
import com.teamprism.cozycorner.view.StickyNoteCard;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * CONTROLLER for create-note.fxml - "New Note" (the Create in CRUD), with a live preview
 * of the sticky that updates as you type.
 */
public class CreateNoteController extends ViewController {

    /** The shared form from note-form.fxml (injected because the include has fx:id="form"). */
    @FXML private NoteFormController formController;
    @FXML private HBox formLayout;
    @FXML private VBox previewColumn;
    @FXML private StackPane previewHolder;

    private final StickyNoteCard preview = new StickyNoteCard();

    @FXML
    private void initialize() {
        previewHolder.getChildren().setAll(preview);
        formController.setOnChange(this::updatePreview);
        formController.setNote("", "", "Note", "pink");

        // Not enough room for the preview beside the form on a narrow window: hide it.
        formLayout.widthProperty().addListener((obs, oldWidth, width) ->
                previewColumn.setVisible(width.doubleValue() >= 690));
        previewColumn.managedProperty().bind(previewColumn.visibleProperty());

        Platform.runLater(formController::focusTitle);
    }

    private void updatePreview() {
        preview.show(formController.getTitle(), formController.getContent(),
                formController.getCategory(), formController.getColor(), NoteFormat.now());
    }

    /** Save note: validate, add through the model, then show it on the dashboard. */
    @FXML
    private void handleSave() {
        if (!formController.validate()) return;
        try {
            Note saved = noteManager.addNote(formController.getTitle(), formController.getContent(),
                    formController.getCategory(), formController.getColor());
            mainController.loadDashboardView("Saved! Your note is tucked into your corner.", saved.getId());
        } catch (RuntimeException e) {
            mainController.showToast("Couldn't save that note: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        mainController.loadDashboardView();
    }

    /** Ctrl+S saves, Esc cancels. */
    @Override
    public void handleKey(KeyEvent event) {
        if (event.isShortcutDown() && event.getCode() == KeyCode.S) {
            event.consume();
            handleSave();
        } else if (event.getCode() == KeyCode.ESCAPE) {
            event.consume();
            handleCancel();
        }
    }
}
