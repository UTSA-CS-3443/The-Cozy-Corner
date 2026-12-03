package com.teamprism.cozycorner.view;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * VIEW component - the friendly dashed box shown when there's nothing to list
 * (no notes yet, or a search with no matches).
 */
public final class EmptyState {

    private EmptyState() { }

    /**
     * @param heading    handwritten heading, e.g. "Nothing here yet - a fresh page!"
     * @param message    one line of explanation
     * @param buttonText label for the single button
     * @param primary    true for a filled rose button, false for an outlined one
     * @param onClick    what the button does
     */
    public static VBox create(String heading, String message, String buttonText, boolean primary, Runnable onClick) {
        Label title = new Label(heading);
        title.getStyleClass().add("empty-title");
        title.setWrapText(true);

        Label text = new Label(message);
        text.getStyleClass().add("empty-text");
        text.setWrapText(true);

        Button button = new Button(buttonText);
        button.getStyleClass().addAll("btn", primary ? "btn-primary" : "btn-ghost");
        button.setOnAction(e -> onClick.run());

        VBox box = new VBox(8, title, text, button);
        box.getStyleClass().add("empty");
        box.setAlignment(Pos.CENTER);
        box.setMaxWidth(520);
        box.setMaxHeight(VBox.USE_PREF_SIZE);
        return box;
    }
}
