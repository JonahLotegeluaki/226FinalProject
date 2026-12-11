
package gui;

import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;

import net.miginfocom.swing.MigLayout;

public class PatientPanel extends JPanel {

    private JPanel leftPanel;
    private JPanel rightPanel;

    // Left panel components
    private JLabel patientSearchLabel;
    private JLabel registrySizeLabel;
    private TextBox patientSearchBox;
    private JTextArea patientSearchResultArea;
    private JButton searchButton;

    // Right panel components
    private JLabel patientAddLabel;
    private TextBox patientIDBox;
    private TextBox firstNameBox;
    private TextBox lastNameBox;
    private TextBox triageLevelBox;
    private TextBox ageBox;
    private TextBox complaintBox;
    private TextBox stageBox;
    private TextBox insuranceIDBox;
    private TextBox roomBox;
    private JButton addPatientButton;
    private JTextArea addPatientResultArea;

    public PatientPanel() {
        setLayout(new MigLayout("insets 5%, gap 10, fillx", "[50%][50%]"));

        leftPanel = new JPanel();
        leftPanel.setLayout(new MigLayout("gap 10, wrap 1, align right", "[grow, fill]"));

        rightPanel = new JPanel();
        rightPanel.setLayout(new MigLayout("gap 10, wrap 1, align left", "[grow, fill]"));

        // LEFT PANEL: Patient Search
        patientSearchLabel = new JLabel("Search Registry", JLabel.CENTER);
        registrySizeLabel = new JLabel("Registry: 0 patients", JLabel.LEFT);

        patientSearchBox = new TextBox("Enter Patient ID...");

        patientSearchResultArea = new JTextArea(20, 50);
        patientSearchResultArea.setEnabled(false);
        patientSearchResultArea.setFont(
                new Font(Font.MONOSPACED, Font.BOLD, 16));

        patientSearchResultArea.setText(
                "  Patient ID:\n" +
                        "        Name:\n" +
                        "         Age:\n" +
                        "   Complaint:\n" +
                        "Triage Level:\n" +
                        "       Stage:\n" +
                        "        Room:\n" +
                        "Arrival Hour:\n" +
                        "Insurance ID:");
        patientSearchResultArea.setLineWrap(true);

        searchButton = new JButton("Search");

        leftPanel.add(patientSearchLabel);
        leftPanel.add(registrySizeLabel);
        leftPanel.add(patientSearchBox);
        leftPanel.add(searchButton);
        leftPanel.add(patientSearchResultArea);

        // RIGHT PANEL: Add Patient
        patientAddLabel = new JLabel("Add Patient", JLabel.CENTER);

        patientIDBox = new TextBox("*Patient ID");
        firstNameBox = new TextBox("*First Name");
        lastNameBox = new TextBox("*Last Name");
        ageBox = new TextBox("*Age");
        complaintBox = new TextBox("*Primary Complaint");
        triageLevelBox = new TextBox("*Triage Level (1-4)");
        stageBox = new TextBox("Process Stage");
        insuranceIDBox = new TextBox("Insurance ID");
        roomBox = new TextBox("Room");

        addPatientButton = new JButton("Add Patient");

        addPatientResultArea = new JTextArea(3, 40);
        addPatientResultArea.setEnabled(false);
        addPatientResultArea.setText("Patient add results\nPlaceholder");

        rightPanel.add(patientAddLabel);
        rightPanel.add(patientIDBox);
        rightPanel.add(firstNameBox);
        rightPanel.add(lastNameBox);
        rightPanel.add(ageBox);
        rightPanel.add(complaintBox);
        rightPanel.add(triageLevelBox);
        rightPanel.add(stageBox);
        rightPanel.add(insuranceIDBox);
        rightPanel.add(roomBox);
        rightPanel.add(addPatientButton);
        rightPanel.add(addPatientResultArea);

        add(leftPanel);
        add(rightPanel);
    }

    // Search functionality
    public void setSearchButtonActionListener(ActionListener al) {
        ActionListener[] als = searchButton.getActionListeners();

        for (ActionListener a : als) {
            searchButton.removeActionListener(a);
        }

        searchButton.addActionListener(al);
    }

    public String getPatientSearchID() {
        return patientSearchBox.getText();
    }

    public void setSearchResultText(String text) {
        patientSearchResultArea.setText(text);
    }

    // Add Patient functionality
    public void setAddPatientButtonActionListener(ActionListener al) {
        ActionListener[] als = addPatientButton.getActionListeners();

        for (ActionListener a : als) {
            addPatientButton.removeActionListener(a);
        }

        addPatientButton.addActionListener(al);
    }

    public TextBox getPatientIDBox() {
        return patientIDBox;
    }

    public TextBox getFirstNameBox() {
        return firstNameBox;
    }

    public TextBox getLastNameBox() {
        return lastNameBox;
    }

    public TextBox getTriageLevelBox() {
        return triageLevelBox;
    }

    public TextBox getAgeBox() {
        return ageBox;
    }

    public TextBox getComplaintBox() {
        return complaintBox;
    }

    public TextBox getStageBox() {
        return stageBox;
    }

    public TextBox getInsuranceIDBox() {
        return insuranceIDBox;
    }

    public TextBox getRoomBox() {
        return roomBox;
    }

    public JButton getAddPatientButton() {
        return addPatientButton;
    }

    public JTextArea getAddPatientResultArea() {
        return addPatientResultArea;
    }
}
