import java.util.*;

public class week1 {

    // username -> userId
    private HashMap<String, Integer> usernameMap = new HashMap<>();

    // username -> attempt count
    private HashMap<String, Integer> attemptFrequency = new HashMap<>();


    // Check username availability
    public boolean checkAvailability(String username) {

        attemptFrequency.put(username,
                attemptFrequency.getOrDefault(username, 0) + 1);

        return !usernameMap.containsKey(username);
    }


    // Register a new user
    public boolean registerUser(String username, int userId) {

        if (usernameMap.containsKey(username)) {
            return false;
        }

        usernameMap.put(username, userId);
        return true;
    }


    // Suggest alternative usernames
    public List<String> suggestAlternatives(String username) {

        List<String> suggestions = new ArrayList<>();

        for (int i = 1; i <= 5; i++) {
            String candidate = username + i;

            if (!usernameMap.containsKey(candidate)) {
                suggestions.add(candidate);
            }
        }

        if (username.contains("_")) {
            String candidate = username.replace("_", ".");
            if (!usernameMap.containsKey(candidate)) {
                suggestions.add(candidate);
            }
        }

        return suggestions;
    }


    // Get most attempted username
    public String getMostAttempted() {

        String mostUser = null;
        int maxAttempts = 0;

        for (Map.Entry<String, Integer> entry : attemptFrequency.entrySet()) {

            if (entry.getValue() > maxAttempts) {
                maxAttempts = entry.getValue();
                mostUser = entry.getKey();
            }
        }

        return mostUser + " (" + maxAttempts + " attempts)";
    }


    public static void main(String[] args) {

        week1 checker = new week1
                ();

        // Register existing users
        checker.registerUser("john_doe", 1);
        checker.registerUser("alice99", 2);

        // Check availability
        System.out.println("john_doe available: " + checker.checkAvailability("john_doe"));
        System.out.println("jane_smith available: " + checker.checkAvailability("jane_smith"));

        // Suggestions
        System.out.println("Suggestions for john_doe: " + checker.suggestAlternatives("john_doe"));

        // Most attempted username
        System.out.println("Most attempted username: " + checker.getMostAttempted());
    }
}