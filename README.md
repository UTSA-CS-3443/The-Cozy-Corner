# The Cozy Corner

*A soft little space for your notes, reminders & daydreams.*

## Description

The Cozy Corner is a desktop note-taking app built with **Java and JavaFX**. Instead of a gray list
of text, every note is a pastel sticky note on a calm, vintage-style dashboard. It was inspired by
cozy "study with me" games like *Virtual Cottage*.

What you can do:

| Screen | What it does | CRUD |
|---|---|---|
| **Welcome** | The landing screen. Click **Open my corner →** to start. | |
| **My Notes** | Every note as a sticky, newest first. Search, and filter by All / Notes / Reminders / Thoughts. Click a sticky to edit it. | Read |
| **New Note** | Title, type (Note, Reminder or Thought), text and sticky color, with a live preview of the sticky. | Create |
| **Edit a Note** | Pick a note from the list, change it, and save. Shows when it was last edited. | Update |
| **Manage Notes** | Tick notes (or **Select all**), then **Delete selected**. Asks for confirmation first. | Delete |

After every save or delete, you land back on My Notes with a short confirmation message.
Everything is saved to a text file on your computer, so you don't need an account or the internet.

## Contributors

**Team Prism**

- Aman
- Genesis
- Jonah

## Requirements

| What | Version | Where to get it |
|---|---|---|
| **JDK** (required) | **17 or newer**. We recommend **Temurin 25 LTS** | https://adoptium.net/temurin/releases |
| JavaFX SDK | Downloaded **automatically** by the run scripts on first launch (JavaFX 25 for JDK 23+, JavaFX 21 for JDK 17-22) | https://gluonhq.com/products/javafx/ |
| IntelliJ IDEA *(optional)* | any recent version | https://www.jetbrains.com/toolbox-app/ |
| Scene Builder *(optional, for editing the .fxml files)* | any | https://gluonhq.com/products/scene-builder/ |

- **Internet is needed only once**, on the first launch, so the script can download the JavaFX SDK
  (about 50 MB). After that the app runs fully offline. The fonts are bundled in the project.
- **No other libraries or build tools.** Only the JDK and JavaFX are used (no Maven or Gradle).

## How to run

### Option A: run script (recommended)

1. Install a JDK (17 or newer) if you don't have one. Check by running `java -version` in a terminal.
2. Start the app:
   - **Windows:** double-click **`run.bat`** in the project folder (or run `run.bat` in a terminal).
   - **macOS / Linux:** open a terminal in the project folder and run `./run.sh`
     (if it says "permission denied", run `chmod +x run.sh` first).

The first run downloads the right JavaFX SDK into a `javafx-sdk` folder, compiles the code with
`javac`, and opens The Cozy Corner. Later runs skip the download.

**Offline, or the download fails?** Download the JavaFX **SDK** for your OS from
https://gluonhq.com/products/javafx/ (use JavaFX 21 for JDK 17-22, or JavaFX 25 for JDK 23+), unzip it,
rename the folder to **`javafx-sdk`**, and put it in the project folder so this file exists:
`javafx-sdk/lib/javafx.controls.jar`. Then run the script again.

### Option B: IntelliJ IDEA

1. Run `run.bat` / `run.sh` **once** (Option A) so the `javafx-sdk` folder exists, or set it up by hand
   as described just above.
2. Choose **File → Open** and pick the project folder (the one containing `CozyCorner.iml`).
3. If a yellow bar says *"Project JDK is not defined"*, click **Setup SDK** and choose your JDK.
4. In the top-right dropdown, pick the **The Cozy Corner** run configuration and press ▶.
   (Or right-click `src/com/teamprism/cozycorner/MainApp.java` and choose **Run 'MainApp.main()'**.)

The project's `javafx` library points at `javafx-sdk/lib`. If your SDK is somewhere else, go to
**File → Project Structure → Libraries → javafx** and point it at that SDK's `lib` folder.

### Where the data is saved

Notes are saved to a plain text file in your home folder:

- Windows: `C:\Users\<you>\CozyCorner\notes.txt`
- macOS: `/Users/<you>/CozyCorner/notes.txt`
- Linux: `/home/<you>/CozyCorner/notes.txt`

The first time the app runs, the file doesn't exist yet, so six sample stickies are created. To start
over, close the app and delete that file. Each note is one line of tab-separated fields:
`id, title, content, category, createdAt, color, updatedAt`.

### Keyboard shortcuts

| Screen | Shortcut |
|---|---|
| Welcome | **Enter** opens the dashboard |
| My Notes | **Ctrl+F** search · **Ctrl+N** new note · **Esc** clears the search |
| New Note / Edit a Note | **Ctrl+S** save · **Esc** cancel |
| Manage Notes | **Ctrl+A** select all · **Delete** deletes the selected notes |

(On macOS, use **⌘** instead of Ctrl.)

## Design: Model-View-Controller

The UML class diagram is in [`docs/CozyCorner_UML.pdf`](docs/CozyCorner_UML.pdf)
(also [`docs/CozyCorner_UML.png`](docs/CozyCorner_UML.png)).

```
src/
├── module-info.java
└── com/teamprism/cozycorner/
    ├── MainApp.java              starts JavaFX; creates the model and MainController
    ├── model/                    MODEL: data and file I/O, no JavaFX code
    │   ├── Note.java             one note (id, title, content, category, color, dates)
    │   ├── NoteManager.java      the list of notes + create/read/update/delete; saves after every change
    │   └── FileIOHandler.java    reads/writes notes.txt with BufferedReader / FileWriter
    ├── view/                     VIEW: what you see
    │   ├── main-view.fxml        app shell: sidebar + content area
    │   ├── welcome-view.fxml, dashboard-view.fxml, create-note.fxml,
    │   │   edit-note.fxml, manage-notes.fxml, note-form.fxml   (the screens; open in Scene Builder)
    │   ├── cozy.css              all colors, fonts and shapes
    │   ├── fonts/                Playfair Display, Nunito, Caveat (SIL Open Font License)
    │   └── StickyNoteCard.java, EmptyState.java, NoteFormat.java   (small display helpers)
    └── controller/               CONTROLLER: reacts to the user, updates the model, switches screens
        ├── MainController.java   loadWelcomeView(), loadDashboardView(), loadCreateNoteView(),
        │                         loadUpdateNoteView(Note), loadManageNotesView(), toasts and dialogs
        ├── ViewController.java   base class for the screen controllers
        ├── WelcomeController.java, DashboardController.java, CreateNoteController.java,
        │   EditNoteController.java, ManageNotesController.java
        └── NoteFormController.java   the shared Title / Type / Note / Color form
```

How a click flows, for example **Save note**:

1. `create-note.fxml` (view) calls `CreateNoteController.handleSave()` (controller).
2. The controller validates the form, then calls `NoteManager.addNote(...)` (model).
3. The model adds the `Note` and calls `FileIOHandler.saveNotes(...)`, which rewrites `notes.txt`.
4. The controller asks `MainController` to show the dashboard with the "Saved!" message.

The model never calls the view or the controllers. The FXML files contain no logic.

## Known issues

- **First launch needs internet** to download the JavaFX SDK (see "Offline, or the download fails?" above).
- **Windows on ARM:** Gluon doesn't publish JavaFX for Windows ARM, so the script downloads the x64
  build, which needs an x64 JDK (it runs under emulation).
- **The JDK and JavaFX versions must be compatible.** The scripts pick a matching JavaFX for you. If you
  set it up by hand and use a JavaFX newer than your JDK, it fails with *"module javafx.base cannot be read"*
  or *UnsupportedClassVersionError*. Use JavaFX 21 with JDK 17-22.
- **Harmless warnings on JDK 24 and newer.** The console may show *"restricted method"* or
  *"sun.misc.Unsafe"* warnings from JavaFX itself. The app works normally.
- **Scene Builder shows default fonts.** The custom fonts are loaded when the app starts, so Scene
  Builder's preview uses a fallback font. The running app looks right.
- **Keyboard focus outlines** on buttons and stickies only appear with JavaFX 19 or newer.
- **Small differences from the Figma prototype.** JavaFX CSS has no letter spacing, so small capital
  labels like "WELCOME TO" are a little tighter than in Figma.
- **Linux:** JavaFX 25 needs GTK 3.20 or newer.
- **Deleting is permanent.** There's no undo (the confirmation dialog says so). To recover from
  mistakes while testing, copy `notes.txt` somewhere safe first.
- **One user, one computer.** Notes are stored locally and don't sync between computers.
- **Hand-editing `notes.txt`:** a line that doesn't match the format is skipped when loading, not
  repaired. Tabs and line breaks inside a note are stored as `\t` and `\n`.
