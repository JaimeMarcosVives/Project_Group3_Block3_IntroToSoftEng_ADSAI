// Holds the result of comparing one measurement against its reference range
public class ComparisonResult {

    private Patient     patient;
    private LabResult   labResult;
    private Measurement measurement;
    private Status      status;
    private String      advice;

    public ComparisonResult(Patient patient, LabResult labResult,
                            Measurement measurement, Status status, String advice) {
        this.patient     = patient;
        this.labResult   = labResult;
        this.measurement = measurement;
        this.status      = status;
        this.advice      = advice;
    }

    public Patient     getPatient()     { return patient; }
    public LabResult   getLabResult()   { return labResult; }
    public Measurement getMeasurement() { return measurement; }
    public Status      getStatus()      { return status; }
    public String      getAdvice()      { return advice; }

    @Override
    public String toString() {
        return String.format("  %-15s = %6.2f %-8s -> %-7s | %s",
            labResult.getResultName(),
            measurement.getNumericValue(),
            labResult.getUnit() != null ? labResult.getUnit() : "",
            status,
            advice);
    }
}   