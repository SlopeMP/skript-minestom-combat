package com.github.hapily04.skriptcombat.elements.expressions;

import ch.njol.skript.classes.Changer;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.expressions.base.SimplePropertyExpression;
import ch.njol.util.coll.CollectionUtils;
import io.github.togar2.pvp.feature.fall.VanillaFallFeature;
import net.minestom.server.entity.Entity;
import org.bukkit.event.Event;
import org.jspecify.annotations.Nullable;

@Name("Fall Distance")
@Description("The accumulated fall distance of an entity tracked by the combat fall feature.")
@Examples("""
	set fall distance of player to 0
	send "%fall distance of player%" to player""")
public class ExprFallDistance extends SimplePropertyExpression<Entity, Number> {

	static {
		register(ExprFallDistance.class, Number.class, "fall distance", "entities");
	}

	@Override
	public @Nullable Number convert(Entity from) {
		return from.hasTag(VanillaFallFeature.FALL_DISTANCE) ? from.getTag(VanillaFallFeature.FALL_DISTANCE) : 0.0;
	}

	@Override
	public Class<?> @org.eclipse.jdt.annotation.Nullable [] acceptChange(Changer.ChangeMode mode) {
		return switch (mode) {
			case SET, ADD, REMOVE, RESET -> CollectionUtils.array(Number.class);
			default -> null;
		};
	}

	@Override
	public void change(Event event, @org.eclipse.jdt.annotation.Nullable Object[] delta, Changer.ChangeMode mode) {
		Double val = delta != null && delta.length > 0 && delta[0] instanceof Number n ? n.doubleValue() : null;
		for (Entity entity : getExpr().getArray(event)) {
			double current = entity.hasTag(VanillaFallFeature.FALL_DISTANCE)
				? entity.getTag(VanillaFallFeature.FALL_DISTANCE) : 0.0;
			double next = switch (mode) {
				case RESET -> 0.0;
				case SET -> val != null ? val : current;
				case ADD -> val != null ? current + val : current;
				case REMOVE -> val != null ? current - val : current;
				default -> current;
			};
			entity.setTag(VanillaFallFeature.FALL_DISTANCE, Math.max(0.0, next));
		}
	}

	@Override
	protected String getPropertyName() {
		return "fall distance";
	}

	@Override
	public Class<? extends Number> getReturnType() {
		return Number.class;
	}

}
