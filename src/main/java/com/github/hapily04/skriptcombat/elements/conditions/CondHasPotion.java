package com.github.hapily04.skriptcombat.elements.conditions;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Condition;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.util.Kleenean;
import net.minestom.server.entity.Entity;
import net.minestom.server.potion.PotionEffect;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Has Potion Effect")
@Description("Checks whether entities currently have specific potion effects.")
@Examples("""
	if player has potion effect speed:
	if player does not have potion poison:""")
public class CondHasPotion extends Condition {

	static {
		Skript.registerCondition(CondHasPotion.class,
			"%entities% (has|have) [the] potion [effect[s]] %potioneffecttypes%",
			"%entities% (doesn't|does not|don't|do not) have [the] potion [effect[s]] %potioneffecttypes%");
	}

	private Expression<Entity> entities;
	private Expression<PotionEffect> effects;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		entities = (Expression<Entity>) expressions[0];
		effects = (Expression<PotionEffect>) expressions[1];
		setNegated(matchedPattern == 1);
		return true;
	}

	@Override
	public boolean check(Event event) {
		return entities.check(event, entity ->
			effects.check(event, entity::hasEffect), isNegated());
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return entities.toString(event, debug) + (isNegated() ? " does not have potion " : " has potion ")
			+ effects.toString(event, debug);
	}

}
