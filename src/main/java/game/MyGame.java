
package game;

import java.util.ArrayList;
import java.util.List;

import game.engine.Game;
import game.engine.Input;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;


public class MyGame extends Game {

    // ----- Constants: name your numbers (UPPER_SNAKE_CASE, static final) -----
    private static final Color BACKGROUND = Color.web("#406a37");
    private static final Color PATHCOLOR = Color.web("#2a4324");
    private static final Color TEXT = Color.WHITE;
    private static final double[][] PATH = {
        {600, 600}, {600, 275}, {200, 275}, {200, -50}
    };
    private static final int PATH_THICKNESS = 20;
    private static final int PATH_OFFSET = PATH_THICKNESS / 2;
    private static final int VELOCITY = 100;
    public static final double SPAWN_SECONDS = 5;

    // ----- Game state: your objects, lists, timers, lives ... -----

    Enemy enemy = new Enemy(PATH, VELOCITY);
    private double spawnTimer;
    private final List<Enemy> toRemove = new ArrayList<>();

    // ----- Game state -----
    int lives;
    int money;
    int enemySpeed;
    int round;

    double timer;
    double mouseX;
    double mouseY;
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
            "Defend your Castle from the Void.",
            "Place down Towers to kill the Void before they reach your Castle.",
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
        enemies.clear();
        toRemove.clear();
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
        timer++;

        // Enemy spawning
        spawnTimer += seconds;

        if (spawnTimer >= SPAWN_SECONDS) {
            spawnTimer -= SPAWN_SECONDS;
            addEnemy(new Enemy(PATH, -VELOCITY));
        }
        enemies.removeIf(e -> !e.isAlive());
        for (Enemy enemy : enemies) {
            checkEnemyHealth(enemy);
                if (enemy.getPathPointNumber() == 1) {
                enemy.setVelocity(0, -VELOCITY);
            } else if (enemy.getPathPointNumber() == 2) {
                enemy.setVelocity(-VELOCITY, 0);

        // Enemy movement
        for (Enemy targetenemy : enemies) {

            Point2D enemyPoint = new Point2D(enemy.getX(), enemy.getY());

            if (targetenemy.getPathPointNumber() == 1) {
                targetenemy.setVelocity(0, -VELOCITY);
                checkEnemyHealth(targetenemy);
                targetenemy.update(seconds);

            } else if (targetenemy.getPathPointNumber() == 2) {
                targetenemy.setVelocity(-VELOCITY, 0);
                checkEnemyHealth(targetenemy);
                targetenemy.update(seconds);

            } else if (targetenemy.getPathPointNumber() == 3) {
                targetenemy.setVelocity(0, -VELOCITY);
                checkEnemyHealth(targetenemy);
                targetenemy.update(seconds);

            }
            targetenemy.update(seconds);
         if (targetenemy.getX() <= PATH[targetenemy.getPathPointNumber()][0] && targetenemy.getY() <= PATH[targetenemy.getPathPointNumber()][1]) {
            targetenemy.setPosition(PATH[targetenemy.getPathPointNumber()][0], PATH[targetenemy.getPathPointNumber()][1]);
            if (targetenemy.getPathPointNumber() >= 3) {
                targetenemy.destroy();
                lives--;
            } else {
                targetenemy.addPathPointNumber();
            }
            }
        }

        enemies.removeIf(e -> !e.isAlive());


        if (lives == 0) {
            gameOver();
        }
    }
    /** Draws everything, back to front. */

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
                    new Tower(towerPicked, mouseX, mouseY)
                );
                money = moneyClass.doMoneyThings(towerPicked, money);
                Point2D tower = new Point2D(mouseX, mouseY);
                towerPicked = "";
            }
        }
    }
        for (Tower towerObject : placedTowers) {

            Point2D towerPoint = new Point2D(
                towerObject.getX(),
                towerObject.getY()
            );
            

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
    }

    // ----- Render -----
    @Override
    public void render(GraphicsContext gc) {

        gc.setFill(BACKGROUND);
        gc.fillRect(0, 0, WIDTH, HEIGHT);
        gc.setFill(PATHCOLOR);
        for (int i = PATH.length - 1; i > 0; i--) {
            gc.fillRect(PATH[i][0] - PATH_OFFSET, PATH[i][1] - PATH_OFFSET, Math.max(PATH[i - 1][0] - PATH[i][0], 50) + PATH_THICKNESS, Math.max(PATH[i - 1][1] - PATH[i][1], 50) + PATH_THICKNESS);
        }

        // TODO: draw your objects, then the score on top.
        drawText(gc, "Lives = " + lives, WIDTH - 160, 0, 32, Color.WHITE);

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

    public void checkEnemyHealth(Enemy enemy) {
        if (enemy.getHealth() <= 0) { 
        enemy.destroy();
        money = moneyClass.gainMoney(money);
        }
    }
}
