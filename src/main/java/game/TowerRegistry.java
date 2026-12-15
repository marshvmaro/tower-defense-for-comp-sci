package game;

import java.util.HashMap;
import java.util.Map;

import javafx.scene.image.Image;

public class TowerRegistry {
    private Map<String, TowerData> towers;
    
    private transient Map<String, Image> images = new HashMap<>();

    public Map<String, TowerData> getTowers() {
        return towers;
    }
    public TowerData getTower(String towerId) {
        return towers.get(towerId);
    }

    public Image getImage(String towerId) {

    // System.out.println("getImage called: " + towerId);
        if (images.containsKey(towerId)) {
            return images.get(towerId);
        }

        TowerData data = towers.get(towerId);

        if (data == null) {
            throw new IllegalArgumentException(
                "Unknown tower: " + towerId
            );
        }

        String path = "/assets/towers/" + data.getImage();
        System.out.println("Image path: " + path);
        System.out.println("Resource: " + getClass().getResource(path));

        var stream = getClass().getResourceAsStream(path);

        System.out.println("Path: " + path);
        System.out.println("Stream: " + stream);

        Image image = new Image(stream);

        images.put(towerId, image);
        

        return image;
    }
}