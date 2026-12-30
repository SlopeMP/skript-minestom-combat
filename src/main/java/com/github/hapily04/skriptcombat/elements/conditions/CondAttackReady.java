package com.github.hapily04.skriptcombat.elements.conditions;

import ch.njol.skript.conditions.base.PropertyCondition;
import com.github.hapily04.skriptcombat.combat.CombatInstanceBinder;
import io.github.togar2.pvp.feature.FeatureType;
import net.minestom.server.entity.Player;

public final class CondAttackReady extends PropertyCondition<Player> {
    static {
        register(CondAttackReady.class, PropertyType.BE, "fully charged for attack", "players");
    }

    @Override
    public boolean check(Player value) {
        var features = CombatInstanceBinder.getFeatureSet(value.getInstance());
        return features != null && features.get(FeatureType.ATTACK_COOLDOWN).getAttackCooldownProgress(value) >= 1;
    }

    @Override protected PropertyType getPropertyType() { return PropertyType.BE; }
    @Override protected String getPropertyName() { return "fully charged for attack"; }
}
