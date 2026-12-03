package hospital;

public class TreatmentRecord {
    private String patientID;
    private String treatmentName;
    private String timestamp;
    private String performedBy;
    private boolean staffAssignment;

    // Regular treatment without a staff member recorded
    public TreatmentRecord(String patientID, String treatmentName, String timestamp) {
        this.patientID = patientID;
        this.treatmentName = treatmentName;
        this.timestamp = timestamp;
        this.performedBy = null;
        this.staffAssignment = false;
    }

    // Regular treatment with a staff member recorded
    public TreatmentRecord(String patientID, String treatmentName,
                           String timestamp, String performedBy) {
        this.patientID = patientID;
        this.treatmentName = treatmentName;
        this.timestamp = timestamp;
        this.performedBy = performedBy;
        this.staffAssignment = false;
    }

    // Constructor that lets us identify staff assignments
    public TreatmentRecord(String patientID, String treatmentName,
                           String timestamp, String performedBy,
                           boolean staffAssignment) {
        this.patientID = patientID;
        this.treatmentName = treatmentName;
        this.timestamp = timestamp;
        this.performedBy = performedBy;
        this.staffAssignment = staffAssignment;
    }

    public String getPatientID() {
        return patientID;
    }

    public String getTreatmentName() {
        return treatmentName;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getPerformedBy() {
        return performedBy;
    }

    public boolean isStaffAssignment() {
        return staffAssignment;
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %s", timestamp, patientID, treatmentName);
    }
}