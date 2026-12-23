package me.jessyan.autosize;

import me.jessyan.autosize.unit.UnitsManager;

/** Compile-time stub; the real class comes from the supplied iFlytek APK. */
public final class AutoSizeConfig {
    private static final AutoSizeConfig INSTANCE = new AutoSizeConfig();
    private final UnitsManager units = new UnitsManager();

    public static AutoSizeConfig getInstance() {
        return INSTANCE;
    }

    public UnitsManager getUnitsManager() {
        return units;
    }
}
