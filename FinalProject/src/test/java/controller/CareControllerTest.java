
package controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import gui.CarePanel;
import gui.MainWindow;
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
    private MainWindow window;

    @BeforeEach
    void setUp() {
        ad = new AppData();

        patient = new Patient(
            "P001",
            "John",
            "Smith",
            35,
            "Broken arm",
            3,
            "Waiting",
            "ER01",
            10,
            "INS001"
        );

        ad.registry.addPatient(patient);

        nurse = new StaffMember(
            "S001",
            "Test Nurse",
            Seniority.NURSE
        );

        ad.roster.addStaff(nurse);

        // Open the application window
        window = new MainWindow(() -> {}, false);

        // Get the CarePanel from the application
        panel = (CarePanel) window.getPanel(2);

        // Connect the controller to the GUI
        controller = new CareController(window, panel, ad);
    }

    @Test
void assignStaffThroughGUI() {

    // Enter patient ID
    panel.getPatientIDBox().setText("P001");

    // Click Select
    panel.getPatientSelectButton().doClick();

    // Select required seniority
    panel.getSeniorityBox().setSelectedItem(Seniority.NURSE);

    // Click Assign Staff
    panel.getAssignStaffButton().doClick();

    // Verify patient was assigned to the nurse
    assertEquals("S001", patient.getAssignedStaffID());

    // Verify nurse workload increased
    assertEquals(1, nurse.getCaseLoad());

    // Verify GUI displays the nurse's name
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
        "S002",
        "Test Resident",
        Seniority.RESIDENT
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
        "S002",
        "Second Nurse",
        Seniority.NURSE
    );

    ad.roster.addStaff(secondNurse);

    panel.getPatientIDBox().setText("P001");
    panel.getPatientSelectButton().doClick();

    panel.getSeniorityBox().setSelectedItem(Seniority.NURSE);

    // First assignment goes to the first nurse
    panel.getAssignStaffButton().doClick();

    assertEquals("S001", patient.getAssignedStaffID());

    // Second assignment goes to the nurse with the lower workload
    panel.getAssignStaffButton().doClick();

    assertEquals("S002", patient.getAssignedStaffID());

    assertEquals(1, nurse.getCaseLoad());
    assertEquals(1, secondNurse.getCaseLoad());
}

@Test
void undoAssignmentThroughGUI() {

    panel.getPatientIDBox().setText("P001");
    panel.getPatientSelectButton().doClick();

    panel.getSeniorityBox().setSelectedItem(Seniority.NURSE);

    // Assign staff
    panel.getAssignStaffButton().doClick();

    assertEquals("S001", patient.getAssignedStaffID());
    assertEquals(1, nurse.getCaseLoad());

    // Undo the assignment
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

    panel.getPatientIDBox(); // Patient is selected

    // Enter treatment information
    panel.getTreatmentBox().setText("Arm X-ray");
    panel.getPerformedByBox().setText("S001");

    // Click Add Treatment
    panel.getAddTreatmentButton().doClick();

    // Verify treatment appears in history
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
        "P002",
        "Jane",
        "Doe",
        28,
        "Headache",
        2,
        "Waiting",
        "ER02",
        11,
        "INS002"
    );

    ad.registry.addPatient(secondPatient);

    // Assign nurse to first patient
    panel.getPatientIDBox().setText("P001");
    panel.getPatientSelectButton().doClick();
    panel.getAssignStaffButton().doClick();

    // Assign nurse to second patient
    panel.getPatientIDBox().setText("P002");
    panel.getPatientSelectButton().doClick();
    panel.getAssignStaffButton().doClick();

    assertEquals("S001", patient.getAssignedStaffID());
    assertEquals("S001", secondPatient.getAssignedStaffID());
    assertEquals(2, nurse.getCaseLoad());

    // Undo the most recent assignment
    panel.getUndoAssignmentButton().doClick();

    assertEquals("S001", patient.getAssignedStaffID());
    assertNull(secondPatient.getAssignedStaffID());
    assertEquals(1, nurse.getCaseLoad());
}


@Test
void assignStaffToDifferentPatients() {

    Patient secondPatient = new Patient(
        "P002",
        "Jane",
        "Doe",
        28,
        "Headache",
        2,
        "Waiting",
        "ER02",
        11,
        "INS002"
    );

    ad.registry.addPatient(secondPatient);

    // Assign staff to first patient
    panel.getPatientIDBox().setText("P001");
    panel.getPatientSelectButton().doClick();
    panel.getAssignStaffButton().doClick();

    // Select second patient and assign staff
    panel.getPatientIDBox().setText("P002");
    panel.getPatientSelectButton().doClick();
    panel.getAssignStaffButton().doClick();

    assertEquals("S001", patient.getAssignedStaffID());
    assertEquals("S001", secondPatient.getAssignedStaffID());

    assertEquals(2, nurse.getCaseLoad());
}


}
