
package gui;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.Timer;
import javax.swing.filechooser.FileNameExtensionFilter;

import net.miginfocom.swing.MigLayout;

public class MainWindow extends JFrame {

    private DashboardPanel dashboardPanel;
    private PatientPanel patientPanel;
    private CarePanel carePanel;
    private NavigationPanel navigationPanel;

    private JMenuBar menuBar;
    private JMenuItem openMenuItem;
    private JMenuItem saveMenuItem;
    private JMenuItem saveAsMenuItem;
    private JMenuItem exitMenuItem;

    private JTabbedPane tabs;
    private JLabel clockLabel;
    private Timer timer;
    private String sessionFilename;

    // Normal constructor: displays the window and starts the clock
    public MainWindow(Runnable timerFn) {
        this(timerFn, true);
    }

    // Second constructor: allows tests to create the GUI without displaying it
    public MainWindow(Runnable timerFn, boolean showWindow) {
        sessionFilename = "[unsaved]";
        setTitle(sessionFilename + " <> Hospital Management");
        setSize(1000, 800);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // The menu bar
        menuBar = new JMenuBar();

        // File menu
        JMenu fileMenu = new JMenu("File");

        openMenuItem = new JMenuItem("Open");
        saveMenuItem = new JMenuItem("Save");
        saveAsMenuItem = new JMenuItem("Save As");
        exitMenuItem = new JMenuItem("Exit");

        fileMenu.add(openMenuItem);
        fileMenu.add(saveMenuItem);
        fileMenu.add(saveAsMenuItem);
        fileMenu.add(exitMenuItem);

        menuBar.add(fileMenu);
        setJMenuBar(menuBar);

        // Create a layout with a fixed size clock bar and fill the rest with content
        setLayout(new MigLayout("insets 20 20 20 20, gap 10", "[grow, fill]",
                "[]15[grow, fill]"));

        // Clock setup
        clockLabel = new JLabel();
        clockLabel.setFont(clockLabel.getFont().deriveFont(20f));
        JPanel clockPanel = new JPanel(new MigLayout("insets 0, fillx", "[grow, fill][450px!][grow, fill]"));
        clockPanel.add(new JPanel(), "grow");
        clockPanel.add(clockLabel, "growx");
        clockPanel.add(new JPanel(), "grow");
        add(clockPanel, "wrap");

        // Create dashboard and other panels
        dashboardPanel = new DashboardPanel();
        patientPanel = new PatientPanel();
        carePanel = new CarePanel();
        navigationPanel = new NavigationPanel();

        tabs = new JTabbedPane();

        tabs.addTab("Dashboard", dashboardPanel);
        tabs.addTab("Patient", patientPanel);
        tabs.addTab("Care", carePanel);
        tabs.addTab("Navigation", navigationPanel);

        add(tabs, "align center");
        setVisible(true);

        // Display the window only when requested
        setVisible(showWindow);

        // Clock setup
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(
                "EEEE, MMMM d, yyyy  HH:mm:ss");

        clockLabel.setText(LocalDateTime.now().format(formatter));

        timer = new Timer(1000, e -> {
            clockLabel.setText(
                    LocalDateTime.now().format(formatter));

            timerFn.run();
        });

        // Start timer only for the actual application
        if (showWindow) {
            timer.start();
        }
    }

    public void setSessionModified(boolean val) {
        if (val) {
            setTitle("*" + sessionFilename
                    + " <> Hospital Management");
        } else {
            setTitle(sessionFilename
                    + " <> Hospital Management");
        }
    }

    public JMenuItem getOpenMenuItem() {
        return openMenuItem;
    }

    public JMenuItem getSaveMenuItem() {
        return saveMenuItem;
    }

    public JMenuItem getSaveAsMenuItem() {
        return saveAsMenuItem;
    }

    public JMenuItem getExitMenuItem() {
        return exitMenuItem;
    }

    public JTabbedPane getTabs() {
        return tabs;
    }

    public void setSessionName(String text) {
        if (text == null) {
            sessionFilename = "[unsaved]";
        } else {
            sessionFilename = text;
        }

        setTitle(sessionFilename
                + " <> Hospital Management");
    }

    // Return the requested panel if in range
    public JPanel getPanel(int index) {
        return index >= 0 && index < 4
                ? new JPanel[] {
                        dashboardPanel,
                        patientPanel,
                        carePanel,
                        navigationPanel
                }[index]
                : null;
    }

    // Called when Main wants a filename to open
    public String getFilenameOpen(String dialogTitle) {
        JFileChooser fc = new JFileChooser();

        fc.setDialogTitle(dialogTitle);
        fc.setAcceptAllFileFilterUsed(false);
        fc.addChoosableFileFilter(
                new FileNameExtensionFilter("JSON files (*.json)", "json"));
        fc.setCurrentDirectory(new File(System.getProperty("user.dir")));

        int res = fc.showOpenDialog(this);

        if (res != JFileChooser.APPROVE_OPTION)
            return null;
        }

        return fc.getSelectedFile().getAbsolutePath();
    }

    // Save file chooser
    // Called when Main wants a filename to save to
    public String getFilenameSave(String dialogTitle) {
        JFileChooser fc = new JFileChooser();

        fc.setDialogTitle(dialogTitle);
        fc.setAcceptAllFileFilterUsed(false);
        fc.addChoosableFileFilter(
                new FileNameExtensionFilter("JSON files (*.json)", "json"));
        fc.setCurrentDirectory(new File(System.getProperty("user.dir")));

        int res = fc.showSaveDialog(this);

        if (res != JFileChooser.APPROVE_OPTION)
            return null;
        }

        return fc.getSelectedFile().getAbsolutePath();
    }

    public void errorDialog(String title, String message) {
        JOptionPane.showMessageDialog(
                this, message, title, JOptionPane.ERROR_MESSAGE);
    }
}
