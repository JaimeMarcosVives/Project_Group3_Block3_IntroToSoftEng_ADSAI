// Generates human-readable advice based on a marker name and its Status
public class AdviceEngine {

    public String generateAdvice(String markerName, Status status, String displayName) {
        switch (status) {
            case HIGH:   return generateHighAdvice(markerName, displayName);
            case LOW:    return generateLowAdvice(markerName, displayName);
            case NORMAL: return displayName + " is within the normal range. Keep it up!";
            default:     return "No reference range available for " + displayName + ".";
        }
    }

    private String generateHighAdvice(String key, String displayName) {
        return displayName + " is ABOVE the normal range. Consider consulting your physician about elevated " + key + ".";
    }

    private String generateLowAdvice(String key, String displayName) {
        return displayName + " is BELOW the normal range. Consider consulting your physician about low " + key + ".";
    }
}