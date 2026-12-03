import java.io.IOException;
import java.io.File;

import controller.*;
import gui.CarePanel;
import gui.DashboardPanel;
import gui.MainWindow;
import gui.NavigationPanel;
import gui.PatientPanel;
import structures.AppData;
import structures.HospitalGraph;

public class Main {

    private static CareController ctCare;
    private static MainWindow window;
    private static AppData ad;
    private static CareController ctCare;
    private static DashboardController ctDasboard;
    private static PatientController ctPatient;
    private static NavigationController ctNavigation;
    // If null, this will upon saving prompt the user to enter a save filename
    private static String sessionFilename;

    public static void main(String[] args) {
        sessionFilename = null;
        // Set up window and add event listeners for menu bar items
        // The controller classes will handle events for the panels
        window = new MainWindow(() -> {
            ctDasboard.updateDashboard();
        });
        ad = new AppData();
        System.out.println(ad.graph);

        window.getOpenMenuItem().addActionListener(e -> {
            AppData loadedData = openSession();

            if (loadedData != null) {
                ad = loadedData;
                reloadControllers();
            }
        });
        window.getSaveMenuItem().addActionListener(e -> saveSession());
        window.getSaveAsMenuItem().addActionListener(e -> saveSessionAs());
        window.getExitMenuItem().addActionListener(e -> System.exit(0));

        // Update the dashboard whenever it is switched to
        window.getTabs().addChangeListener(e -> {
            if (window.getTabs().getSelectedComponent() == window.getPanel(0))
                ctDasboard.updateDashboard();
        });

        // Create controllers
        ctDasboard = new DashboardController(window, (DashboardPanel) window.getPanel(0), ad);
        ctPatient = new PatientController(window, (PatientPanel) window.getPanel(1), ad);
        ctCare = new CareController(window, (CarePanel) window.getPanel(2), ad);
        ctNavigation = new NavigationController((NavigationPanel) window.getPanel(3), graph);
    }

    static AppData openSession() {
        String filename = window.getFilenameOpen("Open a session");

        if (filename == null) {
            return null;
        }

        try {
            AppData ad = AppData.loadFromFile(filename);

            if (ad == null) {
                return null;
            }

            sessionFilename = filename;

            // Set the session name to only the last part of the file path
            window.setSessionName(new File(filename).getName());
            window.setSessionModified(false);

            return ad;

        } catch (IOException e) {
            window.errorDialog("File Load Error",
                    "Failed to load file \"" + filename + "\": " + e.getMessage());
            return null;
        }
    }

    static void saveSession() {
        // If there is no filename already, then the user must provide one
        if (sessionFilename == null) {
            saveSessionAs();
            return;
        }

        // saveSessionAs() will point back to here if called
        try {
            AppData.writeToFile(ad, sessionFilename);
            window.setSessionModified(false);
        } catch (IOException e) {
            window.errorDialog("File Save Error", "Error saving file \"" + sessionFilename + "\": " + e.getMessage());
        }
    }

    static void saveSessionAs() {
        String filename = window.getFilenameSave("Save the Session");

        if (filename == null) {
            return;
        }

        // Make sure it has the proper extension
        if (!filename.endsWith(".json")) {
            filename = filename + ".json";
        }

        sessionFilename = filename;

        // Rename the window
        window.setSessionName(new File(sessionFilename).getName());

        // Actually save
        saveSession();
    }

    // When new data is loaded (after opening a session),
    // the controllers need to be regenerated with references
    // to the new registry, roster, etc.
    static void reloadControllers() {
        ctDasboard = new DashboardController(window, (DashboardPanel) window.getPanel(0), ad);
        ctPatient = new PatientController(window, (PatientPanel) window.getPanel(1), ad);
        ctCare = new CareController(window, (CarePanel) window.getPanel(2), ad);
        ctNavigation = new NavigationController((NavigationPanel) window.getPanel(3), ad.graph);

    }
}