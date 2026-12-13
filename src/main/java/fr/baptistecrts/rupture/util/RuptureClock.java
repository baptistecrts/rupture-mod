package fr.baptistecrts.rupture.util;

import fr.baptistecrts.rupture.Config;

/** Calcule la phase de la Rupture à partir de l'heure du monde (identique côté client et serveur). */
public final class RuptureClock {
    public enum Phase { CALM, WARNING, WAVE }

    private RuptureClock() {}

    public static long cycle() { return Config.CYCLE_TICKS.get(); }
    public static long first() { return Math.min(Config.FIRST_WAVE_TICK.get(), cycle() - 1); }
    public static long warning() { return Config.WARNING_TICKS.get(); }
    public static long wave() { return Config.WAVE_TICKS.get(); }

    /** Position dans le cycle : 0 = début de la vague. */
    public static long pos(long dayTime) {
        return Math.floorMod(dayTime - first(), cycle());
    }

    public static Phase phase(long dayTime) {
        if (!Config.RUPTURE_ENABLED.get()) return Phase.CALM;
        long p = pos(dayTime);
        if (dayTime >= first() && p < wave()) return Phase.WAVE;
        if (cycle() - p <= warning()) return Phase.WARNING;
        return Phase.CALM;
    }

    /** Ticks avant le début de la prochaine vague (0 pendant une vague). */
    public static long ticksUntilWave(long dayTime) {
        if (dayTime < first()) return first() - dayTime;
        long p = pos(dayTime);
        if (p < wave()) return 0;
        return cycle() - p;
    }

    /** Ticks restants avant la fin de la vague en cours. */
    public static long ticksLeftInWave(long dayTime) {
        return Math.max(0, wave() - pos(dayTime));
    }

    /** Progression 0..1 vers la prochaine vague (pour la jauge). */
    public static float progress(long dayTime) {
        long until = ticksUntilWave(dayTime);
        long span = dayTime < first() ? first() : cycle() - wave();
        if (span <= 0) return 1f;
        return 1f - Math.min(1f, (float) until / (float) span);
    }

    public static String format(long ticks) {
        long s = ticks / 20;
        return String.format("%d:%02d", s / 60, s % 60);
    }
}
