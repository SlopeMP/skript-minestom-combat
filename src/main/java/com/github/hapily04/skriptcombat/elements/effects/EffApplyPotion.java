package com.github.hapily04.skriptcombat.elements.effects;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.doc.Since;
import ch.njol.skript.lang.Effect;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser.ParseResult;
import ch.njol.skript.util.Timespan;
import ch.njol.util.Kleenean;
import com.github.hapily04.skriptcombat.elements.util.AppliedPotion;
import com.github.hapily04.skriptminestom.util.NumberUtils;
import io.github.togar2.pvp.potion.item.CombatPotionTypes;
import net.minestom.server.ServerFlag;
import net.minestom.server.entity.Entity;
import net.minestom.server.potion.PotionEffect;
import org.bukkit.event.Event;
import org.jetbrains.annotations.Nullable;

@Name("Apply Potion Effect")
@Description("Applies one or more potion effects to entities.")
@Examples("""
	apply poison to player
	apply speed to player for 5 seconds
	apply potion of strength 2 to player for 10 seconds
	apply potion effect of speed of tier {_level} for {_time} to player""")
@Since("1.0.0")
public class EffApplyPotion extends Effect {

	private static final int DEFAULT_DURATION_TICKS = 15 * ServerFlag.SERVER_TICKS_PER_SECOND;

	static {
		Skript.registerEffect(EffApplyPotion.class,
			"apply %potioneffects% to %entities%",
			"apply [potion of] %potioneffecttypes% [[of] [tier] %-number%] to %entities% [for %-timespan%]");
	}

	private @Nullable Expression<AppliedPotion> effects;
	private @Nullable Expression<PotionEffect> types;
	private @Nullable Expression<Number> tier;
	private Expression<Entity> entities;
	private @Nullable Expression<Timespan> duration;

	@Override
	@SuppressWarnings("unchecked")
	public boolean init(Expression<?>[] exprs, int matchedPattern, Kleenean isDelayed, ParseResult parseResult) {
		if (matchedPattern == 0) {
			this.effects = (Expression<AppliedPotion>) exprs[0];
			this.entities = (Expression<Entity>) exprs[1];
		} else {
			this.types = (Expression<PotionEffect>) exprs[0];
			this.tier = (Expression<Number>) exprs[1];
			this.entities = (Expression<Entity>) exprs[2];
			this.duration = (Expression<Timespan>) exprs[3];
		}
		return true;
	}

	@Override
	protected void execute(Event event) {
		AppliedPotion[] toApply;
		if (this.effects != null) {
			toApply = this.effects.getArray(event);
		} else {
			assert this.types != null;
			PotionEffect[] effectTypes = this.types.getArray(event);
			if (effectTypes.length == 0) return;
			int amplifier = 0;
			if (this.tier != null) {
				Number t = this.tier.getSingle(event);
				if (t != null) amplifier = Math.max(0, t.intValue() - 1);
			}
			Integer explicitTicks = null;
			if (this.duration != null) {
				Timespan ts = this.duration.getSingle(event);
				if (ts != null) explicitTicks = (int) Math.max(1L, NumberUtils.ticksFrom(ts));
			}
			toApply = new AppliedPotion[effectTypes.length];
			for (int i = 0; i < effectTypes.length; i++) {
				int ticks = explicitTicks != null ? explicitTicks : defaultTicks(effectTypes[i], amplifier);
				toApply[i] = new AppliedPotion(effectTypes[i], amplifier, ticks);
			}
		}
		if (toApply.length == 0) return;
		for (Entity entity : this.entities.getArray(event)) {
			AppliedPotion.apply(entity, toApply);
		}
	}

	private static int defaultTicks(PotionEffect type, int amplifier) {
		Integer vanilla = CombatPotionTypes.defaultDuration(type, amplifier);
		return vanilla != null ? vanilla : DEFAULT_DURATION_TICKS;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		if (this.effects != null) {
			return "apply " + this.effects.toString(event, debug) + " to " + this.entities.toString(event, debug);
		}
		return "apply " + (this.types != null ? this.types.toString(event, debug) : "")
			+ " to " + this.entities.toString(event, debug)
			+ (this.duration != null ? " for " + this.duration.toString(event, debug) : "");
	}

}
