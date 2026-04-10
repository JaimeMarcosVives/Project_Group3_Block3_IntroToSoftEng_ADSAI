import java.util.*;

// Handles all console input from the user.
// OOP: Encapsulation — all Scanner logic is contained here, Main stays clean.
public class UserInputHandler {

    private Scanner scanner;

    // These are the markers the user can enter values for
    private static final String[] AVAILABLE_MARKERS = {
        "CXCL10", "Galectin-9", "IL-18", "CK", "CRP", "ASAT", "ALAT", "LD",
        "Natrium", "Calcium", "Magnesium", "Creatinine", "Albumine", "Ureum", "Fosfaat",
        "Hemoglobine", "Leukocyten", "Trombocyten", "Hematocriet"
    };

    public UserInputHandler() {
        this.scanner = new Scanner(System.in);
    }

    // Asks the user for their name and returns a Patient object
    public Patient askUserIdentity() {
        System.out.println("\n=== Welcome to the JDM Health Comparison Tool ===");
        System.out.print("Enter your name: ");
        String name = scanner.nextLine().trim();
        return new Patient("user-" + System.currentTimeMillis(), name);
    }

    // Shows the available markers and lets the user enter their values
    // Returns a map of markerName -> value
    public Map<String, Double> askUserValues() {
        Map<String, Double> values = new LinkedHashMap<>();

        System.out.println("\nAvailable markers:");
        for (int i = 0; i < AVAILABLE_MARKERS.length; i++) {
            System.out.printf("  %2d. %s%n", i + 1, AVAILABLE_MARKERS[i]);
        }

        System.out.println("\nEnter your lab result values.");
        System.out.println("Type the marker name and value (e.g: CRP 5.2).");
        System.out.println("Type 'done' when finished.\n");

        while (true) {
            System.out.print("> ");
            String line = scanner.nextLine().trim();

            if (line.equalsIgnoreCase("done")) break;
            if (line.isBlank()) continue;

            // Parse input: expect "MarkerName value"
            String[] parts = line.split("\\s+");
            if (parts.length != 2) {
                System.out.println("  Format: <MarkerName> <value>  (e.g: CRP 5.2)");
                continue;
            }

            String markerName = parts[0];
            double value;
            try {
                value = Double.parseDouble(parts[1]);
            } catch (NumberFormatException e) {
                System.out.println("  '" + parts[1] + "' is not a valid number. Try again.");
                continue;
            }

            // Check marker exists
            if (!isValidMarker(markerName)) {
                System.out.println("  Unknown marker '" + markerName + "'. Check the list above.");
                continue;
            }

            values.put(markerName, value);
            System.out.println("  ✓ " + markerName + " = " + value + " saved.");
        }

        return values;
    }

    // Validates that the entered marker name is in the known list (case-insensitive)
    private boolean isValidMarker(String name) {
        for (String marker : AVAILABLE_MARKERS)
            if (marker.equalsIgnoreCase(name)) return true;
        return false;
    }

    public void close() {
        scanner.close();
    }
}