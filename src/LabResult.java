import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class LabResult {

    private static final Map<String, double[]> REFERENCE_RANGES;

    static {
        Map<String, double[]> map = new HashMap<>();
        map.put("CXCL10",      new double[]{0,    250});
        map.put("Galectin-9",  new double[]{0,    200});
        map.put("IL-18",       new double[]{0,    500});
        map.put("CK",          new double[]{30,   200});
        map.put("CRP",         new double[]{0,    10});
        map.put("ASAT",        new double[]{0,    40});
        map.put("ALAT",        new double[]{0,    40});
        map.put("LD",          new double[]{120,  240});
        map.put("Natrium",     new double[]{136,  145});
        map.put("Calcium",     new double[]{2.1,  2.6});
        map.put("Magnesium",   new double[]{0.7,  1.0});
        map.put("Creatinine",  new double[]{20,   80});
        map.put("Albumine",    new double[]{35,   50});
        map.put("Ureum",       new double[]{2.5,  7.5});
        map.put("Fosfaat",     new double[]{1.0,  1.8});
        map.put("Hemoglobine", new double[]{7.0,  9.5});
        map.put("Leukocyten",  new double[]{4.5,  13.5});
        map.put("Trombocyten", new double[]{150,  400});
        map.put("Hematocriet", new double[]{0.35, 0.45});
        REFERENCE_RANGES = Collections.unmodifiableMap(map);
    }

    private String labResultID;
    private String groupID;
    private String patientID;
    private String resultName;
    private String resultNameEnglish;
    private String resultUnit;

    public LabResult(String labResultID, String groupID, String patientID,
                     String resultName, String resultNameEnglish, String resultUnit) {
        this.labResultID       = labResultID;
        this.groupID           = groupID;
        this.patientID         = patientID;
        this.resultName        = resultName;
        this.resultNameEnglish = resultNameEnglish;
        this.resultUnit        = resultUnit;
    }

    public String getLabResultId()       { return labResultID; }
    public String getGroupId()           { return groupID; }
    public String getPatientId()         { return patientID; }
    public String getResultName()        { return resultName; }
    public String getResultNameEnglish() { return resultNameEnglish; }
    public String getUnit()              { return resultUnit; }

    public boolean hasReferenceRange() {
        return REFERENCE_RANGES.containsKey(resultName);
    }

    public double getNormalMin() {
        double[] range = REFERENCE_RANGES.get(resultName);
        return range != null ? range[0] : -1.0;
    }

    public double getNormalMax() {
        double[] range = REFERENCE_RANGES.get(resultName);
        return range != null ? range[1] : -1.0;
    }

    public Status evaluateValue(double value) {
        if (!hasReferenceRange()) return Status.UNKNOWN;
        if (value > getNormalMax()) return Status.HIGH;
        if (value < getNormalMin()) return Status.LOW;
        return Status.NORMAL;
    }

    @Override
    public String toString() {
        return "LabResult{ id='" + labResultID + "', name='" + resultName + "' }";
    }
}