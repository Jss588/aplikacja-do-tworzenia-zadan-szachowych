package goatChess.io;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Zarządza profilami graczy przechowywanymi w pliku tekstowym.
 *
 * <p>Każdy profil jest zapisany w osobnym wierszu w postaci
 * {@code nazwa - liczba punktów}. Jeżeli plik nie istnieje lub nie zawiera
 * poprawnych danych, używany jest domyślny profil „Gracz” z wynikiem 1000.</p>
 */
public class ProfileManager {
    /** Plik przechowujący profile graczy. */
    private static final File FILE = new File("profiles.txt");

    /**
     * Wczytuje wszystkie poprawnie zapisane profile graczy.
     *
     * @return mapa, w której kluczem jest nazwa gracza, a wartością jego
     *         liczba punktów; w razie braku poprawnych danych mapa zawiera
     *         domyślny profil „Gracz” z wynikiem 1000
     */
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

    /**
     * Zapisuje profile graczy do pliku, po jednym profilu w każdym wierszu.
     *
     * @param profiles mapa profili, gdzie kluczem jest nazwa gracza,
     *                 a wartością liczba przypisanych mu punktów
     */
    public static void saveProfiles(Map<String, Integer> profiles) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE))) {
            for (Map.Entry<String, Integer> entry : profiles.entrySet()) {
                writer.println(entry.getKey() + " - " + entry.getValue());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Ustawia wynik gracza i zapisuje zaktualizowaną mapę profili.
     *
     * @param name nazwa gracza, którego wynik ma zostać zmieniony
     * @param points nowa liczba punktów przypisana wskazanemu graczowi
     */
    public static void updateProfile(String name, int points) {
        Map<String, Integer> profiles = loadProfiles();
        profiles.put(name, points);
        saveProfiles(profiles);
    }
}