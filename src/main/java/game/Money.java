package game;

public class Money {
    private TowerRegistry registry;
    public int doMoneyThings(String pickedTower, int money){
        registry = TowerLoader.load();
        money = money - registry.getTower(pickedTower).getCost();
        return money;
    }
    public int gainMoney(int money){
        registry = TowerLoader.load();
        money = money + 1;
        return money;
    }
}
