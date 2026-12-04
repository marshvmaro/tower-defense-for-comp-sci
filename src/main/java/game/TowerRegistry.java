package game;

import java.util.HashMap;
import java.util.Map;

import javafx.scene.image.Image;

public class TowerRegistry {
    private Map<String, TowerData> towers;

    private Map<String, Image> images = new HashMap<>();

    public Map<String, TowerData> getTowers() {
        return towers;
    }

    public Image getImage(String towerId) {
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

        Image image = new Image(
            getClass().getResourceAsStream(path)
        );

        images.put(towerId, image);

        return image;
    }
}