package com.github.hapily04.skriptcombat.elements.expressions;

import ch.njol.skript.expressions.base.SimplePropertyExpression;
import com.github.hapily04.skriptcombat.combat.CombatInstanceBinder;
import io.github.togar2.pvp.feature.FeatureType;
import net.minestom.server.entity.Player;

public final class ExprAttackCharge extends SimplePropertyExpression<Player, Number> {
    static {
        register(ExprAttackCharge.class, Number.class, "attack charge", "players");
    }

    @Override
    public Number convert(Player value) {
        var features = CombatInstanceBinder.getFeatureSet(value.getInstance());
        return features == null ? null : features.get(FeatureType.ATTACK_COOLDOWN).getAttackCooldownProgress(value);
    }

    @Override public Class<Number> getReturnType() { return Number.class; }
    @Override protected String getPropertyName() { return "attack charge"; }
}
