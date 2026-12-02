
package controller;

import java.awt.event.*;
import java.time.LocalDateTime;
import java.util.NoSuchElementException;

import gui.MainWindow;
import gui.CarePanel;
import patient.Patient;
import staff.StaffMember;
import staff.Seniority;
import structures.AppData;

public class CareController {

    private MainWindow window;
    private Patient selectedPatient;

    public CareController(MainWindow window, CarePanel panel, AppData ad) {
        this.window = window;

        // Set up patient selection
        panel.setSelectButtonActionListener(
                selectActionListener(panel, ad));

        // Set up staff assignment
        panel.setAssignStaffButtonActionListener(
                assignStaffActionListener(panel, ad));

        // Set up treatment recording
        panel.setAddTreatmentButtonActionListener(
                addTreatmentActionListener(panel, ad));

        // Set up patient discharge
        panel.setDischargeButtonActionListener(
                dischargeActionListener(panel, ad));
    }

    // Select a patient from the registry
    private ActionListener selectActionListener(CarePanel panel, AppData ad) {
        return new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                String patientID = panel.getPatientID();

                if (ad.registry == null) {
                    window.errorDialog(
                            "Empty Registry",
                            "There are no patients in the registry.");
                    return;
                }

                Patient p = ad.registry.getPatientByID(patientID);

                if (p == null) {
                    window.errorDialog(
                            "Patient Not Found",
                            "The specified patient does not exist.");
                    return;
                }

                selectedPatient = p;

                panel.setCareResult(" ");
                panel.setDischargeResult(" ");
                panel.setTreatmentName("");

                updatePatientDisplay(panel);
                updateTreatmentHistory(panel, ad);
            }
        };
    }

    // Assign a staff member to the selected patient
    private ActionListener assignStaffActionListener(CarePanel panel, AppData ad) {
        return new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                if (selectedPatient == null)
                    return;

                if (isDischarged())
                    return;

                if (selectedPatient.getAssignedStaffID() != null) {
                    panel.setCareResult("Patient already has assigned staff.");
                    return;
                }

                if (ad.roster == null) {
                    panel.setCareResult("Staff roster is empty.");
                    return;
                }

                try {
                    Seniority required = getRequiredSeniority(
                            selectedPatient.getTriageLevel());

                    StaffMember staff = ad.roster.assign(required);

                    if (staff == null) {
                        panel.setCareResult("No staff available.");
                        return;
                    }

                    selectedPatient.setAssignedStaffID(staff.getStaffId());

                    panel.setCareResult("Staff successfully assigned.");

                    updatePatientDisplay(panel);

                } catch (NoSuchElementException ex) {
                    panel.setCareResult("No eligible staff available.");

                } catch (IllegalArgumentException ex) {
                    panel.setCareResult("Invalid patient triage level.");
                }
            }
        };
    }

    // Record a treatment for the selected patient
    private ActionListener addTreatmentActionListener(CarePanel panel, AppData ad) {
        return new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                if (selectedPatient == null || isDischarged())
                    return;

                if (ad.roster == null) {
                    panel.setCareResult("Staff roster is empty.");
                    return;
                }

                String patientID = selectedPatient.getPatientID();
                String treatment = panel.getTreatmentName();
                String performedBy = panel.getPerformedBy();

                if (selectedPatient.getAssignedStaffID() == null) {
                    panel.setCareResult("Assign staff before adding treatment.");
                    return;
                }

                if (treatment.isEmpty()) {
                    panel.setCareResult("Enter a treatment name.");
                    return;
                }

                // Default to the patient's assigned staff member
                if (performedBy.isEmpty())
                    performedBy = selectedPatient.getAssignedStaffID();

                // Make sure the staff member exists
                if (ad.roster.getStaffById(performedBy) == null) {
                    panel.setCareResult("Staff member does not exist.");
                    return;
                }

                String timestamp = LocalDateTime.now().toString();

                ad.roster.recordTreatment(
                        patientID, treatment, timestamp, performedBy);

                panel.setCareResult("Treatment successfully recorded.");
                panel.setTreatmentName("");
                panel.setPerformedBy(selectedPatient.getAssignedStaffID());

                updateTreatmentHistory(panel, ad);
            }
        };
    }

    // Discharge the selected patient
    private ActionListener dischargeActionListener(CarePanel panel, AppData ad) {
        return new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                if (selectedPatient == null)
                    return;

                if (isDischarged()) {
                    panel.setDischargeResult("Patient already discharged.");
                    return;
                }

                String staffID = selectedPatient.getAssignedStaffID();

                // Release the assigned staff member
                if (staffID != null) {

                    if (ad.roster == null) {
                        panel.setDischargeResult("Staff roster is unavailable.");
                        return;
                    }

                    StaffMember staff = ad.roster.getStaffById(staffID);

                    if (staff == null) {
                        panel.setDischargeResult("Assigned staff not found.");
                        return;
                    }

                    ad.roster.release(staff);
                }

                // Update the patient's information
                selectedPatient.setAssignedStaffID(null);
                selectedPatient.setCurrentStage("Discharged");

                panel.setDischargeResult("Patient successfully discharged.");
                panel.setCareResult(" ");

                updatePatientDisplay(panel);
            }
        };
    }

    // Update the patient information displayed on the panel
    private void updatePatientDisplay(CarePanel panel) {

        panel.setPatientID(selectedPatient.getPatientID());

        panel.setPatientName(
                selectedPatient.getFirstName() + " " +
                selectedPatient.getLastName());

        panel.setPatientStage(selectedPatient.getCurrentStage());

        String staffID = selectedPatient.getAssignedStaffID();

        if (staffID == null) {
            panel.setAssignedStaff("Unassigned");
            panel.setPerformedBy("");
        } else {
            panel.setAssignedStaff(staffID);
            panel.setPerformedBy(staffID);
        }

        // Enable or disable buttons based on the patient's status
        panel.setAssignStaffEnabled(staffID == null && !isDischarged());
        panel.setAddTreatmentEnabled(staffID != null && !isDischarged());
        panel.setDischargeEnabled(!isDischarged());
    }

    // Update the treatment history displayed on the panel
    private void updateTreatmentHistory(CarePanel panel, AppData ad) {

        if (ad.roster == null) {
            panel.setPatientHistory("No treatments recorded.");
            return;
        }

        panel.setPatientHistory(
                ad.roster.getTreatmentHistoryText(
                        selectedPatient.getPatientID()));
    }

    // Check whether the patient has been discharged
    private boolean isDischarged() {
        return "Discharged".equalsIgnoreCase(
                selectedPatient.getCurrentStage());
    }

    // Determine the required staff seniority
    private Seniority getRequiredSeniority(int triageLevel) {

        switch (triageLevel) {
            case 1:
                return Seniority.ATTENDING;
            case 2:
                return Seniority.RESIDENT;
            case 3:
                return Seniority.NURSE;
            case 4:
                return Seniority.TECH;
            default:
                throw new IllegalArgumentException();
        }
    }
}
