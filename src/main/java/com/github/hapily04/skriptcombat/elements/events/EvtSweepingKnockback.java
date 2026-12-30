package com.github.hapily04.skriptcombat.elements.events;

import ch.njol.skript.Skript;
import ch.njol.skript.lang.Literal;
import ch.njol.skript.lang.SkriptEvent;
import ch.njol.skript.lang.SkriptParser;
import com.github.hapily04.skriptcombat.elements.events.wrapper.EntityKnockbackWrapper;
import io.github.togar2.pvp.events.EntityKnockbackEvent;
import org.bukkit.event.Event;

public final class EvtSweepingKnockback extends SkriptEvent {
    static {
        Skript.registerEvent("Sweeping Knockback", EvtSweepingKnockback.class, EntityKnockbackWrapper.class, "sweeping knockback");
    }

    @Override
    public boolean init(Literal<?>[] args, int pattern, SkriptParser.ParseResult result) { return true; }

    @Override
    public boolean check(Event event) {
        var nativeEvent = ((EntityKnockbackWrapper) event).getEvent();
        return nativeEvent.getKnockbackType() == EntityKnockbackEvent.KnockbackType.SWEEPING;
    }

    @Override public String toString(Event event, boolean debug) { return "sweeping knockback"; }
}
