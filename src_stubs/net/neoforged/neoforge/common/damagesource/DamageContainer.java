package net.neoforged.neoforge.common.damagesource;

public class DamageContainer {
    private final float originalDamage;
    private float newDamage;

    public DamageContainer(float damage) {
        this.originalDamage = damage;
        this.newDamage = damage;
    }

    public float getOriginalDamage() {
        return originalDamage;
    }

    public float getNewDamage() {
        return newDamage;
    }

    public void setNewDamage(float newDamage) {
        this.newDamage = newDamage;
    }

    public void setReduction(Reduction reduction, float amount) {
    }

    public float getReduction(Reduction reduction) {
        return 0;
    }

    public enum Reduction {
        ARMOR,
        ARMOR_TOUGHNESS,
        RESISTANCE,
        ABSORPTION,
        ENCHANTMENT,
        MOB_EFFECT,
        INVULNERABILITY,
        BLOCKING,
        OTHER
    }
}
