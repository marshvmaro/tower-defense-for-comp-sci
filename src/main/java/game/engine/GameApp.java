package game.engine;

import java.util.function.Supplier;

import game.MyGame;
import static game.MyGame.mapPicked;
import game.TowerLoader;
import game.TowerRegistry;
import game.TowerShop;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

/**
 * The JavaFX window and the game loop (Stage, Scene, Canvas, AnimationTimer, key and mouse events -
 * everything from CS 3.2.1 and 3.2.2, packed up so you can focus on your game).
 *
 * Start a game from main() with:   GameApp.run(MyGame::new, args);
 *
 * Framework file - you don't need to change it.
 */
public class GameApp extends Application {

    private static Supplier<Game> gameMaker;

    Image archerImage = new Image(
        getClass().getResourceAsStream("/assets/towers/archer.png")
    );

    /** Opens the window and runs the game that the Supplier makes (for example MyGame::new). */
    public static void run(Supplier<Game> maker, String[] args) {
        gameMaker = maker;
        Application.launch(GameApp.class, args);
    }

    @Override
    public void start(Stage stage) {
        Game game = gameMaker.get();
        GameEngine engine = new GameEngine(game);
        Input input = engine.getInput();

        Canvas canvas = new Canvas(Game.WIDTH, Game.HEIGHT);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        TowerRegistry registry = TowerLoader.load();

        TowerShop towerShop = new TowerShop();
        HBox shop = towerShop.createShop((MyGame) game, registry);
        shop.setVisible(engine.getState() == GameState.PLAYING);

        Group root = new Group(canvas, shop);

        Scene scene = new Scene(root, Game.WIDTH, Game.HEIGHT);

        scene.setOnKeyPressed(e -> input.press(e.getCode()));
        scene.setOnKeyReleased(e -> input.release(e.getCode()));
        scene.setOnMouseMoved(e -> input.moveMouse(e.getX(), e.getY()));
        scene.setOnMouseDragged(e -> input.moveMouse(e.getX(), e.getY()));
        scene.setOnMousePressed(e -> input.pressMouse(e.getX(), e.getY()));
        scene.setOnMouseReleased(e -> input.releaseMouse(e.getX(), e.getY()));
        // If the window loses focus, let go of every key so nothing gets "stuck" down.
        stage.focusedProperty().addListener((obs, was, isFocused) -> {
            if (!isFocused) {
                input.releaseAll();
            }
        });

        stage.setTitle(game.getTitle());
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
        

        new AnimationTimer() {
            private long lastTime = 0;

            @Override
            public void handle(long now) {
                double seconds = lastTime == 0 ? 0 : (now - lastTime) / 1_000_000_000.0;
                lastTime = now;
                engine.tick(seconds);
                shop.setVisible(engine.getState() == GameState.PLAYING && mapPicked);
                engine.render(gc);
            }
        }.start();
    }
}
