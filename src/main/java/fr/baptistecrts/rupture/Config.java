package fr.baptistecrts.rupture;

import net.minecraftforge.common.ForgeConfigSpec;

public final class Config {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue RUPTURE_ENABLED;
    public static final ForgeConfigSpec.IntValue CYCLE_TICKS;
    public static final ForgeConfigSpec.IntValue FIRST_WAVE_TICK;
    public static final ForgeConfigSpec.IntValue WARNING_TICKS;
    public static final ForgeConfigSpec.IntValue WAVE_TICKS;
    public static final ForgeConfigSpec.DoubleValue WAVE_DAMAGE;
    public static final ForgeConfigSpec.BooleanValue SCORCH_GROUND;
    public static final ForgeConfigSpec.BooleanValue METEORS;
    public static final ForgeConfigSpec.BooleanValue ASSAULTS;
    public static final ForgeConfigSpec.IntValue ASSAULT_BASE_SIZE;
    public static final ForgeConfigSpec.DoubleValue NIGHT_ASSAULT_CHANCE;
    public static final ForgeConfigSpec.IntValue CORE_BASE_RADIUS;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.comment("Rupture stellaire").push("rupture");
        RUPTURE_ENABLED = b.comment("Active la Rupture stellaire").define("enabled", true);
        CYCLE_TICKS = b.comment("Durée d'un cycle complet en ticks (24000 = 1 jour)").defineInRange("cycleTicks", 36000, 6000, 240000);
        FIRST_WAVE_TICK = b.comment("Heure (en ticks depuis la création du monde) de la première vague. Doit être inférieure à cycleTicks").defineInRange("firstWaveTick", 30000, 1200, 240000);
        WARNING_TICKS = b.comment("Durée de l'alerte avant la vague").defineInRange("warningTicks", 1200, 200, 6000);
        WAVE_TICKS = b.comment("Durée de la vague de feu").defineInRange("waveTicks", 1600, 200, 6000);
        WAVE_DAMAGE = b.comment("Dégâts par seconde pour un joueur exposé").defineInRange("waveDamage", 2.0, 0.0, 40.0);
        SCORCH_GROUND = b.comment("La vague brûle l'herbe et les plantes hors des bases").define("scorchGround", true);
        METEORS = b.comment("Des fragments ardents tombent après chaque vague").define("meteors", true);
        b.pop();
        b.comment("Vermines").push("vermines");
        ASSAULTS = b.comment("Les vermines attaquent les noyaux de base").define("assaults", true);
        ASSAULT_BASE_SIZE = b.comment("Nombre de vermines de base par assaut").defineInRange("assaultBaseSize", 4, 0, 40);
        NIGHT_ASSAULT_CHANCE = b.comment("Chance d'un assaut au début de chaque nuit").defineInRange("nightAssaultChance", 0.35, 0.0, 1.0);
        b.pop();
        b.comment("Base").push("base");
        CORE_BASE_RADIUS = b.comment("Rayon de protection du noyau niveau 1").defineInRange("coreBaseRadius", 20, 8, 64);
        b.pop();
        SPEC = b.build();
    }

    private Config() {}
}
