package de.niclasl.teamwar.server.classes;

import java.util.List;

public enum PlayerClass {
    MINER(20, 1.0, 0.0, List.of(ClassUpgrade.SPEED, ClassUpgrade.HEARTS)),
    TANK(40, 1.2, 0.2, List.of(ClassUpgrade.HEARTS, ClassUpgrade.DAMAGE, ClassUpgrade.DEFENSE)),
    HEALER(20, 0.8, 0.1, List.of(ClassUpgrade.HEALING, ClassUpgrade.DEFENSE)),
    ARCHER(20, 1.5, 0.0, List.of(ClassUpgrade.DAMAGE, ClassUpgrade.HEARTS, ClassUpgrade.DEFENSE)),
    BUILDER(24, 1.0, 0.1, List.of(ClassUpgrade.HEARTS, ClassUpgrade.DEFENSE));

    private final float baseHealth;
    private final double baseDamageMultiplier;
    private final double baseDefense;
    private final List<ClassUpgrade> availableUpgrades;

    PlayerClass(float baseHealth, double baseDamageMultiplier, double baseDefense, List<ClassUpgrade> availableUpgrades) {
        this.baseHealth = baseHealth;
        this.baseDamageMultiplier = baseDamageMultiplier;
        this.baseDefense = baseDefense;
        this.availableUpgrades = List.copyOf(availableUpgrades);
    }

    public float getBaseHealth() {
        return baseHealth;
    }

    public double getBaseDamageMultiplier() {
        return baseDamageMultiplier;
    }

    public double getBaseDefense() {
        return baseDefense;
    }

    public List<ClassUpgrade> getAvailableUpgrades() {
        return availableUpgrades;
    }

    public boolean hasUpgrade(ClassUpgrade upgrade) {
        return availableUpgrades.contains(upgrade);
    }

    public float getMaxHealth(PlayerUpgrades playerUpgrades) {
        int level = playerUpgrades.getLevel(ClassUpgrade.HEARTS);
        return baseHealth + (float) ClassUpgrade.HEARTS.getBonus(level);
    }

    public double getDamageMultiplier(PlayerUpgrades playerUpgrades) {
        int level = playerUpgrades.getLevel(ClassUpgrade.DAMAGE);
        return baseDamageMultiplier + ClassUpgrade.DAMAGE.getBonus(level) / 100.0;
    }

    public double getDefense(PlayerUpgrades playerUpgrades) {
        int level = playerUpgrades.getLevel(ClassUpgrade.DEFENSE);
        return baseDefense + ClassUpgrade.DEFENSE.getBonus(level) / 100.0;
    }

    public double getSpeedBonus(PlayerUpgrades playerUpgrades) {
        int level = playerUpgrades.getLevel(ClassUpgrade.SPEED);
        return ClassUpgrade.SPEED.getBonus(level);
    }

    public double getHealingBonus(PlayerUpgrades playerUpgrades) {
        int level = playerUpgrades.getLevel(ClassUpgrade.HEALING);
        return ClassUpgrade.HEALING.getBonus(level);
    }
}