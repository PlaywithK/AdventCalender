package pwk.adventcalender;

import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class ConfigManager {

    private static Map<String, Object> doors;

    public static void loadConfig() {
        try (InputStream in = ConfigManager.class.getClassLoader().getResourceAsStream("adventcalender.yml")) {
            if (in == null) {
                throw new RuntimeException("Config-Ressource 'adventcalender.yml' nicht gefunden in resources!");
            }

            Yaml yaml = new Yaml();
            doors = yaml.load(in);

            if (doors == null) {
                doors = Collections.emptyMap();
            }

            System.out.println("[ConfigManager] Config geladen: " + doors.size() + " Türchen gefunden.");
        } catch (Exception e) {
            e.printStackTrace();
            doors = Collections.emptyMap();
        }
    }

    public static List<String> getItemsForDoor(int doorNumber) {
        if (doors == null) return null;
        String key = "door" + doorNumber;
        if (!doors.containsKey(key)) return null;

        Object doorData = doors.get(key);
        if (!(doorData instanceof Map<?, ?> map)) return null;

        Object items = map.get("items");
        if (!(items instanceof List<?> list)) return null;

        return (List<String>) list;
    }
}
