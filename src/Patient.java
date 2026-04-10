
public class Patient {

   
    private String patientID;   
    private String name;       


    public Patient(String patientID, String name) {
        this.patientID = patientID;
        this.name      = name;
    }


    public String getPatientId() {
        return patientID;
    }

    public String getName() {
        return name;
    }

   
    @Override
    public String toString() {
        return "Patient{" +
               "patientID='" + patientID + "'" +
               ", name='"    + name      + "'" +
               "}";
    }
}
