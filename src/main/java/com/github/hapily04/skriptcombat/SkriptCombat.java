package com.github.hapily04.skriptcombat;

import io.github.togar2.pvp.MinestomPvP;
import org.skriptlang.skript.util.ClassLoader;

public final class SkriptCombat {
    private SkriptCombat() {}

    public static void register() {
        MinestomPvP.init(false);
        ClassLoader.builder().deep(true).initialize(true)
                .basePackage("com.github.hapily04.skriptcombat")
                .addSubPackages("elements")
                .build().loadClasses(SkriptCombat.class);
    }
}
