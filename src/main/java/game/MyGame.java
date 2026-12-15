package game;

import java.util.ArrayList;
import java.util.List;

import game.engine.Game;
import game.engine.Input;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;


public class MyGame extends Game {

    // ----- Constants -----
    private static final Color BACKGROUND = Color.web("#1b263b");
    private static final Color TEXT = Color.WHITE;

    private static final double[][] PATH = {
        {600, 500}, {600, 300}, {200, 300}, {200, -50}
    };

    private static final int VELOCITY = 100;
    public static final double SPAWN_SECONDS = 1;
    public static final double PROJECTILE_SECONDS = .5;

    // ----- Game state -----
    int lives;
    int money;
    int enemySpeed;
    int round;

    double timer;
    double mouseX;
    double mouseY;
    double spawnTimer;
    double lastFire;
    double projectileTimer;

    boolean shot = false;

    public String towerPicked;

    public boolean mapPicked = false;

    private TowerShooter shooter = new TowerShooter();
    private Money moneyClass = new Money();
    private DistanceCalc distance = new DistanceCalc();

    private List<Tower> placedTowers = new ArrayList<>();
    private List<Enemy> pickedEnemies = new ArrayList<>();
    private final List<Enemy> enemies = new ArrayList<>();

    private TowerRegistry registry;

    // ----- Tower selection -----
    public void selectTower(String tower) {
        towerPicked = tower;
    }

    // ----- Game information -----
    @Override
    public String getTitle() {
        return "Tower Defense";
    }

    @Override
    public String[] getInstructions() {
        return new String[] {
            "Click to place towers",
            "Select a tower to place it",
            "P to pause"
        };
    }

    // ----- Reset -----
    @Override
    public void reset() {
        lives = 100;
        money = 500;
        enemySpeed = 1;
        round = 0;

        spawnTimer = 0;

        towerPicked = "";

        TowerHandler.towerPositions.clear();

        placedTowers.clear();
        enemies.clear();

        registry = TowerLoader.load();

        System.out.println("Registry loaded!");
        System.out.println("JSON loaded");

        registry.getImage("archer");
        registry.getImage("cannon");

        System.out.println("Images loaded");
    }

    // ----- Update -----
    @Override
    public void update(double seconds, Input input) {
        timer+=seconds;

        // Enemy spawning
        spawnTimer += seconds;
        projectileTimer+=seconds;

        if (spawnTimer >= SPAWN_SECONDS) {
            spawnTimer -= SPAWN_SECONDS;
            addEnemy(new Enemy(PATH, -VELOCITY));
        }

        // Enemy movement
        for (Enemy enemy : enemies) {

            Point2D enemyPoint = new Point2D(enemy.getX(), enemy.getY());

            if (enemy.getPathPointNumber() == 1) {
                enemy.setVelocity(0, -VELOCITY);
                enemy.update(seconds);

            } else if (enemy.getPathPointNumber() == 2) {
                enemy.setVelocity(-VELOCITY, 0);
                enemy.update(seconds);

            } else if (enemy.getPathPointNumber() == 3) {
                enemy.setVelocity(0, -VELOCITY);
                enemy.update(seconds);
            }

            if (enemy.getX() <= PATH[enemy.getPathPointNumber()][0]
                    && enemy.getY() <= PATH[enemy.getPathPointNumber()][1]) {

                enemy.setPosition(
                    PATH[enemy.getPathPointNumber()][0],
                    PATH[enemy.getPathPointNumber()][1]
                );

                if (enemy.getPathPointNumber() >= 3) {
                    enemy.destroy();
                    lives--;
                } else {
                    enemy.addPathPointNumber();
                }

            }
        }

        // Remove destroyed enemies
        enemies.removeIf(e -> !e.isAlive());
        // Tower placement
        if (towerPicked != null && !towerPicked.isEmpty()) {

        if (money >= registry.getTower(towerPicked).getCost()){

            mouseX = input.getMouseX();
            mouseY = input.getMouseY();
            if (input.wasClicked()) {
                placedTowers.add(
                    new Tower(towerPicked, mouseX, mouseY, lastFire)
                );
                money = moneyClass.doMoneyThings(towerPicked, money);
                Point2D tower = new Point2D(mouseX, mouseY);
                towerPicked = "";
            }
        }
    }
        // for (Tower towerObject : placedTowers) {
            

        //     Point2D towerPoint = new Point2D(towerObject.getX(), towerObject.getY());

        //     for (Enemy enemy : enemies) {

        //         Point2D enemyPoint = new Point2D(
        //             enemy.getX(),
        //             enemy.getY()
        //         );
        //         if (timer - towerObject.getLastFire() >= registry.getTower(towerObject.getType()).getCooldown()) {
        //             shooter.multiShoot(enemyPoint, towerPoint, towerObject.getType(), enemy);
        //             lastFire = towerObject.setLastFire(timer);
        //         }
        //         if (enemy.getHealth() <= 0){
        //             enemy.destroy();
        //             money = moneyClass.gainMoney(money);
        //         }
        //     }
        // }
        for (Tower towerObject : placedTowers) {

            pickedEnemies.clear();

            Point2D towerPoint = new Point2D(towerObject.getX(), towerObject.getY());

            for (Enemy enemy : enemies) {

                Point2D enemyPoint = new Point2D(
                    enemy.getX(),
                    enemy.getY()
                );
                // if (timer - towerObject.getLastFire() >= registry.getTower(towerObject.getType()).getCooldown() && TowerShooter.distanceTo(enemyPoint, towerPoint) <= registry.getTower(towerObject.getType()).getRange()) {
                //     shooter.singleShoot(enemyPoint, towerPoint, towerObject.getType(), enemy);
                //     towerObject.setLastFire(timer);
                // }
                if (enemy.getHealth() <= 0 && enemy.getMoneyAwarded() == false){
                    enemy.destroy();
                    money = moneyClass.gainMoney(money);
                    enemy.setMoneyAwarded();
                }
                if (enemy.isAlive()) {
                    if ((TowerShooter.distanceTo(enemyPoint, towerPoint)) > registry.getTower(towerObject.getType()).getRange()) {
                        continue;
                    }
                    if ((TowerShooter.distanceTo(enemyPoint, towerPoint)) <= registry.getTower(towerObject.getType()).getRange()) {
                        pickedEnemies.add(enemy);
                        enemy = distance.distanceCalc(registry.getTower(towerObject.getType()).getRange(), towerPoint, pickedEnemies, PATH);
                        enemyPoint = new Point2D(enemy.getX(), enemy.getY());
                        if (timer - towerObject.getLastFire() >= registry.getTower(towerObject.getType()).getCooldown()){
                            shooter.singleShoot(enemyPoint, towerPoint, towerObject.getType(), enemy);
                            towerObject.setLastFire(timer);
                            break;
                        }
                    }
                }
            }
        }



    
        // Game over
        if (lives <= 0) {
            gameOver();
        }
        System.out.println(money);
    }

    // ----- Render -----
    @Override
    public void render(GraphicsContext gc) {

        gc.setFill(BACKGROUND);
        gc.fillRect(0, 0, WIDTH, HEIGHT);

        // Draw enemies
        for (Enemy enemy : enemies) {
            enemy.render(gc);
        }

        // Draw placed towers
        for (Tower tower : placedTowers) {
            gc.drawImage(
                registry.getImage(tower.getType()),
                tower.getX() - 24,
                tower.getY() - 24,
                48,
                48
            );
        }

        // Draw tower preview
        if (towerPicked != null && !towerPicked.isEmpty()) {
            if (money >= registry.getTower(towerPicked).getCost()){
            gc.drawImage(
                registry.getImage(towerPicked),
                mouseX - 24,
                mouseY - 24,
                48,
                48
            );
        }
        }

        // Draw UI
        drawText(
            gc,
            "Lives: " + lives,
            0,
            500,
            32,
            TEXT
        );

        drawCenteredText(
            gc,
            "Money: " + money,
            400,
            32,
            TEXT
        );

        drawCenteredText(
            gc,
            "Tower Defense Game",
            450,
            32,
            TEXT
        );
    }

    // ----- Enemy management -----
    public void addEnemy(Enemy enemy) {
        enemies.add(enemy);
    }
}
