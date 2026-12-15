package controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.swing.JOptionPane;

import gui.DashboardPanel;
import gui.MainWindow;
import hospital.Appointment;
import hospital.EmergencyWaitingRoom;
import patient.Patient;
import staff.Seniority;
import staff.StaffMember;
import structures.AppData;

public class DashboardController {

    private DashboardPanel panel;
    private AppData ad;
    private MainWindow window;

    private final DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final DateTimeFormatter displayFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a");

    public DashboardController(MainWindow window, DashboardPanel panel, AppData data) {
        if (panel == null) {
            throw new IllegalArgumentException("Dashboard panel cannot be null.");
        }

        this.window = window;
        this.panel = panel;
        this.ad = data;

        // Set up buttons
        panel.setAddAppointmentListener(e -> addAppointment());
        panel.setUrgentAssignListenet(e -> assignUrgent());

        updateDashboard();
    }

    // Updates all dashboard information
    public void updateDashboard() {

        // Initialize the waiting room if necessary
        if (ad.waitingRoom == null) {
            ad.waitingRoom = new EmergencyWaitingRoom();
        }

        // Update waiting room information
        panel.getWaitingRoomLabel().setText(
                String.format("Waiting Room: %d", ad.waitingRoom.size()));

        String waitingRoomText = String.format(
                "Triage 1: %d waiting\n" +
                        "Triage 2: %d waiting\n" +
                        "Triage 3: %d waiting\n" +
                        "Triage 4: %d waiting",
                ad.waitingRoom.queueLevelSize(1),
                ad.waitingRoom.queueLevelSize(2),
                ad.waitingRoom.queueLevelSize(3),
                ad.waitingRoom.queueLevelSize(4));

        panel.getWaitingRoomArea().setText(waitingRoomText);

        // Initialize appointment list if necessary
        if (ad.appointments == null) {
            ad.appointments = new ArrayList<>();
        }

        // Update doctor dropdown
        updateDoctorDropdown();

        // Update upcoming appointments table
        updateAppointmentTable();
        // Update staff workload information
        updateStaffWorkload();
    }

    // Loads all residents and attending physicians into the dropdown
    private void updateDoctorDropdown() {
        StaffMember selectedDoctor = panel.getSelectedDoctor();

        panel.clearDoctors();

        if (ad.roster == null)
            return;

        for (StaffMember doctor : ad.roster.getDoctors()) {
            panel.addDoctor(doctor);
        }

        if (selectedDoctor != null) {
            for (int i = 0; i < panel.getDoctorCount(); i++) {
                StaffMember doctor = panel.getDoctorAt(i);

                if (doctor.getStaffId().equals(selectedDoctor.getStaffId())) {
                    panel.setSelectedDoctor(doctor);
                    break;
                }
            }
        }
    }

    // Calculate staff workload statistics.
    private void updateStaffWorkload() {

        if (ad.roster == null || ad.roster.size() == 0) {
            panel.updateStaffOverview(0, "No staff members available.");
            return;
        }

        List<StaffMember> staff = ad.roster.getAllStaff();

        StaffMember highestLoad = staff.get(0);
        StaffMember lowestLoad = staff.get(0);

        int idleCount = 0;

        for (StaffMember member : staff) {

            int load = member.getCaseLoad();

            if (load > highestLoad.getCaseLoad()) {
                highestLoad = member;
            }

            if (load < lowestLoad.getCaseLoad()) {
                lowestLoad = member;
            }

            if (load == 0) {
                idleCount++;
            }
        }

        String summary = String.format(
                "Lowest load: %s, %d cases%n" +
                        "Highest load: %s, %d cases%n" +
                        "Idle: %d",
                lowestLoad.getName(),
                lowestLoad.getCaseLoad(),
                highestLoad.getName(),
                highestLoad.getCaseLoad(),
                idleCount);

        panel.updateStaffOverview(staff.size(), summary);
    }

    // Adds a new appointment
    private void addAppointment() {

        // Get appointment information
        String patientID = panel.getAppointmentPatientID();
        StaffMember doctor = panel.getSelectedDoctor();
        String dateTimeText = panel.getAppointmentDateTime();
        boolean confirmed = panel.isAppointmentConfirmed();

        // Check for missing information
        if (patientID.isEmpty() || dateTimeText.isEmpty() || doctor == null) {
            JOptionPane.showMessageDialog(
                    panel,
                    "Please fill out all appointment fields and select a doctor.",
                    "Missing Information",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Check that the patient exists
        if (ad.registry == null) {
            JOptionPane.showMessageDialog(
                    panel,
                    "No patient registry is loaded.",
                    "Patient Not Found",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        Patient patient = ad.registry.getPatientByID(patientID);

        if (patient == null) {
            JOptionPane.showMessageDialog(
                    panel,
                    "No patient exists with ID: " + patientID,
                    "Patient Not Found",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Check that the selected doctor is still in the roster
        StaffMember assignedDoctor = ad.roster.findById(doctor.getStaffId());

        if (assignedDoctor == null ||
                !ad.roster.getDoctors().contains(assignedDoctor)) {

            JOptionPane.showMessageDialog(
                    panel,
                    "Please select a valid doctor.",
                    "Invalid Doctor",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Validate appointment date and time
        LocalDateTime appointmentDateTime;

        try {
            appointmentDateTime = LocalDateTime.parse(
                    dateTimeText,
                    inputFormatter);

        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(
                    panel,
                    "Please enter the date and time in this format:\n" +
                            "yyyy-MM-dd HH:mm\n\n" +
                            "Example: 2026-12-05 10:30",
                    "Invalid Date",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Appointments must be in the future
        if (!appointmentDateTime.isAfter(LocalDateTime.now())) {
            JOptionPane.showMessageDialog(
                    panel,
                    "Appointment date and time must be in the future.",
                    "Invalid Date",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Create and save the appointment
        Appointment appointment = new Appointment(
                patientID,
                assignedDoctor.getStaffId(),
                appointmentDateTime.format(inputFormatter),
                confirmed);

        ad.appointments.add(appointment);

        // Mark the session as modified
        window.setSessionModified(true);

        // Clear the form and refresh the dashboard
        panel.clearAppointmentFields();

        updateDashboard();
    }

    // Displays upcoming appointments in chronological order
    private void updateAppointmentTable() {

        panel.clearAppointmentTable();

        LocalDateTime now = LocalDateTime.now();

        List<Appointment> upcomingAppointments = new ArrayList<>();

        for (Appointment appointment : ad.appointments) {

            try {
                LocalDateTime dateTime = LocalDateTime.parse(
                        appointment.getDateTime(),
                        inputFormatter);

                if (dateTime.isAfter(now)) {
                    upcomingAppointments.add(appointment);
                }

            } catch (DateTimeParseException ex) {
                // Skip appointments containing invalid dates
            }
        }

        // Sort appointments from soonest to latest
        upcomingAppointments.sort(
                Comparator.comparing(appointment -> LocalDateTime.parse(
                        appointment.getDateTime(),
                        inputFormatter)));

        // Add appointments to the table
        for (Appointment appointment : upcomingAppointments) {

            StaffMember doctor = ad.roster.findById(
                    appointment.getDoctorID());

            String doctorName = doctor == null
                    ? "Unknown Doctor"
                    : doctor.getName();

            LocalDateTime dateTime = LocalDateTime.parse(
                    appointment.getDateTime(),
                    inputFormatter);

            String formattedDate = dateTime.format(displayFormatter);

            String confirmation = appointment.isConfirmed()
                    ? "Confirmed"
                    : "Pending";

            panel.addAppointmentRow(
                    appointment.getPatientID(),
                    doctorName,
                    formattedDate,
                    confirmation);
        }
    }

    private void assignUrgent() {
        // Get the most urgent patient
        Patient p = ad.waitingRoom.nextPatient();

        if (p == null)
            return;

        // Get the patient directly from the registry
        Patient patient = ad.registry.getPatientByID(p.getPatientID());

        if (patient == null)
            return;

        // Prevent duplicate staff assignments
        String existingStaffID = patient.getAssignedStaffID();

        if (existingStaffID != null && !existingStaffID.isEmpty()) {
            JOptionPane.showMessageDialog(panel,
                    "This patient already has an assigned staff member.");
            updateDashboard();
            return;
        }

        try {
            // Assign a qualified staff member
            StaffMember staff = ad.roster.assignTreatment(
                    patient.getPatientID(),
                    "Staff assigned",
                    LocalDateTime.now().format(inputFormatter),
                    Seniority.values()[4 - patient.getTriageLevel()]);

            // Update the patient's assigned staff ID
            patient.setAssignedStaffID(staff.getStaffId());

            window.setSessionModified(true);
            updateDashboard();

        } catch (java.util.NoSuchElementException e) {
            // Return the patient to the waiting room if assignment fails
            ad.waitingRoom.addPatient(p);

            JOptionPane.showMessageDialog(panel,
                    "No qualified staff members are available.");

            updateDashboard();
        }
    }
}
