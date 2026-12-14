package gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import net.miginfocom.swing.MigLayout;
import staff.StaffMember;

public class DashboardPanel extends JPanel {

    // Waiting room
    private JLabel waitingRoomLabel;
    private JTextArea waitingRoomArea;

    // Staff overview
    private JLabel staffLabel;
    private JTextArea staffArea;
    private JButton staffUrgentAssignButton;

    // Appointment entry
    private JTextField patientIDField;
    private JComboBox<StaffMember> doctorBox;
    private JTextField dateTimeField;
    private JComboBox<String> confirmationBox;
    private JButton addAppointmentButton;

    // Upcoming appointments
    private JTable appointmentTable;
    private DefaultTableModel appointmentTableModel;

    public DashboardPanel() {
        setLayout(new BorderLayout(10, 10));

        // Top section: Waiting room and staff overview
        JPanel overviewPanel = new JPanel(new GridLayout(1, 2, 15, 0));

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));

        waitingRoomLabel = new JLabel("Waiting Room: 0");
        waitingRoomArea = new JTextArea(5, 20);
        waitingRoomArea.setEditable(false);
        waitingRoomArea.setText(
                "Triage 1: 0 waiting\n" +
                        "Triage 2: 0 waiting\n" +
                        "Triage 3: 0 waiting\n" +
                        "Triage 4: 0 waiting");

        leftPanel.add(waitingRoomLabel);
        leftPanel.add(new JScrollPane(waitingRoomArea));

        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new MigLayout("insets 5, gap 5, wrap 1", "[grow, fill]"));

        staffLabel = new JLabel("Total Staff: 0");
        staffArea = new JTextArea(3, 20);
        staffArea.setEditable(false);
        staffArea.setText(
                "Lowest load: \"\", 0\n" +
                        "Highest load: \"\", 0\n" +
                        "Idle: 0");
        staffUrgentAssignButton = new JButton("Assign Staff to Most Urgent Case");
        rightPanel.add(staffLabel);
        rightPanel.add(new JScrollPane(staffArea));
        rightPanel.add(staffUrgentAssignButton);

        overviewPanel.add(leftPanel);
        overviewPanel.add(rightPanel);

        // Appointment entry section
        JPanel appointmentEntryPanel = new JPanel(new GridLayout(2, 5, 8, 5));
        appointmentEntryPanel.setBorder(
                BorderFactory.createTitledBorder("Add Appointment"));

        patientIDField = new JTextField();

        doctorBox = new JComboBox<>();
        doctorBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                if (value instanceof StaffMember) {
                    StaffMember doctor = (StaffMember) value;
                    setText(doctor.getName() + " (" + doctor.getStaffId() + ")");
                }

                return this;
            }
        });

        dateTimeField = new JTextField();
        confirmationBox = new JComboBox<>(
                new String[] { "Pending", "Confirmed" });

        addAppointmentButton = new JButton("Add Appointment");

        appointmentEntryPanel.add(new JLabel("Patient ID:"));
        appointmentEntryPanel.add(new JLabel("Assigned Doctor:"));
        appointmentEntryPanel.add(new JLabel("Date & Time:"));
        appointmentEntryPanel.add(new JLabel("Confirmation:"));
        appointmentEntryPanel.add(new JLabel(""));

        appointmentEntryPanel.add(patientIDField);
        appointmentEntryPanel.add(doctorBox);
        appointmentEntryPanel.add(dateTimeField);
        appointmentEntryPanel.add(confirmationBox);
        appointmentEntryPanel.add(addAppointmentButton);

        // Upcoming appointments table
        String[] columns = {
                "Patient ID",
                "Assigned Doctor",
                "Appointment Date & Time",
                "Confirmation"
        };

        appointmentTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        appointmentTable = new JTable(appointmentTableModel);
        appointmentTable.setFillsViewportHeight(true);

        JPanel appointmentTablePanel = new JPanel(new BorderLayout());
        appointmentTablePanel.setBorder(
                BorderFactory.createTitledBorder("Upcoming Appointments"));
        appointmentTablePanel.add(
                new JScrollPane(appointmentTable),
                BorderLayout.CENTER);

        // Combine appointment form and table
        JPanel appointmentPanel = new JPanel(new BorderLayout(5, 10));
        appointmentPanel.add(appointmentEntryPanel, BorderLayout.NORTH);
        appointmentPanel.add(appointmentTablePanel, BorderLayout.CENTER);

        // Main dashboard layout
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(overviewPanel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(appointmentPanel, BorderLayout.CENTER);
    }

    // Waiting room getters
    public JLabel getWaitingRoomLabel() {
        return waitingRoomLabel;
    }

    public JTextArea getWaitingRoomArea() {
        return waitingRoomArea;
    }

    // Staff getters
    public JLabel getStaffLabel() {
        return staffLabel;
    }

    public JTextArea getStaffArea() {
        return staffArea;
    }

    public void updateStaffOverview(
            int totalStaff,
            String workloadSummary) {

        staffLabel.setText("Total Staff: " + totalStaff);
        staffArea.setText(workloadSummary);
    }

    // Appointment getters
    public String getAppointmentPatientID() {
        return patientIDField.getText().trim();
    }

    public StaffMember getSelectedDoctor() {
        return (StaffMember) doctorBox.getSelectedItem();
    }

    public String getAppointmentDateTime() {
        return dateTimeField.getText().trim();
    }

    public boolean isAppointmentConfirmed() {
        return confirmationBox.getSelectedItem().equals("Confirmed");
    }

    public void addDoctor(StaffMember doctor) {
        doctorBox.addItem(doctor);
    }

    public void clearAppointmentFields() {
        patientIDField.setText("");
        dateTimeField.setText("");
        confirmationBox.setSelectedIndex(0);
    }

    public void clearDoctors() {
        doctorBox.removeAllItems();
    }

    public void addAppointmentRow(
            String patientID,
            String doctorName,
            String dateTime,
            String confirmation) {

        appointmentTableModel.addRow(new Object[] {
                patientID,
                doctorName,
                dateTime,
                confirmation
        });
    }

    public void clearAppointmentTable() {
        appointmentTableModel.setRowCount(0);
    }

    public void setAddAppointmentListener(ActionListener listener) {
        for (ActionListener oldListener : addAppointmentButton.getActionListeners())
            addAppointmentButton.removeActionListener(oldListener);
        addAppointmentButton.addActionListener(listener);
    }

    public int getDoctorCount() {
        return doctorBox.getItemCount();
    }

    public StaffMember getDoctorAt(int index) {
        return doctorBox.getItemAt(index);
    }

    public void setSelectedDoctor(StaffMember doctor) {
        doctorBox.setSelectedItem(doctor);
    }

    public JTable getAppointmentTable() {
        return appointmentTable;
    }

    public void setUrgentAssignListenet(ActionListener listener) {
        for (ActionListener old : staffUrgentAssignButton.getActionListeners())
            staffUrgentAssignButton.removeActionListener(old);
        staffUrgentAssignButton.addActionListener(listener);
    }
}
