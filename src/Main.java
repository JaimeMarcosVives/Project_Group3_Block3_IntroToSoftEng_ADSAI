import java.util.Map;

public class Main {

    private static final String DB_PATH = "DATABASE.db";

    public static void main(String[] args) {

        // 1. Load the database
        DataBaseLoader loader = new DataBaseLoader(DB_PATH);
        loader.load();

        // 2. Create comparison service
        ComparisonService service = new ComparisonService(loader);

        // 3. Ask the user for their data
        UserInputHandler inputHandler = new UserInputHandler();
        Patient userPatient = inputHandler.askUserIdentity();
        Map<String, Double> userValues = inputHandler.askUserValues();

        if (userValues.isEmpty()) {
            System.out.println("No values entered. Exiting.");
            inputHandler.close();
            return;
        }

        // 4. Compare each marker against the best recorded value in the DB
        service.printComparison(userPatient, userValues);

        inputHandler.close();
    }
}