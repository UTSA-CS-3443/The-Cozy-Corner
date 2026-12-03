package com.teamprism.cozycorner.controller;

import javafx.animation.Animation;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/** CONTROLLER for welcome-view.fxml - the landing screen with the floating sticky notes. */
public class WelcomeController extends ViewController {

    @FXML private StackPane welcomeRoot;
    @FXML private StackPane deco1;
    @FXML private StackPane deco2;
    @FXML private StackPane deco3;
    @FXML private StackPane deco4;

    private final List<Animation> floats = new ArrayList<>();

    @FXML
    private void initialize() {
        // Each decorative sticky bobs gently up and down, out of step with the others.
        StackPane[] decos = {deco1, deco2, deco3, deco4};
        for (int i = 0; i < decos.length; i++) {
            TranslateTransition bob = new TranslateTransition(Duration.seconds(3.5), decos[i]);
            bob.setByY(-7);
            bob.setAutoReverse(true);
            bob.setCycleCount(Animation.INDEFINITE);
            bob.setDelay(Duration.seconds(i * 0.9));
            bob.play();
            floats.add(bob);
        }

        // On a narrow window the stickies would cover the title, so hide them.
        welcomeRoot.widthProperty().addListener((obs, oldWidth, width) -> {
            boolean roomy = width.doubleValue() >= 1000;
            for (StackPane d : decos) d.setVisible(roomy);
        });
    }

    /** "Open my corner ->" */
    @FXML
    private void handleOpenCorner() {
        mainController.handleOpenCorner();
    }

    @Override
    public void handleKey(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            event.consume();
            handleOpenCorner();
        }
    }

    @Override
    public void onHide() {
        floats.forEach(Animation::stop);
    }
}
