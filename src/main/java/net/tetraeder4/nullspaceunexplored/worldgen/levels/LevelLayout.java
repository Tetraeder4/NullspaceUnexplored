package net.tetraeder4.nullspaceunexplored.worldgen.levels;

import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.tetraeder4.nullspaceunexplored.worldgen.FloorPlan;

/** Stable names for dimension JSON. The list order or center Y can change independently. */
public enum LevelLayout implements StringRepresentable {
    PURPLE("purple", PurpleLevel::generate),
    BLUE("blue", BlueLevel::generate),
    BACKROOMS("backrooms", BackroomsLevel::generate),
    ORANGE("orange", OrangeLevel::generate),
    RED("red", RedLevel::generate);

    @FunctionalInterface
    private interface Generator {
        void generate(FloorPlan plan, RandomSource random, double openness);
    }

    private final String name;
    private final Generator generator;

    LevelLayout(String name, Generator generator) {
        this.name = name;
        this.generator = generator;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public void generate(FloorPlan plan, RandomSource random, double openness) {
        generator.generate(plan, random, openness);
    }
}
