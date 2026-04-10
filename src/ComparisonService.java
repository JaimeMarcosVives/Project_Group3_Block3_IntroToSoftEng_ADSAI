import java.util.*;

// Handles all comparison logic.
// For each marker the user enters, we find the best NORMAL value in the DB
// and compare against it. A 5% tolerance is applied: if the user's value
// falls just outside the range but within 5% of the range width, it counts as NORMAL.
public class ComparisonService {

    private DataBaseLoader loader;
    private AdviceEngine   adviceEngine;

    // 5% tolerance: if the user's value is within 5% of the range width
    // outside the limits, it still counts as NORMAL
    private static final double TOLERANCE_PERCENT = 0.05;

    public ComparisonService(DataBaseLoader loader) {
        this.loader      = loader;
        this.adviceEngine = new AdviceEngine();
    }

    // -------------------------------------------------------------------
    // Evaluates the user's value with a 5% tolerance buffer.
    //
    // Example: range [0 - 10], tolerance = 5% of (10-0) = 0.5
    //   effective range becomes [-0.5 - 10.5]
    //   so a value of 10.3 → NORMAL instead of HIGH
    //   and a value of -0.3 → NORMAL instead of LOW
    // -------------------------------------------------------------------
    private Status evaluateWithTolerance(LabResult lr, double value) {
        if (!lr.hasReferenceRange()) return Status.UNKNOWN;

        double min    = lr.getNormalMin();
        double max    = lr.getNormalMax();
        double buffer = (max - min) * TOLERANCE_PERCENT;

        if (value > max + buffer) return Status.HIGH;
        if (value < min - buffer) return Status.LOW;
        return Status.NORMAL;
    }

    // -------------------------------------------------------------------
    // Finds the best reference value for a marker:
    // the DB measurement closest to the center of the normal range.
    // -------------------------------------------------------------------
    public Double findBestReferenceValue(String markerName) {
        LabResult lr = findLabResultByName(markerName);
        if (lr == null || !lr.hasReferenceRange()) return null;

        double center       = (lr.getNormalMin() + lr.getNormalMax()) / 2.0;
        Double bestValue    = null;
        double bestDistance = Double.MAX_VALUE;

        for (LabResult labRes : loader.getAllLabResults()) {
            if (!markerName.equalsIgnoreCase(labRes.getResultName())) continue;

            for (Measurement m : loader.getMeasurementsByPatient(labRes.getPatientId())) {
                if (!m.getLabResultId().equals(labRes.getLabResultId())) continue;
                if (!m.isNumeric()) continue;

                double val = m.getNumericValue();
                if (labRes.evaluateValue(val) != Status.NORMAL) continue;

                double distance = Math.abs(val - center);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    bestValue    = val;
                }
            }
        }

        return bestValue;
    }

    // -------------------------------------------------------------------
    // Compares the user's values using the tolerance-aware evaluation
    // -------------------------------------------------------------------
    public List<ComparisonResult> compareUserValues(Patient userPatient,
                                                    Map<String, Double> userValues) {
        List<ComparisonResult> results = new ArrayList<>();

        for (Map.Entry<String, Double> entry : userValues.entrySet()) {
            String markerName = entry.getKey();
            double userValue  = entry.getValue();

            LabResult lr = findLabResultByName(markerName);
            if (lr == null) {
                System.out.println("  [!] Marker '" + markerName + "' not found in database - skipping.");
                continue;
            }

            // Use tolerance-aware evaluation instead of lr.evaluateValue() directly
            Status status = evaluateWithTolerance(lr, userValue);
            Double bestDB = findBestReferenceValue(markerName);
            String advice = buildAdvice(markerName, status, lr, userValue, bestDB);

            Measurement userMeasurement = new Measurement(
                "user-input", lr.getLabResultId(), "now", String.valueOf(userValue));

            results.add(new ComparisonResult(userPatient, lr, userMeasurement, status, advice));
        }

        return results;
    }

    // -------------------------------------------------------------------
    // Prints the full comparison report to console
    // -------------------------------------------------------------------
    public void printComparison(Patient userPatient, Map<String, Double> userValues) {

        System.out.println("\n" + "=".repeat(70));
        System.out.println("LAB RESULTS REPORT FOR: " + userPatient.getName());
        System.out.println("(5% tolerance applied to range limits)");
        System.out.println("=".repeat(70));

        List<ComparisonResult> userResults = compareUserValues(userPatient, userValues);

        List<ComparisonResult> good    = new ArrayList<>();
        List<ComparisonResult> improve = new ArrayList<>();

        for (ComparisonResult cr : userResults) {
            if (cr.getStatus() == Status.NORMAL) good.add(cr);
            else                                  improve.add(cr);
        }

        System.out.println("\n  VALUES IN NORMAL RANGE (" + good.size() + "):");
        if (good.isEmpty()) {
            System.out.println("  None of your values are in the normal range.");
        } else {
            for (ComparisonResult cr : good) System.out.println(cr);
        }

        System.out.println("\n  VALUES TO IMPROVE (" + improve.size() + "):");
        if (improve.isEmpty()) {
            System.out.println("  All your values are in the normal range. Great job!");
        } else {
            for (ComparisonResult cr : improve) System.out.println(cr);
        }

        int total = userResults.size();
        System.out.println("\n--- Summary ---");
        System.out.printf("  Normal:   %d / %d  (%.0f%%)%n",
            good.size(), total, total > 0 ? (good.size() * 100.0 / total) : 0);
        System.out.printf("  Abnormal: %d / %d%n", improve.size(), total);
        System.out.println("=".repeat(70));
    }

    // -------------------------------------------------------------------
    // Builds advice string — shows range and best DB value for context
    // -------------------------------------------------------------------
    private String buildAdvice(String markerName, Status status, LabResult lr,
                                double userValue, Double bestDB) {
        double min    = lr.getNormalMin();
        double max    = lr.getNormalMax();
        double buffer = (max - min) * TOLERANCE_PERCENT;
        String range  = "[" + min + " - " + max + "] (±" + String.format("%.2f", buffer) + " tolerance)";
        String dbRef  = bestDB != null ? " Best value in DB: " + bestDB + "." : "";

        switch (status) {
            case HIGH:
                return markerName + " is ABOVE the normal range " + range + "." + dbRef + " Try to lower it.";
            case LOW:
                return markerName + " is BELOW the normal range " + range + "." + dbRef + " Try to raise it.";
            case NORMAL:
                return markerName + " is within the normal range " + range + ". Keep it up!" + dbRef;
            default:
                return "No reference range available for " + markerName + ".";
        }
    }

    // -------------------------------------------------------------------
    // Finds a LabResult by Dutch name across ALL lab results
    // -------------------------------------------------------------------
    private LabResult findLabResultByName(String name) {
        for (LabResult lr : loader.getAllLabResults())
            if (name.equalsIgnoreCase(lr.getResultName())) return lr;
        return null;
    }
}