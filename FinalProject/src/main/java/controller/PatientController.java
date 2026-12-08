
package controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalTime;

import javax.swing.JOptionPane;

import gui.MainWindow;
import gui.PatientPanel;
import patient.Patient;
import patient.PatientRegistry;
import structures.AppData;

public class PatientController {

    private MainWindow window;

    public PatientController(MainWindow window, PatientPanel panel, AppData ad) {
        this.window = window;

        // Set up patient search
        panel.setSearchButtonActionListener(searchActionListener(panel, ad));

        // Set up patient adding
        panel.setAddPatientButtonActionListener(addActionListener(panel, ad));
    }

    // Safely display an error message.
    private void showError(String title, String message) {
        if (window != null) {
            window.errorDialog(title, message);
        }
    }

    // Clears all patient input fields.
    private void clearPatientFields(PatientPanel panel) {
        panel.getPatientIDBox().setText("");
        panel.getFirstNameBox().setText("");
        panel.getLastNameBox().setText("");
        panel.getTriageLevelBox().setText("");
        panel.getAgeBox().setText("");
        panel.getComplaintBox().setText("");
        panel.getInsuranceIDBox().setText("");
        panel.getRoomBox().setText("");
        panel.getStageBox().setText("");
    }

    // Creates the action listener for the search button
    private ActionListener searchActionListener(PatientPanel panel, AppData ad) {
        return new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                String id = panel.getPatientSearchID().trim();

                if (ad.registry == null) {
                    panel.setSearchResultText(
                            "Cannot find patient \"" + id + "\": Registry is empty");
                    return;
                }

                Patient patient = ad.registry.getPatientByID(id);

                if (patient == null) {
                    panel.setSearchResultText(
                            "Cannot find patient \"" + id
                                    + "\": Could not find in registry");
                    return;
                }

                String result = String.format(
                        "  Patient ID: %s\n" +
                        "        Name: %s %s\n" +
                        "         Age: %d\n" +
                        "   Complaint: %s\n" +
                        "Triage Level: %d\n" +
                        "       Stage: %s\n" +
                        "        Room: %s\n" +
                        "Arrival Hour: %d\n" +
                        "Insurance ID: %s",
                        patient.getPatientID(),
                        patient.getFirstName(),
                        patient.getLastName(),
                        patient.getAge(),
                        patient.getChiefComplaint(),
                        patient.getTriageLevel(),
                        patient.getCurrentStage(),
                        patient.getAssignedRoom(),
                        patient.getArrivalHour(),
                        patient.getInsuranceID()
                );

                panel.setSearchResultText(result);
            }
        };
    }

    // Creates the action listener for adding a patient
    private ActionListener addActionListener(PatientPanel panel, AppData ad) {
        return new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                String patientID = panel.getPatientIDBox().getText().trim();
                String firstName = panel.getFirstNameBox().getText().trim();
                String lastName = panel.getLastNameBox().getText().trim();
                String triageLevel = panel.getTriageLevelBox().getText().trim();
                String age = panel.getAgeBox().getText().trim();
                String complaint = panel.getComplaintBox().getText().trim();
                String insuranceID = panel.getInsuranceIDBox().getText().trim();
                String room = panel.getRoomBox().getText().trim();
                String stage = panel.getStageBox().getText().trim();

                // Check required fields
                if (patientID.isEmpty()
                        || firstName.isEmpty()
                        || lastName.isEmpty()
                        || age.isEmpty()
                        || complaint.isEmpty()
                        || triageLevel.isEmpty()) {

                    showError(
                            "Missing Information",
                            "Please fill out all required (*) fields."
                    );
                    return;
                }

                try {
                    int triage = Integer.parseInt(triageLevel);
                    int patientAge = Integer.parseInt(age);

                    Patient patient = new Patient(
                            patientID,
                            firstName,
                            lastName,
                            patientAge,
                            complaint,
                            triage,
                            stage,
                            room,
                            LocalTime.now().getHour(),
                            insuranceID
                    );

                    // Initialize registry if necessary
                    if (ad.registry == null) {
                        ad.registry = new PatientRegistry();
                    }

                    // Check duplicate IDs
                    if (ad.registry.getPatientByID(patientID) != null) {
                        showError(
                                "Duplicate Patient",
                                "The specified patient ID already exists."
                        );
                        return;
                    }

                    // Add patient to waiting room
                    if (!ad.waitingRoom.addPatient(patient)) {
                        showError(
                                "Triage Lane Full",
                                "Triage lane " + patient.getTriageLevel() + " is full."
                        );
                        return;
                    }

                    // Add patient to registry
                    ad.registry.addPatient(patient);

                    // Show success message when a GUI is available
                    if (window != null) {
                        JOptionPane.showMessageDialog(
                                window,
                                "Patient added successfully!",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        window.setSessionModified(true);
                    }

                    // Clear fields after successful addition
                    clearPatientFields(panel);

                } catch (NumberFormatException ex) {
                    showError(
                            "Invalid Input",
                            "Triage level and age must be valid numbers."
                    );
                }
            }
        };
    }
}
