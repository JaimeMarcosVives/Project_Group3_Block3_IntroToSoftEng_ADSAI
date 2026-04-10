import java.sql.*;
import java.util.*;

// Loads all data from the SQLite database into in-memory collections.
// NOTE: The Patient table only has one row (Patient X) and its ID does NOT match
// the patientIDs stored in LabResults(EN). The real patients are the distinct
// patientIDs inside LabResults(EN), so we build Patient objects from there.
public class DataBaseLoader {

    private String dbPath;
    private Map<String, Patient>        patients;
    private Map<String, LabResultGroup> groups;
    private Map<String, LabResult>      labResults;
    private List<Measurement>           measurements;

    public DataBaseLoader(String dbPath) {
        this.dbPath       = dbPath;
        this.patients     = new LinkedHashMap<>();
        this.groups       = new LinkedHashMap<>();
        this.labResults   = new LinkedHashMap<>();
        this.measurements = new ArrayList<>();
    }

    public void load() {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath)) {
            loadGroups(conn);
            loadLabResults(conn);
            loadMeasurements(conn);
            buildPatientsFromLabResults();
        } catch (SQLException e) {
            System.err.println("Error loading database: " + e.getMessage());
        }
    }

    // Each distinct patientID in LabResults(EN) is a real patient.
    private void buildPatientsFromLabResults() {
        int count = 0;
        for (LabResult lr : labResults.values()) {
            String pid = lr.getPatientId();
            if (pid != null && !patients.containsKey(pid)) {
                patients.put(pid, new Patient(pid, "Patient-" + (++count)));
            }
        }
        System.out.println("Patients built:      " + patients.size());
    }

    private void loadGroups(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT Column1, Column2 FROM LabResultGroup")) {
            while (rs.next()) {
                String id = rs.getString(1), name = rs.getString(2);
                if (id == null || !id.contains("-")) continue;
                groups.put(id, new LabResultGroup(id, name));
            }
        }
        System.out.println("Groups loaded:       " + groups.size());
    }

    private void loadLabResults(Connection conn) throws SQLException {
        String sql = "SELECT Column1, Column2, Column3, Column4, Column5, Column6 FROM \"LabResults(EN)\"";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                String id = rs.getString(1);
                if (id == null || !id.contains("-")) continue;
                String groupID = rs.getString(2), patID = rs.getString(3);
                String name = rs.getString(4), unit = rs.getString(5), nameEN = rs.getString(6);
                labResults.put(id, new LabResult(id, groupID, patID, name, nameEN, unit));
            }
        }
        System.out.println("LabResults loaded:   " + labResults.size());
    }

    private void loadMeasurements(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT Column1, Column2, Column3, Column4 FROM Measurement")) {
            while (rs.next()) {
                String mID = rs.getString(1);
                if (mID == null || !mID.contains("-")) continue;
                String lrID = rs.getString(2), dt = rs.getString(3), val = rs.getString(4);
                measurements.add(new Measurement(mID, lrID, dt, val));
            }
        }
        System.out.println("Measurements loaded: " + measurements.size());
    }

    // --- Getters ---

    public Collection<Patient> getAllPatients()   { return patients.values(); }
    public Patient getPatientById(String id)      { return patients.get(id); }
    public LabResultGroup getGroupById(String id) { return groups.get(id); }
    public LabResult getLabResultById(String id)  { return labResults.get(id); }

    public List<LabResult> getLabResultsByPatient(String patientId) {
        List<LabResult> result = new ArrayList<>();
        for (LabResult lr : labResults.values())
            if (patientId.equals(lr.getPatientId())) result.add(lr);
        return result;
    }

    public List<Measurement> getMeasurementsByPatient(String patientId) {
        Set<String> lrIds = new HashSet<>();
        for (LabResult lr : labResults.values())
            if (patientId.equals(lr.getPatientId())) lrIds.add(lr.getLabResultId());
        List<Measurement> result = new ArrayList<>();
        for (Measurement m : measurements)
            if (lrIds.contains(m.getLabResultId())) result.add(m);
        return result;
    }

    // Returns ALL LabResults across all patients (used to search by marker name)
    public Collection<LabResult> getAllLabResults() {
        return labResults.values();
    }
}