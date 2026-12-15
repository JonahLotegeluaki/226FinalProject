
package controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.NoSuchElementException;

import gui.CarePanel;
import gui.MainWindow;
import hospital.TreatmentRecord;
import patient.Patient;
import staff.Seniority;
import staff.StaffMember;
import structures.AppData;

public class CareController {

    private MainWindow window;
    private CarePanel panel;
    private AppData ad;
    private Patient selectedPatient;

    public CareController(MainWindow window, CarePanel panel, AppData ad) {
        this.window = window;
        this.panel = panel;
        this.ad = ad;

        // Connect the CarePanel buttons to their actions.
        panel.setPatientSelectListener(e -> selectPatient());
        panel.setAssignStaffListener(e -> assignStaff());
        panel.setUndoAssignmentListener(e -> undoAssignment());
        panel.setAddTreatmentListener(e -> addTreatment());
        panel.setDischargeListener(e -> dischargePatient());
    }

    // Safely mark the session as modified.
    private void markSessionModified() {
        if (window != null) {
            window.setSessionModified(true);
        }
    }

    // Safely display an error message when a window is available.
    private void showError(String title, String message) {
        if (window != null) {
            window.errorDialog(title, message);
        }
    }

    // Select a patient using their patient ID.
    private void selectPatient() {
        if (ad.registry == null) {
            showError("Patient Error", "No patient registry is loaded.");
            return;
        }

        String patientID = panel.getPatientID();

        Patient patient = ad.registry.getPatientByID(patientID);

        if (patient == null) {
            showError("Patient Not Found",
                    "No patient exists with ID: " + patientID);
            return;
        }

        selectedPatient = patient;
        refreshPatient();
    }

    // Display the selected patient's information and treatment history.
    private void refreshPatient() {
        if (selectedPatient == null)
            return;

        String name = selectedPatient.getFirstName() + " "
                + selectedPatient.getLastName();
        panel.setPatientDetails(
                selectedPatient.getPatientID(),
                name,
                selectedPatient.getCurrentStage());
        String staffID = selectedPatient.getAssignedStaffID();

        if (staffID == null || staffID.isEmpty()) {
            panel.setAssignedStaff("No staff assigned");
        } else {
            StaffMember staff = ad.roster.findById(staffID);
            panel.setAssignedStaff(
                    staff == null ? "Staff ID: " + staffID : staff.getName());
        }
        panel.setPatientHistory(
                ad.roster.displayHistoryForPatient(
                        selectedPatient.getPatientID()));
        panel.setPerformedByText(staffID);
    }

    // Assign the least-loaded qualified staff member.

    private void assignStaff() {
        if (selectedPatient == null) {
            showError("Patient Error", "Select a patient first.");
            return;
        }

        // Prevent assigning multiple staff members to the same patient
        String existingStaffID = selectedPatient.getAssignedStaffID();
        if (existingStaffID != null && !existingStaffID.isEmpty()) {
            showError("Assignment Error",
                    "This patient already has an assigned staff member.\nUndo the current assignment before assigning someone else.");
            return;
        }

        // Search for an eligible staff member
        try {
            Seniority required = panel.getRequiredSeniority();
            // Assign a member
            StaffMember staff = ad.roster.assignTreatment(
                    selectedPatient.getPatientID(),
                    "Staff assigned",
                    getTimestamp(),
                    required);
            selectedPatient.setAssignedStaffID(staff.getStaffId());
            markSessionModified();
            refreshPatient();
            // This patient has been served, remove them from the waiting room
            ad.waitingRoom.removeIfPresent(selectedPatient);
        } catch (NoSuchElementException e) {
            showError("Assignment Error",
                    "No qualified staff members are available.");
        }
    }

    // Undo the most recent staff assignment.
    private void undoAssignment() {
        TreatmentRecord record = ad.roster.undoLastAssignmentRecord();

        // If no assignment record exists, check the selected patient.
        if (record == null) {
            if (selectedPatient == null) {
                showError("Undo Error", "Select a patient first.");
                return;
            }

            String staffID = selectedPatient.getAssignedStaffID();

            if (staffID == null || staffID.isEmpty()) {
                showError("Undo Error",
                        "There are no staff assignments to undo.");
                return;
            }

            StaffMember staff = ad.roster.findById(staffID);

            if (staff != null) {
                ad.roster.release(staff);
            }

            selectedPatient.setAssignedStaffID(null);

            markSessionModified();
            refreshPatient();
            return;
        }

        // Undo an assignment normally when a record exists.
        Patient patient = ad.registry == null
                ? null
                : ad.registry.getPatientByID(record.getPatientID());

        if (patient != null &&
                record.getPerformedBy().equals(patient.getAssignedStaffID())) {
            patient.setAssignedStaffID(null);
        }

        markSessionModified();
        refreshPatient();
    }

    // Add a regular treatment to the selected patient's history.
    private void addTreatment() {
        if (selectedPatient == null) {
            showError("Patient Error", "Select a patient first.");
            return;
        }

        String treatment = panel.getTreatmentName();
        String staffID = panel.getPerformedBy();

        if (treatment.isEmpty() || staffID.isEmpty()) {
            showError("Missing Information",
                    "Enter a treatment and the staff member's ID.");
            return;
        }

        StaffMember staff = ad.roster.findById(staffID);

        if (staff == null) {
            showError("Staff Error",
                    "No staff member exists with ID: " + staffID);
            return;
        }

        ad.roster.addTreatment(
                selectedPatient.getPatientID(),
                treatment,
                getTimestamp(),
                staffID);

        markSessionModified();
        refreshPatient();
    }

    // Discharge the selected patient.
    private void dischargePatient() {
        if (selectedPatient == null) {
            showError("Patient Error", "Select a patient first.");
            return;
        }

        // A graphical confirmation dialog requires a window.
        if (window == null) {
            return;
        }

        String patientID = selectedPatient.getPatientID();

        int confirm = javax.swing.JOptionPane.showConfirmDialog(
                window,
                "Are you sure you want to discharge patient " + patientID + "?",
                "Confirm Discharge",
                javax.swing.JOptionPane.YES_NO_OPTION);

        if (confirm != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }

        ad.registry.removePatient(patientID);

        selectedPatient = null;

        panel.setPatientDetails("", "No patient selected", "");
        panel.setAssignedStaff("No staff assigned");
        panel.setPatientHistory("Patient discharged.");

        markSessionModified();
    }

    // Generate the timestamp used for treatment records.
    private String getTimestamp() {
        return LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }
}