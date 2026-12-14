package patient;

public class Patient extends Person implements Comparable<Patient> {
    private String patientID;
    private String chiefComplaint;
    private int triageLevel;
    private String currentStage;
    private String assignedRoom;
    private int arrivalHour;
    private String insuranceID;
    private String assignedStaffID;

    public Patient(String patientID, String firstName, String lastName, int age,
            String chiefComplaint, int triageLevel, String currentStage,
            String assignedRoom, int arrivalHour, String insuranceID) {
        super(firstName, lastName, age);
        this.patientID = patientID;
        this.chiefComplaint = chiefComplaint;
        this.triageLevel = triageLevel;
        this.currentStage = currentStage;
        this.assignedRoom = assignedRoom;
        this.arrivalHour = arrivalHour;
        this.insuranceID = insuranceID;
    }

    // Getters
    public String getPatientID() {
        return patientID;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public int getAge() {
        return age;
    }

    public String getChiefComplaint() {
        return chiefComplaint;
    }

    public int getTriageLevel() {
        return triageLevel;
    }

    public String getCurrentStage() {
        return currentStage;
    }

    public String getAssignedRoom() {
        return assignedRoom;
    }

    public int getArrivalHour() {
        return arrivalHour;
    }

    public String getInsuranceID() {
        return insuranceID;
    }

    public String getAssignedStaffID() {
        return assignedStaffID;
    }

    // Setters
    public void setPatientID(String patientID) {
        this.patientID = patientID;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setAge(int age) {
        if (age < 0 || age > 120)
            throw new IllegalArgumentException("Age is outside allowed range");
        this.age = age;
    }

    public void setChiefComplaint(String chiefComplaint) {
        this.chiefComplaint = chiefComplaint;
    }

    public void setTriageLevel(int triageLevel) {
        this.triageLevel = triageLevel;
    }

    public void setCurrentStage(String currentStage) {
        this.currentStage = currentStage;
    }

    public void setAssignedRoom(String assignedRoom) {
        this.assignedRoom = assignedRoom;
    }

    public void setArrivalHour(int arrivalHour) {
        this.arrivalHour = arrivalHour;
    }

    public void setInsuranceID(String insuranceID) {
        this.insuranceID = insuranceID;
    }

    public void setAssignedStaffID(String assignedStaffID) {
        this.assignedStaffID = assignedStaffID;
    }

    @Override
    public String toString() {
        return String.format(
                "%5s %14s %-20s %3d yrs    complaint %-30s level %-5d stage %-20s rm %-8s arrived hour %-8d insurance ID %-20s\n",
                patientID, firstName, lastName, age, chiefComplaint, triageLevel, currentStage, assignedRoom,
                arrivalHour, insuranceID);
    }

    // Implement Comparable so that Collections.sort can work for patientID
    @Override
    public int compareTo(Patient compare) {
        String pid2 = compare.getPatientID();
        return this.patientID.compareTo(pid2);
    }

    public int compareTo(String compare) {
        String pid2 = compare;
        return this.patientID.compareTo(pid2);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        Patient other = (Patient) obj;
        return patientID.equals(other.patientID) && firstName.equals(other.firstName)
                && lastName.equals(other.lastName);
    }
}