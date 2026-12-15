package game;

import java.util.List;

import javafx.geometry.Point2D;

public class DistanceCalc {

    public Enemy distanceCalc(int range, Point2D towerPoint, List<Enemy> pickedEnemies, double[][] PATH) {
        Enemy furthestEnemy = null;
        double highestProgress = -1;

        for (Enemy enemy : pickedEnemies){
            if (!enemy.isAlive()) {
                continue;
            }
            Point2D enemyPoint = new Point2D(enemy.getX(), enemy.getY());
            Point2D pathPoint = new Point2D(PATH[enemy.getPathPointNumber()][0], PATH[enemy.getPathPointNumber()][1]);
            double progress = 0;
            int pathNumber = enemy.getPathPointNumber();

            for (int i = 0; i <= pathNumber; i++) {
                Point2D start = new Point2D(PATH[i][0], PATH[i][1]);
                Point2D end = new Point2D(PATH[i + 1][0], PATH[i + 1][1]);
                progress += start.distance(end);
            }
            Point2D previousPoint = new Point2D(PATH[pathNumber - 1][0], PATH[pathNumber - 1][1]);

            progress += previousPoint.distance(enemyPoint);


            if (progress > highestProgress) {
                highestProgress = progress;
                furthestEnemy = enemy;
            }
        }
        
        return furthestEnemy;
    }
}
