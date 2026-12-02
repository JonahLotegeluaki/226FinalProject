package hospital;

import structures.LinkedStack;

public class TreatmentHistory {
    private LinkedStack<TreatmentRecord> allRecords;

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

    // Returns the treatment history for a specific patient
    public String displayHistory(String patientID) {
        StringBuilder sb = new StringBuilder();

        for (TreatmentRecord record : allRecords.toList()) {
            if (record.getPatientID().equals(patientID)) {
                sb.append(record.getTimestamp());
                sb.append(" | ");
                sb.append(record.getTreatmentName());
                sb.append(" | Performed by: ");
                sb.append(record.getPerformedBy());
                sb.append("\n");
            }
        }

        if (sb.length() == 0)
            return "No treatments recorded.";

        return sb.toString();
    }



    /**
     * Return the complete log newest-first without changing the stack.
     */
    public String displayHistory() {
        return allRecords.toString();
    }
}
