package game;

import javafx.geometry.Point2D;


public class TowerShooter {

    private TowerRegistry registry;
    
    public final int ENEMY_HALF = 25;
    static double distanceY = 0;
    static double distanceX = 0;

    public static double distanceTo(Point2D enemyPoint, Point2D tower) {
        return tower.distance(enemyPoint);
    }
    public void shoot(Point2D enemyPoint, Point2D tower, String towerPicked, Enemy enemy) {
        registry = TowerLoader.load();
        if (distanceTo(enemyPoint, tower) <= registry.getTower(towerPicked).getRange()) {
            enemy.damage(registry.getTower(towerPicked).getDamage());
        }
    }
}
