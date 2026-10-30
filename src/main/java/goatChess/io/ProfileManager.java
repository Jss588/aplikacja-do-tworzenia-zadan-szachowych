package goatChess.io;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class ProfileManager {
    private static final File FILE = new File("profiles.txt");

    public static Map<String, Integer> loadProfiles() {
        Map<String, Integer> profiles = new HashMap<>();

        if (!FILE.exists()) {
            profiles.put("Gracz", 1000);
            saveProfiles(profiles);
            return profiles;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(" - ");
                if (parts.length == 2) {
                    try {
                        String name = parts[0].trim();
                        int points = Integer.parseInt(parts[1].trim());
                        profiles.put(name, points);
                    } catch (NumberFormatException ignored) {}
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        if (profiles.isEmpty()) {
            profiles.put("Gracz", 1000);
        }
        return profiles;
    }

    public static void saveProfiles(Map<String, Integer> profiles) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE))) {
            for (Map.Entry<String, Integer> entry : profiles.entrySet()) {
                writer.println(entry.getKey() + " - " + entry.getValue());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void updateProfile(String name, int points) {
        Map<String, Integer> profiles = loadProfiles();
        profiles.put(name, points);
        saveProfiles(profiles);
    }
}