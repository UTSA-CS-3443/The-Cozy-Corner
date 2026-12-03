package com.teamprism.cozycorner.controller;

import com.teamprism.cozycorner.model.NoteManager;
import javafx.scene.input.KeyEvent;

/**
 * CONTROLLER base class for the five screens (welcome, dashboard, create, edit, manage).
 *
 * <p>MainController creates every screen controller through FXMLLoader's controller factory
 * and calls {@link #attach} <em>before</em> the FXML fields are injected, so each screen's
 * {@code initialize()} can already use {@link #noteManager} (the model) and
 * {@link #mainController} (navigation).</p>
 */
public abstract class ViewController {

    /** Used to switch screens and show messages. */
    protected MainController mainController;

    /** The model: every read and write of notes goes through here. */
    protected NoteManager noteManager;

    final void attach(MainController mainController, NoteManager noteManager) {
        this.mainController = mainController;
        this.noteManager = noteManager;
    }

    /** Keyboard shortcuts for this screen. Default: none. */
    public void handleKey(KeyEvent event) { }

    /** Called just before this screen is replaced, e.g. to stop animations. */
    public void onHide() { }
}
