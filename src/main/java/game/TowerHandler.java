package game;

import java.util.HashMap;

public class TowerHandler  {
    public static HashMap<Integer, Integer> towerPositions = new HashMap<>();
    public static void towerPlace(String tower, int mouseX, int mouseY){
        towerPositions.put(mouseX, mouseY);
    }
    public static void clearTowers(){
        towerPositions.clear();
    }
}
