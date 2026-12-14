package hospital;

import org.junit.jupiter.api.Test;
import patient.Patient;
import static org.junit.jupiter.api.Assertions.*;

class EmergencyWaitingRoomTest {
    @Test
    void servesHighestUrgencyLaneFirstAndPreservesFifoWithinLane() {
        EmergencyWaitingRoom waitingRoom = new EmergencyWaitingRoom();
        Patient levelThree = patient("P003", 3);
        Patient firstLevelOne = patient("P001", 1);
        Patient secondLevelOne = patient("P002", 1);

        assertTrue(waitingRoom.addPatient(levelThree));
        assertTrue(waitingRoom.addPatient(firstLevelOne));
        assertTrue(waitingRoom.addPatient(secondLevelOne));

        assertSame(firstLevelOne, waitingRoom.nextPatient());
        assertSame(secondLevelOne, waitingRoom.nextPatient());
        assertSame(levelThree, waitingRoom.nextPatient());
        assertNull(waitingRoom.nextPatient());
        assertTrue(waitingRoom.isEmpty());
    }

    @Test
    void reportsCombinedSizeAcrossLanes() {
        EmergencyWaitingRoom waitingRoom = new EmergencyWaitingRoom();
        waitingRoom.addPatient(patient("P001", 1));
        waitingRoom.addPatient(patient("P002", 4));

        assertEquals(2, waitingRoom.size());
        assertFalse(waitingRoom.isEmpty());
        waitingRoom.nextPatient();
        assertEquals(1, waitingRoom.size());
    }

    @Test
    void rejectsNullPatientAndInvalidTriageLevel() {
        EmergencyWaitingRoom waitingRoom = new EmergencyWaitingRoom();

        assertFalse(waitingRoom.addPatient(null));
        assertFalse(waitingRoom.addPatient(patient("P999", 5)));
        assertEquals(0, waitingRoom.size());
        assertTrue(waitingRoom.isEmpty());
    }

    private Patient patient(String patientID, int triageLevel) {
        return new Patient(patientID, "Test", "Patient", 30, "Checkup", triageLevel,
                "Waiting", "ER-001", 9, "INS-001");
    }

    @Test
    public void testRemovePatientFromQueue() {
        EmergencyWaitingRoom room = new EmergencyWaitingRoom();

        Patient p1 = patient("P01", 2);
        Patient p2 = patient("P02", 2);
        Patient p3 = patient("P03", 2);

        room.addPatient(p1);
        room.addPatient(p2);
        room.addPatient(p3);
        room.removeIfPresent(p2);

        assertEquals(2, room.size());
        assertEquals(2, room.queueLevelSize(2));

        assertSame(p1, room.nextPatient());
        assertSame(p3, room.nextPatient());
        assertTrue(room.isEmpty());
    }

    @Test
    public void testRemovePatientFromDifferentLevels() {
        EmergencyWaitingRoom room = new EmergencyWaitingRoom();

        Patient p1 = patient("P01", 1);
        Patient p2 = patient("P02", 2);
        Patient p3 = patient("P03", 3);

        room.addPatient(p1);
        room.addPatient(p2);
        room.addPatient(p3);

        room.removeIfPresent(p2);

        assertEquals(2, room.size());
        assertEquals(1, room.queueLevelSize(1));
        assertEquals(0, room.queueLevelSize(2));
        assertEquals(1, room.queueLevelSize(3));

        assertSame(p1, room.nextPatient());
        assertSame(p3, room.nextPatient());
        assertTrue(room.isEmpty());
    }

    @Test
    public void testRemoveNonexistentPatient() {
        EmergencyWaitingRoom room = new EmergencyWaitingRoom();

        Patient p1 = patient("P01", 2);
        Patient p2 = patient("P02", 2);

        room.addPatient(p1);
        room.removeIfPresent(p2);

        assertEquals(1, room.size());
        assertEquals(1, room.queueLevelSize(2));
        assertSame(p1, room.nextPatient());
        assertTrue(room.isEmpty());
    }
}