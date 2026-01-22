package at.aau.serg.exercises.gamelogic.gameboard;

public class Enemy {

    private double health;
    private EnemyType type;
    private double speedMult;
    private int speed;
    private double damageMult;
    private double damage;
    private Position pos;

    public enum EnemyType{
        NORMAL,
        BOSS
    }

    public double getHealth() { return health; }
    public void setHealth(double health) { this.health = health; }

    public EnemyType getType() { return type; }
    public void setType(EnemyType type) { this.type = type; }

    public Position getPos() { return pos; }
    public void setPos(Position pos) { this.pos = pos; }

    public double getSpeedMult() { return speedMult; }
    public double getDamageMult() { return damageMult; }

    public boolean isAlive() {
        return health > 0;
    }

    public void applyFieldMultipliers(double baseDamageMult, double baseSpeedMult) {
        if (type == EnemyType.BOSS) {
            this.damageMult = baseDamageMult * 1.5;
            this.speedMult = baseSpeedMult * 1.5;
        } else {
            this.damageMult = baseDamageMult;
            this.speedMult = baseSpeedMult;
        }
    }
}

