
package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import staff.Seniority;

public class CarePanel extends JPanel {

    // Patient selection
    private TextBox patientIDBox;
    private JButton patientSelectButton;

    // Patient information
    private JLabel patientIDLabel;
    private JLabel patientNameLabel;
    private JLabel patientStageLabel;
    private JLabel assignedStaffLabel;

    // Staff assignment
    private JButton assignStaffButton;
    private JButton undoAssignmentButton;
    private JComboBox<Seniority> seniorityBox;

    // Treatment
    private TextBox treatmentBox;
    private TextBox performedByBox;
    private JButton addTreatmentButton;

    // History and discharge
    private JTextArea historyArea;
    private JButton dischargeButton;
    private JLabel careResultLabel;
    private JLabel dischargeResultLabel;

    public CarePanel() {

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // TOP: Patient selection
        JPanel topPanel = new JPanel(new BorderLayout(10, 0));

        patientIDBox = new TextBox("Patient ID");
        patientSelectButton = new JButton("Select");

        patientIDBox.setPreferredSize(new Dimension(300, 35));
        patientSelectButton.setPreferredSize(new Dimension(90, 35));

        topPanel.add(patientIDBox, BorderLayout.CENTER);
        topPanel.add(patientSelectButton, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Main content area
        JPanel bottomPanel = new JPanel(new GridLayout(1, 2, 15, 0));

        // LEFT COLUMN
        JPanel leftColumn = new JPanel();
        leftColumn.setLayout(new BoxLayout(leftColumn, BoxLayout.Y_AXIS));
        leftColumn.setBorder(
                BorderFactory.createEmptyBorder(5, 5, 5, 5));

        patientIDLabel = styleLabel(new JLabel("Patient ID: "));
        patientNameLabel = styleLabel(new JLabel("Name: "));
        patientStageLabel = styleLabel(new JLabel("Stage: "));
        assignedStaffLabel = styleLabel(new JLabel("Assigned Staff: "));

        leftColumn.add(patientIDLabel);
        leftColumn.add(patientNameLabel);
        leftColumn.add(patientStageLabel);
        leftColumn.add(assignedStaffLabel);
        leftColumn.add(Box.createVerticalStrut(15));

        // Seniority selection
        JLabel seniorityLabel = new JLabel("Required Staff Seniority:");

        seniorityBox = new JComboBox<>(Seniority.values());

        seniorityBox.setPreferredSize(
                new Dimension(220, 32));

        seniorityBox.setMaximumSize(
                new Dimension(220, 32));

        seniorityBox.setAlignmentX(LEFT_ALIGNMENT);

        leftColumn.add(seniorityLabel);
        leftColumn.add(Box.createVerticalStrut(5));
        leftColumn.add(seniorityBox);
        leftColumn.add(Box.createVerticalStrut(10));

        // Assignment buttons
        assignStaffButton = new JButton("Assign Staff");
        undoAssignmentButton = new JButton("Undo Last Assignment");

        JPanel assignmentButtons = new JPanel(new FlowLayout(
                FlowLayout.LEFT, 8, 0));

        assignmentButtons.add(assignStaffButton);
        assignmentButtons.add(undoAssignmentButton);
        assignmentButtons.setAlignmentX(LEFT_ALIGNMENT);

        leftColumn.add(assignmentButtons);
        leftColumn.add(Box.createVerticalStrut(20));

        // Treatment Section
        leftColumn.add(new JLabel("Record Treatment:"));
        leftColumn.add(Box.createVerticalStrut(5));

        treatmentBox = new TextBox("Treatment Name");

        performedByBox = new TextBox("Performed By...");

        addTreatmentButton = new JButton("Add Treatment");

        treatmentBox.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 38));

        performedByBox.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 38));

        treatmentBox.setAlignmentX(LEFT_ALIGNMENT);
        performedByBox.setAlignmentX(LEFT_ALIGNMENT);
        addTreatmentButton.setAlignmentX(LEFT_ALIGNMENT);

        leftColumn.add(treatmentBox);
        leftColumn.add(Box.createVerticalStrut(5));
        leftColumn.add(performedByBox);
        leftColumn.add(Box.createVerticalStrut(8));
        leftColumn.add(addTreatmentButton);

        careResultLabel = new JLabel(" ");
        leftColumn.add(careResultLabel);

        // RIGHT COLUMN
        JPanel rightColumn = new JPanel();
        rightColumn.setLayout(
                new BoxLayout(rightColumn, BoxLayout.Y_AXIS));

        JLabel historyLabel = styleLabel(new JLabel("Patient History"));

        historyArea = new JTextArea(20, 80);
        historyArea.setEditable(false);
        historyArea.setLineWrap(true);
        historyArea.setWrapStyleWord(true);

        JScrollPane historyScrollPane = new JScrollPane(historyArea);

        historyScrollPane.setPreferredSize(
                new Dimension(450, 400));

        dischargeButton = new JButton("Discharge Patient");

        dischargeResultLabel = new JLabel(" ");

        JPanel dischargePanel = new JPanel(new FlowLayout(
                FlowLayout.RIGHT));

        dischargePanel.add(dischargeButton);

        rightColumn.add(historyLabel);
        rightColumn.add(Box.createVerticalStrut(5));
        rightColumn.add(historyScrollPane);
        rightColumn.add(Box.createVerticalStrut(5));
        rightColumn.add(dischargePanel);
        rightColumn.add(dischargeResultLabel);

        bottomPanel.add(leftColumn);
        bottomPanel.add(rightColumn);

        add(bottomPanel, BorderLayout.CENTER);

        // Disabled until a patient is selected
        assignStaffButton.setEnabled(false);
        addTreatmentButton.setEnabled(false);
        dischargeButton.setEnabled(false);
    }

    private JLabel styleLabel(JLabel label) {
        label.setFont(label.getFont().deriveFont(18f));
        return label;
    }

    public Seniority getRequiredSeniority() {
        return (Seniority) seniorityBox.getSelectedItem();
    }

    // Update displayed information
    public void setPatientDetails(String id, String name, String stage) {
        patientIDLabel.setText("Patient ID: " + id);
        patientNameLabel.setText("Name: " + name);
        patientStageLabel.setText("Stage: " + stage);
    }

    public void setAssignmentResult(String result) {
        historyArea.setText(result);
    }

    // Button listeners

    public void setPatientSelectListener(ActionListener listener) {
        for (ActionListener old : patientSelectButton.getActionListeners()) {
            patientSelectButton.removeActionListener(old);
        }
        patientSelectButton.addActionListener(listener);
    }

    public void setAssignStaffListener(ActionListener listener) {
        for (ActionListener old : assignStaffButton.getActionListeners()) {
            assignStaffButton.removeActionListener(old);
        }
        assignStaffButton.addActionListener(listener);
    }

    public void setUndoAssignmentListener(ActionListener listener) {
        for (ActionListener old : undoAssignmentButton.getActionListeners()) {
            undoAssignmentButton.removeActionListener(old);
        }
        undoAssignmentButton.addActionListener(listener);
    }

    public void setAddTreatmentListener(ActionListener listener) {
        for (ActionListener old : addTreatmentButton.getActionListeners()) {
            addTreatmentButton.removeActionListener(old);
        }
        addTreatmentButton.addActionListener(listener);
    }

    public void setDischargeListener(ActionListener listener) {
        for (ActionListener old : dischargeButton.getActionListeners()) {
            dischargeButton.removeActionListener(old);
        }
        dischargeButton.addActionListener(listener);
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
