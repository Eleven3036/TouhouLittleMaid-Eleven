package net.neoforged.neoforge.common;

public final class ItemAbility {
    private final String name;

    private ItemAbility(String name) {
        this.name = name;
    }

    public static ItemAbility get(String name) {
        return new ItemAbility(name);
    }

    @Override
    public String toString() {
        return name;
    }
}
