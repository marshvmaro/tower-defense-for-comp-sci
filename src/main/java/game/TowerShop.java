package game;

import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

public class TowerShop {

    public HBox createShop(MyGame game, TowerRegistry registry) {

        HBox shop = new HBox(10);

        for (String towerId : registry.getTowers().keySet()) {

            ImageView icon = new ImageView(registry.getImage(towerId));

            icon.setFitWidth(30);
            icon.setFitHeight(30);
            icon.setPreserveRatio(true);

            Button button = new Button();
            button.setGraphic(icon);

            button.setOnAction(event -> {
                game.selectTower(towerId);
            });
            
            button.setStyle(
                "-fx-background-color: #344966;" +
                "-fx-background-radius: 15;" +
                "-fx-border-radius: 15;" +
                "-fx-border-color: #718096;" +
                "-fx-border-width: 2;" +
                "-fx-padding: 8;"
            );

            shop.getChildren().add(button);
        }

        return shop;
    }
}