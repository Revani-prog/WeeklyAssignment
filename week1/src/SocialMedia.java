import java.util.*;
public class SocialMedia {
    HashMap<String, Integer> users = new HashMap<>();

    HashMap<String, Integer> attempts = new HashMap<>();

    int userIdCounter = 1;

    public void register(String username) {
        if (!users.containsKey(username)) {
            users.put(username, userIdCounter++);
            System.out.println(username + " registered successfully.");
        } else {
            System.out.println(username + " already exists.");
        }
    }

    public boolean checkAvailability(String username) {

        attempts.put(username, attempts.getOrDefault(username, 0) + 1);

        if (users.containsKey(username)) {
            return false;
        }
        return true;
    }

    public List<String> suggestAlternatives(String username) {

        List<String> suggestions = new ArrayList<>();

        for (int i = 1; i <= 5; i++) {
            String suggestion = username + i;

            if (!users.containsKey(suggestion)) {
                suggestions.add(suggestion);
            }
        }

        suggestions.add(username.replace("_", "."));

        return suggestions;
    }


    public String getMostAttempted() {

        String maxUser = "";
        int max = 0;

        for (String key : attempts.keySet()) {

            if (attempts.get(key) > max) {
                max = attempts.get(key);
                maxUser = key;
            }
        }

        return maxUser + " (" + max + " attempts)";
    }


    public static void main(String[] args) {

        SocialMedia sm = new SocialMedia();

        sm.register("john_doe");
        sm.register("admin");

        System.out.println("john_doe availability: " + sm.checkAvailability("john_doe"));
        System.out.println("jane_smith availability: " + sm.checkAvailability("jane_smith"));

        System.out.println("Suggestions for john_doe: " + sm.suggestAlternatives("john_doe"));

        // simulate multiple attempts
        sm.checkAvailability("admin");
        sm.checkAvailability("admin");
        sm.checkAvailability("admin");

        System.out.println("Most attempted username: " + sm.getMostAttempted());
    }
}

