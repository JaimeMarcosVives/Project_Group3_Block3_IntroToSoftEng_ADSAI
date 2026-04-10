import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

// OOP: Encapsulation — el valor raw es private; los métodos isNumeric() y getNumericValue()
// esconden la lógica de parsing para que nadie tenga que hacerlo fuera de esta clase.
public class Measurement {

    private String measurementID;
    private String labResultID;
    private String measurDateTime;
    private String measurValue;

    public Measurement(String measurementID, String labResultID,
                       String measurDateTime, String measurValue) {
        this.measurementID  = measurementID;
        this.labResultID    = labResultID;
        this.measurDateTime = measurDateTime;
        this.measurValue    = measurValue;
    }

    public String getMeasurementId() { return measurementID; }
    public String getLabResultId()   { return labResultID; }
    public String getRawValue()      { return measurValue; }

    public LocalDateTime getDateTime() {
        if (measurDateTime == null || measurDateTime.isBlank()) return null;
        try {
            return LocalDateTime.parse(measurDateTime.trim(),
                   DateTimeFormatter.ofPattern("dd-MM-yyyyHH:mm"));
        } catch (DateTimeParseException e1) {
            try {
                return java.time.LocalDate.parse(measurDateTime.trim(),
                       DateTimeFormatter.ofPattern("yyyy-MM-dd")).atStartOfDay();
            } catch (DateTimeParseException e2) {
                return null;
            }
        }
    }

    public boolean isNumeric() {
        if (measurValue == null || measurValue.isBlank()) return false;
        try {
            Double.parseDouble(measurValue.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public double getNumericValue() {
        return isNumeric() ? Double.parseDouble(measurValue.trim()) : -1.0;
    }

    @Override
    public String toString() {
        return "Measurement{ id='" + measurementID + "', value='" + measurValue + "' }";
    }
}