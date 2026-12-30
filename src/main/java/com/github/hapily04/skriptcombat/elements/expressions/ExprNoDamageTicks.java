package com.github.hapily04.skriptcombat.elements.expressions;

import ch.njol.skript.classes.Changer;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.expressions.base.SimplePropertyExpression;
import ch.njol.skript.util.Timespan;
import ch.njol.util.coll.CollectionUtils;
import com.github.hapily04.skriptminestom.util.NumberUtils;
import io.github.togar2.pvp.feature.damage.VanillaDamageFeature;
import net.minestom.server.entity.LivingEntity;
import org.bukkit.event.Event;
import org.jspecify.annotations.Nullable;

@Name("Invulnerability / No Damage Time")
@Description("The remaining hurt invulnerability duration of a living entity.")
@Examples("""
	set invulnerability time of player to 0 ticks
	send "%no damage time of player%" to player""")
public class ExprNoDamageTicks extends SimplePropertyExpression<LivingEntity, Timespan> {

	static {
		register(ExprNoDamageTicks.class, Timespan.class, "(invulnerability|no damage) (time|ticks)", "livingentities");
	}

	@Override
	public @Nullable Timespan convert(LivingEntity from) {
		if (!from.hasTag(VanillaDamageFeature.NEW_DAMAGE_TIME)) return NumberUtils.timespanFrom(0);
		long until = from.getTag(VanillaDamageFeature.NEW_DAMAGE_TIME);
		long remaining = Math.max(0L, until - from.getAliveTicks());
		return NumberUtils.timespanFrom(remaining);
	}

	@Override
	public Class<?> @org.eclipse.jdt.annotation.Nullable [] acceptChange(Changer.ChangeMode mode) {
		return switch (mode) {
			case SET, ADD, REMOVE, RESET -> CollectionUtils.array(Timespan.class);
			default -> null;
		};
	}

	@Override
	public void change(Event event, @org.eclipse.jdt.annotation.Nullable Object[] delta, Changer.ChangeMode mode) {
		Long ticks = delta != null && delta.length > 0 && delta[0] instanceof Timespan ts ? NumberUtils.ticksFrom(ts) : null;
		for (LivingEntity entity : getExpr().getArray(event)) {
			long now = entity.getAliveTicks();
			long currentRemaining = entity.hasTag(VanillaDamageFeature.NEW_DAMAGE_TIME)
				? Math.max(0L, entity.getTag(VanillaDamageFeature.NEW_DAMAGE_TIME) - now)
				: 0L;
			long nextRemaining = switch (mode) {
				case RESET -> 0L;
				case SET -> ticks != null ? Math.max(0L, ticks) : currentRemaining;
				case ADD -> ticks != null ? Math.max(0L, currentRemaining + ticks) : currentRemaining;
				case REMOVE -> ticks != null ? Math.max(0L, currentRemaining - ticks) : currentRemaining;
				default -> currentRemaining;
			};
			entity.setTag(VanillaDamageFeature.NEW_DAMAGE_TIME, now + nextRemaining);
		}
	}

	@Override
	protected String getPropertyName() {
		return "invulnerability time";
	}

	@Override
	public Class<? extends Timespan> getReturnType() {
		return Timespan.class;
	}

}
