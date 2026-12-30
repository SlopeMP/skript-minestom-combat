package com.github.hapily04.skriptcombat.elements.events;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Literal;
import ch.njol.skript.lang.SkriptEvent;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.util.coll.CollectionUtils;
import com.github.hapily04.skriptcombat.elements.events.wrapper.ProjectileCollideBlockWrapper;
import com.github.hapily04.skriptcombat.elements.events.wrapper.ProjectileCollideEntityWrapper;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Projectile Hit")
@Description("Called when a projectile hits either a block or an entity.")
@Examples("""
	on projectile hit:
		broadcast "%projectile% hit something!\"""")
public class EvtProjectileHit extends SkriptEvent {

	static {
		Class<? extends Event>[] eventTypes = CollectionUtils.array(
			ProjectileCollideBlockWrapper.class,
			ProjectileCollideEntityWrapper.class
		);
		Skript.registerEvent("Projectile Hit", EvtProjectileHit.class, eventTypes,
			"projectile (hit|collide)");
	}

	@Override
	public boolean init(Literal<?>[] args, int matchedPattern, SkriptParser.ParseResult parseResult) {
		return true;
	}

	@Override
	public boolean check(Event event) {
		return event instanceof ProjectileCollideBlockWrapper || event instanceof ProjectileCollideEntityWrapper;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "projectile hit";
	}

}
