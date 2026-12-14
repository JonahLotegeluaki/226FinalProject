import java.awt.Component;
import java.io.IOException;
import javax.swing.UIManager;
import controller.CareController;
import controller.DashboardController;
import controller.NavigationController;
import controller.PatientController;
import gui.CarePanel;
import gui.DashboardPanel;
import gui.Fonts;
import gui.MainWindow;
import gui.NavigationPanel;
import gui.PatientPanel;
import structures.AppData;
import structures.HospitalGraph;
import com.formdev.flatlaf.*;

public class Main {
    private static CareController ctCare;
    private static MainWindow window;
    private static AppData ad;
    private static HospitalGraph graph;
    private static DashboardController ctDasboard;
    private static PatientController ctPatient;
    private static NavigationController ctNavigation;
    // If null, this will upon saving prompt the user to enter a save filename
    private static String sessionFilename;

    public static void main(String[] args) {
        // Set up themeing
        FlatDarkLaf.setup();
        // The name of the loaded file
        sessionFilename = null;
        // Set up window and add event listeners for menu bar items
        // The controller classes will handle events for the panels
        UIManager.put("defaultFont", Fonts.REGULAR.deriveFont(16f));
        UIManager.put("TabbedPane.showTabSeparators", true);
        window = new MainWindow(() -> {
            ctDasboard.updateDashboard();
        });
        ad = new AppData();
        graph = new HospitalGraph();

        window.getOpenMenuItem().addActionListener(e -> {
            ad = openSession();
            reloadControllers();
        });
        window.getSaveMenuItem().addActionListener(e -> saveSession());
        window.getSaveAsMenuItem().addActionListener(e -> saveSessionAs());
        window.getExitMenuItem().addActionListener(e -> System.exit(0));

        // Update the dashboard whenever it is switched to
        window.getTabs().addChangeListener(e -> {
            Component tab = window.getTabs().getSelectedComponent();
            if (tab == window.getPanel(0))
                ctDasboard.updateDashboard();
            else if (tab == window.getPanel(1))
                ctPatient.updateRegistryCount();
        });

        // Create controllers
        ctDasboard = new DashboardController(window, (DashboardPanel) window.getPanel(0), ad);
        ctPatient = new PatientController(window, (PatientPanel) window.getPanel(1), ad);
        ctCare = new CareController(window, (CarePanel) window.getPanel(2), ad);
        ctNavigation = new NavigationController((NavigationPanel) window.getPanel(3), graph);
    }

    static AppData openSession() {
        String filename = window.getFilenameOpen("Open a session");
        if (filename == null)
            return ad; // The user canceled
        try {
            AppData ad = AppData.loadFromFile(filename);
            window.setSessionName(new java.io.File(filename).getName());
            sessionFilename = filename;
            window.setSessionModified(false);
            return ad;
        } catch (IOException e) {
            window.errorDialog("File Load Error", "Failed to load file \"" + filename + "\": " + e.getMessage());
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
        // Select a filename, and then call the save method
        sessionFilename = window.getFilenameSave("Save the Session");
        if (sessionFilename == null)
            // The user canceled
            return;

        // Make sure it has the proper extension
        if (!sessionFilename.endsWith(".json"))
            sessionFilename = sessionFilename + ".json";

        // Rename the window
        window.setSessionName(new java.io.File(sessionFilename).getName());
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