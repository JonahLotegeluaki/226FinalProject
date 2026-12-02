
package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class CarePanel extends JPanel {

    private TextBox patientIDBox;
    private JButton patientSelectButton;

    private JLabel patientIDLabel;
    private JLabel patientNameLabel;
    private JLabel patientStageLabel;
    private JLabel assignedStaffLabel;

    private JButton assignStaffButton;
    private TextBox treatmentBox;
    private TextBox performedByBox;
    private JButton addTreatmentButton;

    private JTextArea historyArea;
    private JButton dischargeButton;

    private JLabel careResultLabel;
    private JLabel dischargeResultLabel;

    public CarePanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        // The top panel
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.X_AXIS));

        patientIDBox = new TextBox("Patient ID");
        patientSelectButton = new JButton("Select");

        topPanel.add(patientIDBox);
        topPanel.add(patientSelectButton);
        add(topPanel);

        // The bottom panel
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new GridLayout(1, 2));

        // Left column
        JPanel leftColumn = new JPanel();
        leftColumn.setLayout(new BoxLayout(leftColumn, BoxLayout.Y_AXIS));

        patientIDLabel = styleLabel(new JLabel("Patient ID: "));
        patientNameLabel = styleLabel(new JLabel("Name: "));
        patientStageLabel = styleLabel(new JLabel("Stage: "));
        assignedStaffLabel = styleLabel(new JLabel("Assigned Staff: "));

        assignStaffButton = new JButton("Assign Staff");
        treatmentBox = new TextBox("Treatment Name");
        performedByBox = new TextBox("Performed By...");
        addTreatmentButton = new JButton("Add Treatment");
        careResultLabel = new JLabel(" ");

        leftColumn.add(patientIDLabel);
        leftColumn.add(patientNameLabel);
        leftColumn.add(patientStageLabel);
        leftColumn.add(assignedStaffLabel);
        leftColumn.add(assignStaffButton);
        leftColumn.add(treatmentBox);
        leftColumn.add(performedByBox);
        leftColumn.add(addTreatmentButton);
        leftColumn.add(careResultLabel);

        // Right column
        JPanel rightColumn = new JPanel();
        rightColumn.setLayout(new BoxLayout(rightColumn, BoxLayout.Y_AXIS));

        JLabel historyLabel = styleLabel(new JLabel("Patient History"));

        historyArea = new JTextArea(20, 80);
        historyArea.setEditable(false);
        historyArea.setLineWrap(true);
        historyArea.setWrapStyleWord(true);

        dischargeButton = new JButton("Discharge Patient");
        dischargeResultLabel = new JLabel(" ");

        rightColumn.add(historyLabel);
        rightColumn.add(new JScrollPane(historyArea));
        rightColumn.add(dischargeButton);
        rightColumn.add(dischargeResultLabel);

        bottomPanel.add(leftColumn);
        bottomPanel.add(rightColumn);
        add(bottomPanel);

        // Disable buttons until a patient is selected
        assignStaffButton.setEnabled(false);
        addTreatmentButton.setEnabled(false);
        dischargeButton.setEnabled(false);
    }

    private JLabel styleLabel(JLabel l) {
        l.setFont(l.getFont().deriveFont(18f));
        return l;
    }

    // Action listeners

    public void setSelectButtonActionListener(ActionListener listener) {
        patientSelectButton.addActionListener(listener);
    }

    public void setAssignStaffButtonActionListener(ActionListener listener) {
        assignStaffButton.addActionListener(listener);
    }

    public void setAddTreatmentButtonActionListener(ActionListener listener) {
        addTreatmentButton.addActionListener(listener);
    }

    public void setDischargeButtonActionListener(ActionListener listener) {
        dischargeButton.addActionListener(listener);
    }

    // Getters

    public String getPatientID() {
        return patientIDBox.getText().trim();
    }

    public String getTreatmentName() {
        return treatmentBox.getText().trim();
    }

    public String getPerformedBy() {
        return performedByBox.getText().trim();
    }

    // Setters for patient information

    public void setPatientID(String patientID) {
        patientIDLabel.setText("Patient ID: " + patientID);
    }

    public void setPatientName(String name) {
        patientNameLabel.setText("Name: " + name);
    }

    public void setPatientStage(String stage) {
        patientStageLabel.setText("Stage: " + stage);
    }

    public void setAssignedStaff(String staffID) {
        assignedStaffLabel.setText("Assigned Staff: " + staffID);
    }

    public void setPatientHistory(String history) {
        historyArea.setText(history);
    }

    public void setPerformedBy(String staffID) {
        performedByBox.setText(staffID);
    }

    public void setTreatmentName(String treatment) {
        treatmentBox.setText(treatment);
    }

    // Result messages

    public void setCareResult(String result) {
        careResultLabel.setText(result);
    }

    public void setDischargeResult(String result) {
        dischargeResultLabel.setText(result);
    }

    // Enable or disable buttons

    public void setAssignStaffEnabled(boolean enabled) {
        assignStaffButton.setEnabled(enabled);
    }

    public void setAddTreatmentEnabled(boolean enabled) {
        addTreatmentButton.setEnabled(enabled);
    }

    public void setDischargeEnabled(boolean enabled) {
        dischargeButton.setEnabled(enabled);
    }
}
