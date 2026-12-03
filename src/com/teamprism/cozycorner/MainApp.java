package com.teamprism.cozycorner;

import com.teamprism.cozycorner.controller.MainController;
import com.teamprism.cozycorner.model.FileIOHandler;
import com.teamprism.cozycorner.model.NoteManager;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.text.Font;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;

/**
 * <<JavaFX Application>> MainApp - the program's entry point.
 *
 * <p>Following the UML, it instantiates the model ({@link NoteManager}, which loads notes
 * through {@link FileIOHandler}) and the {@link MainController}, then opens the window on the
 * welcome screen.</p>
 *
 * <pre>
 *   model/       Note, NoteManager, FileIOHandler     (data + file I/O, no JavaFX)
 *   view/        *.fxml, cozy.css, fonts, card/format helpers
 *   controller/  MainController + one controller per screen
 * </pre>
 */
public class MainApp extends Application {

    private static final String APP_TITLE = "The Cozy Corner";

    /** The size the Figma prototype was designed at. */
    private static final double DESIGN_WIDTH = 1280;
    private static final double DESIGN_HEIGHT = 800;

    /** Bundled fonts (SIL Open Font License), so the app looks the same on every computer. */
    private static final String[] FONTS = {
            "playfair-display-latin-700-normal.ttf", "playfair-display-latin-700-italic.ttf",
            "playfair-display-latin-800-italic.ttf",
            "nunito-latin-400-normal.ttf", "nunito-latin-600-normal.ttf",
            "nunito-latin-700-normal.ttf", "nunito-latin-800-normal.ttf",
            "caveat-latin-400-normal.ttf", "caveat-latin-500-normal.ttf"};

    /** JavaFX creates the application through this constructor. */
    public MainApp() {
        super();
    }

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        loadFonts();

        NoteManager noteManager = new NoteManager(new FileIOHandler());
        MainController controller = new MainController(noteManager);

        // Open at the prototype's 1280x800, but never bigger than the screen
        // (a 1366x768 laptop at 125% scaling only has about 1090x590 to work with).
        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        double width = Math.min(DESIGN_WIDTH, screen.getWidth() * 0.95);
        double height = Math.min(DESIGN_HEIGHT, screen.getHeight() * 0.95);

        primaryStage.setTitle(APP_TITLE);
        primaryStage.setScene(controller.createScene(width, height));
        primaryStage.setMinWidth(Math.min(900, width));
        primaryStage.setMinHeight(Math.min(600, height));
        controller.loadWelcomeView();
        primaryStage.show();
    }

    private static void loadFonts() {
        for (String file : FONTS) {
            try (InputStream in = MainApp.class.getResourceAsStream("view/fonts/" + file)) {
                if (in == null || Font.loadFont(in, 14) == null) {
                    System.err.println("Font not loaded (a default font will be used): " + file);
                }
            } catch (IOException e) {
                System.err.println("Font not loaded (a default font will be used): " + file);
            }
        }
    }
}
