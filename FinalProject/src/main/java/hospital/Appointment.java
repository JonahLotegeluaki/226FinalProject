
package hospital;

public class Appointment {

    private String patientID;
    private String doctorID;
    private String dateTime;
    private boolean confirmed;

    public Appointment(String patientID, String doctorID,
                       String dateTime, boolean confirmed) {
        this.patientID = patientID;
        this.doctorID = doctorID;
        this.dateTime = dateTime;
        this.confirmed = confirmed;
    }

    public String getPatientID() {
        return patientID;
    }

    public String getDoctorID() {
        return doctorID;
    }

    public String getDateTime() {
        return dateTime;
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public void setConfirmed(boolean confirmed) {
        this.confirmed = confirmed;
    }
}
