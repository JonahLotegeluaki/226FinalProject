package hospital;

import structures.LinkedStack;

import java.util.ArrayList;
import java.util.List;

public class TreatmentHistory {
    private transient LinkedStack<TreatmentRecord> allRecords;
    private List<TreatmentRecord> savedRecords = new ArrayList<>();

    public TreatmentHistory() {
        allRecords = new LinkedStack<>();
    }

    public void addTreatment(String patientID, String treatment, String timestamp) {
        // This is a small worked example: create the record, then push it on the stack.
        TreatmentRecord record = new TreatmentRecord(patientID, treatment, timestamp);
        allRecords.push(record);
    }

    public void addTreatment(String patientID, String treatment, String timestamp, String performedBy) {
        TreatmentRecord record = new TreatmentRecord(patientID, treatment, timestamp, performedBy);
        allRecords.push(record);
    }

    /**
     * Remove and return the newest record in the hospital-wide log.
     *
     * @return the newest record, or null when the log is empty
     */
    public TreatmentRecord undoLastAction() {
        return allRecords.pop();
    }

    /**
     * Return the complete log newest-first without changing the stack.
     */
    public String displayHistory() {
        return allRecords.toString();
    }

    public String displayHistoryForPatient(String patientID) {
        StringBuilder result = new StringBuilder();

        for (TreatmentRecord record : allRecords.toList()) {
            if (patientID.equals(record.getPatientID())) {
                result.append(record.toString()).append("\n");
            }
        }

        return result.length() == 0
                ? "No treatment history for this patient."
                : result.toString();
    }

    public void addStaffAssignment(String patientID, String treatment,
            String timestamp, String performedBy) {
        TreatmentRecord record = new TreatmentRecord(
                patientID, treatment, timestamp, performedBy, true);

        allRecords.push(record);
    }

    public TreatmentRecord undoLastStaffAssignment() {
        java.util.List<TreatmentRecord> records = allRecords.toList();

        TreatmentRecord assignmentToRemove = null;

        for (TreatmentRecord record : records) {
            if (record.isStaffAssignment()) {
                assignmentToRemove = record;
                break;
            }
        }

        if (assignmentToRemove == null)
            return null;

        allRecords = new LinkedStack<>();

        for (int i = records.size() - 1; i >= 0; i--) {
            TreatmentRecord record = records.get(i);

            if (record != assignmentToRemove)
                allRecords.push(record);
        }

        return assignmentToRemove;
    }


    public void prepareForSave() {
    savedRecords = allRecords.toList();
    }

    public void restoreAfterLoad() {
        allRecords = new LinkedStack<>();

        if (savedRecords == null)
            return;

        for (int i = savedRecords.size() - 1; i >= 0; i--) {
            allRecords.push(savedRecords.get(i));
        }
    }
}
