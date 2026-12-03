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

    public CareController(
            MainWindow window,
            CarePanel panel,
            AppData ad) {

        this.window = window;
        this.panel = panel;
        this.ad = ad;

        panel.setPatientSelectListener(e -> selectPatient());
        panel.setAssignStaffListener(e -> assignStaff());
        panel.setUndoAssignmentListener(e -> undoAssignment());
        panel.setAddTreatmentListener(e -> addTreatment());
        panel.setDischargeListener(e -> dischargePatient());
    }

    private void selectPatient() {

        if (ad.registry == null) {

            window.errorDialog(
                    "Empty Registry",
                    "There are no patients in the registry.");

            return;
        }

        String patientID = panel.getPatientID();

        Patient patient = ad.registry.getPatientByID(patientID);

        if (patient == null) {

            window.errorDialog(
                    "Patient Not Found",
                    "The specified patient does not exist.");

            return;
        }

        selectedPatient = patient;

        panel.setCareResult(" ");
        panel.setDischargeResult(" ");
        panel.setTreatmentName("");

        refreshPatient();
    }

    private void assignStaff() {

        if (selectedPatient == null) {

            window.errorDialog(
                    "Patient Error",
                    "Select a patient first.");

            return;
        }

        if (isDischarged()) {

            panel.setCareResult(
                    "Patient has already been discharged.");

            return;
        }

        if (selectedPatient.getAssignedStaffID() != null) {

            panel.setCareResult(
                    "Patient already has assigned staff.");

            return;
        }

        if (ad.roster == null) {

            panel.setCareResult(
                    "Staff roster is empty.");

            return;
        }

        try {

            Seniority required = panel.getRequiredSeniority();

            StaffMember staff = ad.roster.assignTreatment(
                    selectedPatient.getPatientID(),
                    "Staff assigned",
                    getTimestamp(),
                    required);

            selectedPatient.setAssignedStaffID(
                    staff.getStaffId());

            panel.setCareResult(
                    "Staff successfully assigned.");

            window.setSessionModified(true);

            refreshPatient();

        } catch (NoSuchElementException ex) {

            panel.setCareResult(
                    "No qualified staff members available.");
        }
    }

    private void undoAssignment() {

        TreatmentRecord record = ad.roster.undoLastAssignmentRecord();

        if (record == null) {

            panel.setCareResult(
                    "There are no staff assignments to undo.");

            return;
        }

        Patient patient = ad.registry == null
                ? null
                : ad.registry.getPatientByID(
                        record.getPatientID());

        if (patient != null
                && record.getPerformedBy()
                        .equals(patient.getAssignedStaffID())) {

            patient.setAssignedStaffID(null);
        }

        panel.setCareResult(
                "Last assignment successfully undone.");

        window.setSessionModified(true);

        if (selectedPatient != null) {
            refreshPatient();
        }
    }

    private void addTreatment() {

        if (selectedPatient == null) {
            return;
        }

        if (isDischarged()) {
            return;
        }

        if (ad.roster == null) {

            panel.setCareResult(
                    "Staff roster is empty.");

            return;
        }

        if (selectedPatient.getAssignedStaffID() == null) {

            panel.setCareResult(
                    "Assign staff before adding treatment.");

            return;
        }

        String treatment = panel.getTreatmentName();

        if (treatment.isEmpty()) {

            panel.setCareResult(
                    "Enter a treatment name.");

            return;
        }

        String performedBy = panel.getPerformedBy();

        if (performedBy.isEmpty()) {

            performedBy = selectedPatient.getAssignedStaffID();
        }

        StaffMember staff = ad.roster.findById(performedBy);

        if (staff == null) {

            panel.setCareResult(
                    "Staff member does not exist.");

            return;
        }

        ad.roster.addTreatment(
                selectedPatient.getPatientID(),
                treatment,
                getTimestamp(),
                performedBy);

        panel.setCareResult(
                "Treatment successfully recorded.");

        panel.setTreatmentName("");
        panel.setPerformedBy(
                selectedPatient.getAssignedStaffID());

        window.setSessionModified(true);

        refreshPatient();
    }

    private void dischargePatient() {

        if (selectedPatient == null) {
            return;
        }

        if (isDischarged()) {

            panel.setDischargeResult(
                    "Patient already discharged.");

            return;
        }

        String staffID = selectedPatient.getAssignedStaffID();

        if (staffID != null) {

            StaffMember staff = ad.roster.getStaffById(staffID);

            if (staff != null) {
                ad.roster.release(staff);
            }
        }

        selectedPatient.setAssignedStaffID(null);
        selectedPatient.setCurrentStage("Discharged");

        panel.setDischargeResult(
                "Patient successfully discharged.");

        panel.setCareResult(" ");

        window.setSessionModified(true);

        refreshPatient();
    }

    private void refreshPatient() {

        if (selectedPatient == null) {
            return;
        }

        panel.setPatientDetails(
                selectedPatient.getPatientID(),
                selectedPatient.getFirstName() + " "
                        + selectedPatient.getLastName(),
                selectedPatient.getCurrentStage());

        String staffID = selectedPatient.getAssignedStaffID();

        if (staffID == null) {

            panel.setAssignedStaff("Unassigned");
            panel.setPerformedBy("");

        } else {

            panel.setAssignedStaff(staffID);
            panel.setPerformedBy(staffID);
        }

        panel.setAssignStaffEnabled(
                staffID == null && !isDischarged());

        panel.setAddTreatmentEnabled(
                staffID != null && !isDischarged());

        panel.setDischargeEnabled(
                !isDischarged());

        if (ad.roster != null) {

            panel.setPatientHistory(
                    ad.roster.getTreatmentHistoryText(
                            selectedPatient.getPatientID()));

        } else {

            panel.setPatientHistory(
                    "No treatments recorded.");
        }
    }

    private boolean isDischarged() {

        return "Discharged".equalsIgnoreCase(
                selectedPatient.getCurrentStage());
    }

    private String getTimestamp() {

        return LocalDateTime.now().format(
                DateTimeFormatter.ofPattern(
                        "yyyy-MM-dd HH:mm"));
    }
}