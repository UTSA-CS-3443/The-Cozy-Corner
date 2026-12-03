package com.teamprism.cozycorner.controller;

import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * CONTROLLER for note-form.fxml - the Title / Type / Your note / Sticky color fields that
 * the New Note and Edit a Note screens share (each includes the form with fx:include).
 *
 * <p>It only manages the fields: the screen that includes it decides what Save does.</p>
 */
public class NoteFormController {

    private static final int MAX_TITLE = 80;
    private static final int MAX_CONTENT = 2000;

    @FXML private VBox titleBox;
    @FXML private TextField titleField;
    @FXML private Label titleError;
    @FXML private TextArea contentField;
    @FXML private ToggleGroup typeGroup;
    @FXML private ToggleGroup colorGroup;

    private Runnable onChange = () -> { };

    /** True while setNote() fills the fields, so listeners don't fire for half-filled forms. */
    private boolean filling = false;

    @FXML
    private void initialize() {
        // Length limits: typing past them is simply ignored.
        titleField.setTextFormatter(new TextFormatter<String>(c -> c.getControlNewText().length() <= MAX_TITLE ? c : null));
        contentField.setTextFormatter(new TextFormatter<String>(c -> c.getControlNewText().length() <= MAX_CONTENT ? c : null));

        keepOneSelected(typeGroup);
        keepOneSelected(colorGroup);

        titleField.textProperty().addListener((obs, oldText, text) -> {
            hideError();
            changed();
        });
        contentField.textProperty().addListener((obs, oldText, text) -> changed());
    }

    /** Runs every time any field changes (the New Note screen uses it for the live preview). */
    public void setOnChange(Runnable onChange) {
        this.onChange = onChange;
    }

    /** Fills every field, e.g. with the note being edited. */
    public void setNote(String title, String content, String category, String color) {
        filling = true;
        try {
            titleField.setText(title);
            contentField.setText(content);
            select(typeGroup, category);
            select(colorGroup, color);
            hideError();
        } finally {
            filling = false;
        }
        changed(); // one update once every field is filled in
    }

    public String getTitle() { return titleField.getText().strip(); }
    public String getContent() { return contentField.getText().strip(); }
    public String getCategory() { return selectedValue(typeGroup, "Note"); }
    public String getColor() { return selectedValue(colorGroup, "pink"); }

    /**
     * Usability testing showed people sometimes hit Save with an empty title, so instead of
     * saving a blank note we show a gentle message and give the field a little shake.
     *
     * @return true if the form can be saved
     */
    public boolean validate() {
        if (!getTitle().isEmpty()) return true;
        titleError.setVisible(true);
        titleError.setManaged(true);
        if (!titleField.getStyleClass().contains("invalid")) titleField.getStyleClass().add("invalid");

        TranslateTransition shake = new TranslateTransition(Duration.millis(60), titleBox);
        shake.setFromX(0);
        shake.setByX(6);
        shake.setCycleCount(6);
        shake.setAutoReverse(true);
        shake.setOnFinished(e -> titleBox.setTranslateX(0));
        shake.play();

        titleField.requestFocus();
        return false;
    }

    public void focusTitle() {
        titleField.requestFocus();
    }

    private void hideError() {
        titleError.setVisible(false);
        titleError.setManaged(false);
        titleField.getStyleClass().remove("invalid");
    }

    private void changed() {
        if (!filling) onChange.run();
    }

    private static String selectedValue(ToggleGroup group, String fallback) {
        Toggle selected = group.getSelectedToggle();
        return selected == null ? fallback : (String) selected.getUserData();
    }

    private void select(ToggleGroup group, String value) {
        for (Toggle t : group.getToggles()) {
            if (value != null && value.equals(t.getUserData())) {
                group.selectToggle(t);
                return;
            }
        }
        group.selectToggle(group.getToggles().get(0));
    }

    /** Toggle buttons can normally be clicked off; a note always needs one type and one colour. */
    private void keepOneSelected(ToggleGroup group) {
        group.selectedToggleProperty().addListener((obs, previous, now) -> {
            if (now == null && previous != null) {
                previous.setSelected(true);
            } else if (now != null) {
                changed();
            }
        });
    }
}
