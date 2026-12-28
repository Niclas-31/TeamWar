package de.niclasl.teamwar.server.classes;

public enum ClassUpgrade {
    HEARTS("§cHearts", 2, 50),
    DEFENSE("§aDefense", 5, 25),
    DAMAGE("§4Damage", 10, 75),
    SPEED("§bSpeed", 10, 40),
    HEALING("§dHealing", 10, 50);

    private static final int MAX_LEVEL = 50;

    private final String displayName;
    private final int valuePerLevel;
    private final int baseCost;

    ClassUpgrade(String displayName, int valuePerLevel, int baseCost) {
        this.displayName = displayName;
        this.valuePerLevel = valuePerLevel;
        this.baseCost = baseCost;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getValuePerLevel() {
        return valuePerLevel;
    }

    public int getMaxLevel() {
        return MAX_LEVEL;
    }

    public int getBaseCost() {
        return baseCost;
    }

    public int getBonus(int level) {
        return valuePerLevel * Math.clamp(level, 0, MAX_LEVEL);
    }

    public int getCost(int level) {
        if (level < 0 || level >= MAX_LEVEL) {
            throw new IllegalArgumentException("Invalid upgrade level: " + level);
        }

        return baseCost * (level + 1);
    }

    public boolean isMaxLevel(int level) {
        return level >= MAX_LEVEL;
    }

    public boolean canUpgrade(int level) {
        return level >= 0 && level < MAX_LEVEL;
    }
}