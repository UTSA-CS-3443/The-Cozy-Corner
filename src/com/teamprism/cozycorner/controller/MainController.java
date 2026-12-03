package com.teamprism.cozycorner.controller;

import com.teamprism.cozycorner.model.Note;
import com.teamprism.cozycorner.model.NoteManager;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;

/**
 * CONTROLLER - coordinates scene transitions (see the UML).
 *
 * <p>It owns the app shell from {@code main-view.fxml} (sidebar + content area) and swaps
 * the screen shown in it: {@link #loadWelcomeView()}, {@link #loadDashboardView()},
 * {@link #loadCreateNoteView()}, {@link #loadUpdateNoteView(Note)} and
 * {@link #loadManageNotesView()}. It also shows the confirmation messages ("toasts")
 * and the delete confirmation dialog, which sit on top of every screen.</p>
 *
 * <pre>
 * Scene root (StackPane)
 *  |- screenLayer   either the welcome screen, or the shell: [sidebar | contentArea]
 *  |- toastLayer    "Saved! ..." messages
 *  '- dialogLayer   "Clear away 2 notes?" confirmation
 * </pre>
 */
public final class MainController {

    /** Where the FXML views and the stylesheet live (src/com/teamprism/cozycorner/view). */
    private static final String VIEW_DIR = "/com/teamprism/cozycorner/view/";

    private static final List<String> DAILY_QUOTES = List.of(
            "\u201cSmall steps,\nsoft days.\u201d",
            "\u201cRest is\nproductive too.\u201d",
            "\u201cOne cozy thing\nat a time.\u201d",
            "\u201cYou\u2019re allowed\nto go slow.\u201d",
            "\u201cLittle by little,\na little becomes a lot.\u201d");

    private final NoteManager noteManager;

    // ----- injected from main-view.fxml (the shell) -----
    @FXML private StackPane contentArea;
    @FXML private Button navDashboard;
    @FXML private Button navCreate;
    @FXML private Button navEdit;
    @FXML private Button navManage;
    @FXML private Label quoteLabel;

    private Parent shell;
    private final StackPane screenLayer = new StackPane();
    private final StackPane toastLayer = new StackPane();
    private final StackPane dialogLayer = new StackPane();
    private ViewController currentView;
    private SequentialTransition toastAnimation;

    public MainController(NoteManager noteManager) {
        this.noteManager = noteManager;
    }

    /** Called by FXMLLoader once main-view.fxml's fields are injected. */
    @FXML
    private void initialize() {
        // A different cozy reminder each day of the year.
        quoteLabel.setText(DAILY_QUOTES.get(LocalDate.now().getDayOfYear() % DAILY_QUOTES.size()));
    }

    /**
     * Builds the window's scene: loads the shell and sets up the toast and dialog layers.
     * MainApp calls this once, then calls {@link #loadWelcomeView()}.
     */
    public Scene createScene(double width, double height) {
        shell = load("main-view.fxml").root;

        toastLayer.setMouseTransparent(true);
        toastLayer.setPickOnBounds(false);
        toastLayer.setAlignment(Pos.BOTTOM_CENTER);
        toastLayer.setPadding(new Insets(0, 0, 34, 0));

        dialogLayer.getStyleClass().add("dialog-backdrop");
        dialogLayer.setVisible(false);
        dialogLayer.setOnMouseClicked(e -> {
            if (e.getTarget() == dialogLayer) closeDialog(); // click outside the dialog closes it
        });

        StackPane appRoot = new StackPane(screenLayer, toastLayer, dialogLayer);
        appRoot.getStyleClass().add("app-root");
        appRoot.getStylesheets().add(resource("cozy.css").toExternalForm());

        Scene scene = new Scene(appRoot, width, height);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKey);
        return scene;
    }

    // =====================================================================
    // Screens (method names from the UML)
    // =====================================================================

    /** Welcome screen (full window, no sidebar). */
    public void loadWelcomeView() {
        Loaded<WelcomeController> view = load("welcome-view.fxml");
        show(view, null);
    }

    /** "My Notes" dashboard. */
    public void loadDashboardView() {
        loadDashboardView(null, -1);
    }

    /**
     * Dashboard, after a save or delete.
     *
     * @param toast       message to show at the bottom, or null
     * @param highlightId id of a note to outline (the one just saved), or -1
     */
    public void loadDashboardView(String toast, int highlightId) {
        Loaded<DashboardController> view = load("dashboard-view.fxml");
        view.controller.highlight(highlightId);
        show(view, navDashboard);
        if (toast != null) showToast(toast);
    }

    /** New Note form. */
    public void loadCreateNoteView() {
        show(load("create-note.fxml"), navCreate);
    }

    /** Edit screen, with {@code n} selected (or the newest note when n is null). */
    public void loadUpdateNoteView(Note n) {
        Loaded<EditNoteController> view = load("edit-note.fxml");
        view.controller.selectNote(n == null ? -1 : n.getId());
        show(view, navEdit);
    }

    /** Manage (delete) screen. */
    public void loadManageNotesView() {
        show(load("manage-notes.fxml"), navManage);
    }

    /** Trigger from the UML: "Open my corner ->" on the welcome screen. */
    public void handleOpenCorner() {
        loadDashboardView();
    }

    // ----- sidebar buttons (onAction handlers in main-view.fxml) -----
    @FXML private void handleNavDashboard() { loadDashboardView(); }
    @FXML private void handleNavCreate() { loadCreateNoteView(); }
    @FXML private void handleNavEdit() { loadUpdateNoteView(null); }
    @FXML private void handleNavManage() { loadManageNotesView(); }
    @FXML private void handleBrand() { loadWelcomeView(); }

    // =====================================================================
    // Messages shown over every screen
    // =====================================================================

    /** Shows a short confirmation at the bottom of the window for a few seconds. */
    public void showToast(String message) {
        Circle dot = new Circle(4);
        dot.getStyleClass().add("toast-dot");
        Label text = new Label(message);
        text.getStyleClass().add("toast-text");
        HBox toast = new HBox(12, dot, text);
        toast.getStyleClass().add("toast");
        toast.setAlignment(Pos.CENTER_LEFT);
        toast.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        if (toastAnimation != null) toastAnimation.stop();
        toastLayer.getChildren().setAll(toast);
        toast.setOpacity(0);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(250), toast);
        fadeIn.setToValue(1);
        TranslateTransition slideIn = new TranslateTransition(Duration.millis(350), toast);
        slideIn.setFromY(24);
        slideIn.setToY(0);
        FadeTransition fadeOut = new FadeTransition(Duration.millis(300), toast);
        fadeOut.setToValue(0);

        toastAnimation = new SequentialTransition(
                new ParallelTransition(fadeIn, slideIn), new PauseTransition(Duration.seconds(3.2)), fadeOut);
        toastAnimation.setOnFinished(e -> toastLayer.getChildren().remove(toast));
        toastAnimation.play();
    }

    /**
     * An in-app "are you sure?" dialog. Enter confirms, Esc or "Keep them" cancels.
     *
     * @param onConfirm runs only if the user clicks the confirm button
     */
    public void showConfirm(String title, String message, String confirmLabel, Runnable onConfirm) {
        Label heading = new Label(title);
        heading.getStyleClass().add("dialog-title");
        heading.setWrapText(true);
        Label text = new Label(message);
        text.getStyleClass().add("dialog-text");
        text.setWrapText(true);

        Button keep = new Button("Keep them");
        keep.getStyleClass().addAll("btn", "btn-ghost");
        keep.setCancelButton(true);
        keep.setOnAction(e -> closeDialog());

        Button confirm = new Button(confirmLabel);
        confirm.getStyleClass().addAll("btn", "btn-danger");
        confirm.setDefaultButton(true);
        confirm.setOnAction(e -> {
            closeDialog();
            onConfirm.run();
        });

        HBox actions = new HBox(12, keep, confirm);
        actions.setAlignment(Pos.CENTER_RIGHT);
        VBox dialog = new VBox(heading, text, actions);
        VBox.setMargin(text, new Insets(8, 0, 22, 0));
        dialog.getStyleClass().add("dialog");
        dialog.setMaxSize(400, Region.USE_PREF_SIZE);

        dialogLayer.getChildren().setAll(dialog);
        dialogLayer.setVisible(true);
        confirm.requestFocus();
    }

    private void closeDialog() {
        dialogLayer.setVisible(false);
        dialogLayer.getChildren().clear();
    }

    // =====================================================================
    // Plumbing
    // =====================================================================

    /** Keyboard shortcuts go to the screen that's showing (unless a dialog is open). */
    private void handleKey(KeyEvent event) {
        if (dialogLayer.isVisible() || currentView == null) return;
        currentView.handleKey(event);
    }

    /** Puts a loaded screen on the window. A null nav button means "full window, no sidebar". */
    private void show(Loaded<? extends ViewController> view, Button activeNav) {
        if (currentView != null) currentView.onHide();
        currentView = view.controller;
        closeDialog();

        if (activeNav == null) {
            screenLayer.getChildren().setAll(view.root);
            toastLayer.setTranslateX(0);
        } else {
            contentArea.getChildren().setAll(view.root);
            screenLayer.getChildren().setAll(shell);
            for (Button b : List.of(navDashboard, navCreate, navEdit, navManage)) {
                b.getStyleClass().remove("active");
            }
            activeNav.getStyleClass().add("active");
            toastLayer.setTranslateX(129); // centre toasts over the content, not the sidebar
        }
    }

    /** A loaded FXML file and its controller. */
    private static final class Loaded<T> {
        final Parent root;
        final T controller;

        Loaded(Parent root, T controller) {
            this.root = root;
            this.controller = controller;
        }
    }

    /** Loads view/{fxml}, creating its controller(s) through {@link #createController}. */
    private <T> Loaded<T> load(String fxml) {
        FXMLLoader loader = new FXMLLoader(resource(fxml));
        loader.setControllerFactory(this::createController);
        try {
            Parent root = loader.load();
            return new Loaded<>(root, loader.getController());
        } catch (IOException e) {
            throw new IllegalStateException("Couldn't load the view " + fxml, e);
        }
    }

    /**
     * FXMLLoader calls this for every fx:controller it meets. main-view.fxml gets this
     * object; every screen controller gets the model and this controller before its
     * fields are injected.
     */
    private Object createController(Class<?> type) {
        if (type == MainController.class) return this;
        try {
            Object controller = type.getDeclaredConstructor().newInstance();
            if (controller instanceof ViewController) {
                ((ViewController) controller).attach(this, noteManager);
            }
            return controller;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Couldn't create controller " + type.getName(), e);
        }
    }

    private static URL resource(String name) {
        URL url = MainController.class.getResource(VIEW_DIR + name);
        if (url == null) throw new IllegalStateException("Missing file: " + VIEW_DIR + name);
        return url;
    }
}
