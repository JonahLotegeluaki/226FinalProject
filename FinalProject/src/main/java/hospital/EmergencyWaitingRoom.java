package hospital;

import patient.Patient;
import structures.LinkedQueue;

public class EmergencyWaitingRoom {
    private LinkedQueue<Patient>[] levels;

    // Maximum capacity for each triage level
    private final int[] queueCapacity = { 3, 5, 10, 10 };

    @SuppressWarnings("unchecked")
    public EmergencyWaitingRoom() {
        levels = new LinkedQueue[4];
        for (int i = 0; i < levels.length; i++)
            levels[i] = new LinkedQueue<>();
    }

    // Add a patient to the FIFO lane matching their triage level.
    public boolean addPatient(Patient patient) {
        if (patient == null)
            return false;

        int level = patient.getTriageLevel();
        if (level < 1 || level > levels.length)
            return false;

        int index = level - 1;
        if (levels[index].size() >= queueCapacity[index])
            return false;

        levels[index].enqueue(patient);
        return true;
    }

    // Remove the next patient, prioritizing lower triage levels.
    public Patient nextPatient() {
        for (LinkedQueue<Patient> queue : levels) {
            Patient p = queue.dequeue();
            if (p != null)
                return p;
        }

        return null;
    }

    public boolean isEmpty() {
        for (LinkedQueue<Patient> queue : levels) {
            if (!queue.isEmpty())
                return false;
        }
        return true;
    }

    public int size() {
        int total = 0;
        for (LinkedQueue<Patient> queue : levels) {
            total += queue.size();
        }
        return total;
    }

    public Integer queueLevelSize(int level) {
        if (level < 1 || level > levels.length)
            return null;
        return levels[level - 1].size();
    }

    public void removeIfPresent(Patient p) {
        for (LinkedQueue<Patient> q : levels) {
            q.remove(p);
        }
    }
}
