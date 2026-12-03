/**
 * The Cozy Corner - Team Prism (Aman, Genesis, Jonah).
 *
 * <p>Model-View-Controller layout:</p>
 * <ul>
 *   <li>{@code com.teamprism.cozycorner.model} - Note, NoteManager, FileIOHandler</li>
 *   <li>{@code com.teamprism.cozycorner.view} - FXML screens, cozy.css, fonts, view helpers</li>
 *   <li>{@code com.teamprism.cozycorner.controller} - MainController and the screen controllers</li>
 * </ul>
 */
module com.teamprism.cozycorner {
    requires transitive javafx.controls;  // MainApp's public API uses Application and Stage
    requires javafx.fxml;

    // FXMLLoader creates the controllers and injects their @FXML fields by reflection.
    opens com.teamprism.cozycorner.controller to javafx.fxml;

    // JavaFX starts the app by creating MainApp.
    exports com.teamprism.cozycorner;
}
