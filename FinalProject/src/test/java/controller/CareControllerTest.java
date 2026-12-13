
package controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import gui.CarePanel;
import patient.Patient;
import staff.Seniority;
import staff.StaffMember;
import structures.AppData;

class CareControllerTest {

    private AppData ad;
    private CarePanel panel;
    private CareController controller;
    private Patient patient;
    private StaffMember nurse;

    @BeforeEach
    void setUp() {
        ad = new AppData();

        patient = new Patient(
                "P001", "John", "Smith", 35,
                "Broken arm", 3, "Waiting", "ER01", 10, "INS001"
        );

        ad.registry.addPatient(patient);

        nurse = new StaffMember(
                "S001", "Test Nurse", Seniority.NURSE
        );

        ad.roster.addStaff(nurse);

        // Create the panel without creating a JFrame
        panel = new CarePanel();

        // No MainWindow is needed for these tests
        controller = new CareController(null, panel, ad);
    }

    @Test
    void assignStaffThroughGUI() {

        panel.getPatientIDBox().setText("P001");
        panel.getPatientSelectButton().doClick();

        panel.getSeniorityBox().setSelectedItem(Seniority.NURSE);
        panel.getAssignStaffButton().doClick();

        assertEquals("S001", patient.getAssignedStaffID());
        assertEquals(1, nurse.getCaseLoad());

        assertEquals(
                "Assigned Staff: Test Nurse",
                panel.getAssignedStaffLabel().getText()
        );
    }

    @Test
    void selectPatientThroughGUI() {

        panel.getPatientIDBox().setText("P001");
        panel.getPatientSelectButton().doClick();

        assertEquals(
                "Name: John Smith",
                panel.getPatientNameLabel().getText()
        );

        assertEquals(
                "Stage: Waiting",
                panel.getPatientStageLabel().getText()
        );
    }

    @Test
    void assignStaffWithRequiredSeniority() {

        StaffMember resident = new StaffMember(
                "S002", "Test Resident", Seniority.RESIDENT
        );

        ad.roster.addStaff(resident);

        panel.getPatientIDBox().setText("P001");
        panel.getPatientSelectButton().doClick();

        panel.getSeniorityBox().setSelectedItem(Seniority.RESIDENT);
        panel.getAssignStaffButton().doClick();

        assertEquals("S002", patient.getAssignedStaffID());
        assertEquals(0, nurse.getCaseLoad());
        assertEquals(1, resident.getCaseLoad());
    }

    @Test
void assignStaffChoosesLeastLoaded() {

    StaffMember secondNurse = new StaffMember(
            "S002", "Second Nurse", Seniority.NURSE
    );

    ad.roster.addStaff(secondNurse);

    // Give S001 a higher workload before assigning the patient.
    ad.roster.assignTreatment(
            "P999",
            "Existing assignment",
            "2026-12-13 10:00",
            Seniority.NURSE
    );

    panel.getPatientIDBox().setText("P001");
    panel.getPatientSelectButton().doClick();

    panel.getSeniorityBox().setSelectedItem(Seniority.NURSE);
    panel.getAssignStaffButton().doClick();

    // S002 should be selected because S001 already has a higher workload.
    assertEquals("S002", patient.getAssignedStaffID());

    assertEquals(1, nurse.getCaseLoad());
    assertEquals(1, secondNurse.getCaseLoad());
}


    @Test
    void undoAssignmentThroughGUI() {

        panel.getPatientIDBox().setText("P001");
        panel.getPatientSelectButton().doClick();

        panel.getSeniorityBox().setSelectedItem(Seniority.NURSE);
        panel.getAssignStaffButton().doClick();

        assertEquals("S001", patient.getAssignedStaffID());
        assertEquals(1, nurse.getCaseLoad());

        panel.getUndoAssignmentButton().doClick();

        assertNull(patient.getAssignedStaffID());
        assertEquals(0, nurse.getCaseLoad());

        assertEquals(
                "Assigned Staff: No staff assigned",
                panel.getAssignedStaffLabel().getText()
        );
    }

    @Test
    void addTreatmentThroughGUI() {

        panel.getPatientIDBox().setText("P001");
        panel.getPatientSelectButton().doClick();

        panel.getTreatmentBox().setText("Arm X-ray");
        panel.getPerformedByBox().setText("S001");

        panel.getAddTreatmentButton().doClick();

        assertTrue(
                panel.getHistoryArea().getText().contains("Arm X-ray")
        );
    }

    @Test
    void displayAssignedStaffWhenSelectingPatient() {

        patient.setAssignedStaffID("S001");

        panel.getPatientIDBox().setText("P001");
        panel.getPatientSelectButton().doClick();

        assertEquals(
                "Assigned Staff: Test Nurse",
                panel.getAssignedStaffLabel().getText()
        );
    }

    @Test
    void undoOnlyRemovesMostRecentPatientAssignment() {

        Patient secondPatient = new Patient(
                "P002", "Jane", "Doe", 28,
                "Headache", 2, "Waiting", "ER02", 11, "INS002"
        );

        ad.registry.addPatient(secondPatient);

        panel.getPatientIDBox().setText("P001");
        panel.getPatientSelectButton().doClick();
        panel.getAssignStaffButton().doClick();

        panel.getPatientIDBox().setText("P002");
        panel.getPatientSelectButton().doClick();
        panel.getAssignStaffButton().doClick();

        assertEquals("S001", patient.getAssignedStaffID());
        assertEquals("S001", secondPatient.getAssignedStaffID());
        assertEquals(2, nurse.getCaseLoad());

        panel.getUndoAssignmentButton().doClick();

        assertEquals("S001", patient.getAssignedStaffID());
        assertNull(secondPatient.getAssignedStaffID());
        assertEquals(1, nurse.getCaseLoad());
    }

    @Test
    void assignStaffToDifferentPatients() {

        Patient secondPatient = new Patient(
                "P002", "Jane", "Doe", 28,
                "Headache", 2, "Waiting", "ER02", 11, "INS002"
        );

        ad.registry.addPatient(secondPatient);

        panel.getPatientIDBox().setText("P001");
        panel.getPatientSelectButton().doClick();
        panel.getAssignStaffButton().doClick();

        panel.getPatientIDBox().setText("P002");
        panel.getPatientSelectButton().doClick();
        panel.getAssignStaffButton().doClick();

        assertEquals("S001", patient.getAssignedStaffID());
        assertEquals("S001", secondPatient.getAssignedStaffID());

        assertEquals(2, nurse.getCaseLoad());
    }
}
