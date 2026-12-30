package com.github.hapily04.skriptcombat.elements.events.wrapper;

import ch.njol.skript.classes.Changer;
import ch.njol.skript.events.wrapper.EventWrapper;
import ch.njol.skript.events.wrapper.marker.EntityInstanceEventMarker;
import ch.njol.skript.registrations.EventValues;
import ch.njol.skript.util.DamageCause;
import io.github.togar2.pvp.events.FinalDamageEvent;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.damage.Damage;
import org.skriptlang.skript.bukkit.lang.eventvalue.EventValue;

public class FinalDamageWrapper extends EventWrapper<FinalDamageEvent> implements EntityInstanceEventMarker {

	static {
		EventValues.registerEventValue(EventValue.builder(FinalDamageWrapper.class, Entity.class)
			.patterns("victim")
			.getter(from -> from.getEvent().getEntity())
			.build());
		EventValues.registerEventValue(EventValue.builder(FinalDamageWrapper.class, Entity.class)
			.patterns("attacker")
			.getter(from -> {
				Damage damage = from.getEvent().getDamage();
				return damage.getAttacker() != null ? damage.getAttacker() : damage.getSource();
			})
			.build());
		EventValues.registerEventValue(EventValue.builder(FinalDamageWrapper.class, Entity.class)
			.patterns("projectile")
			.getter(from -> {
				Damage damage = from.getEvent().getDamage();
				Entity source = damage.getSource();
				return source != null && source != damage.getAttacker() ? source : null;
			})
			.build());
		EventValues.registerEventValue(EventValue.builder(FinalDamageWrapper.class, DamageCause.class)
			.patterns("damage-cause", "damage-type")
			.getter(from -> DamageCause.of(from.getEvent().getDamage().getType()))
			.build());
		EventValues.registerEventValue(EventValue.simple(FinalDamageWrapper.class, DamageCause.class,
			from -> DamageCause.of(from.getEvent().getDamage().getType())));
		EventValues.registerEventValue(EventValue.builder(FinalDamageWrapper.class, Number.class)
			.patterns("damage")
			.getter(from -> from.getEvent().getDamage().getAmount())
			.registerChanger(Changer.ChangeMode.SET, (event, value) -> event.getEvent().getDamage().setAmount(Math.max(0f, value.floatValue())))
			.registerChanger(Changer.ChangeMode.ADD, (event, value) -> event.getEvent().getDamage().setAmount(Math.max(0f, event.getEvent().getDamage().getAmount() + value.floatValue())))
			.registerChanger(Changer.ChangeMode.REMOVE, (event, value) -> event.getEvent().getDamage().setAmount(Math.max(0f, event.getEvent().getDamage().getAmount() - value.floatValue())))
			.build());
		EventValues.registerEventValue(EventValue.builder(FinalDamageWrapper.class, Integer.class)
			.patterns("invulnerability-ticks")
			.getter(from -> from.getEvent().getInvulnerabilityTicks())
			.registerChanger(Changer.ChangeMode.SET, (event, value) -> event.getEvent().setInvulnerabilityTicks(value))
			.build());
		EventValues.registerEventValue(EventValue.builder(FinalDamageWrapper.class, Boolean.class)
			.patterns("animate")
			.getter(from -> from.getEvent().shouldAnimate())
			.registerChanger(Changer.ChangeMode.SET, (event, value) -> event.getEvent().setAnimate(value))
			.build());
		EventValues.registerEventValue(EventValue.builder(FinalDamageWrapper.class, Boolean.class)
			.patterns("killing")
			.getter(from -> from.getEvent().doesKillEntity())
			.build());
	}

	public FinalDamageWrapper(FinalDamageEvent event) {
		super(event);
	}

}
