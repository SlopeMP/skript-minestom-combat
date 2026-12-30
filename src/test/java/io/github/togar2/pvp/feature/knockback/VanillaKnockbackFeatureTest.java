package io.github.togar2.pvp.feature.knockback;

import io.github.togar2.pvp.events.EntityKnockbackEvent;
import io.github.togar2.pvp.feature.CombatFeatures;
import io.github.togar2.pvp.feature.FeatureType;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.property.ServerProperties;
import net.minestom.testing.Env;
import net.minestom.testing.EnvTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@EnvTest
class VanillaKnockbackFeatureTest {
    @Test void modernBonusRespectsTheEventAndCancellation(Env env) {
        var feature = CombatFeatures.empty().add(CombatFeatures.VANILLA_KNOCKBACK)
                .build().get(FeatureType.KNOCKBACK);
        var instance = env.createFlatInstance();
        var attacker = env.createPlayer(instance, new Pos(0, 40, 0));
        var target = new LivingEntity(EntityType.ZOMBIE);
        target.setInstance(instance, new Pos(0, 40, 1)).join();
        double tps = ServerProperties.SERVER_TICKS_PER_SECOND.get();
        assertTrue(feature.applyAttackKnockback(attacker, target, 0.5));
        assertEquals(0.5 * tps, target.getVelocity().z(), 1e-9);

        target.setVelocity(Vec.ZERO);
        instance.eventNode().addListener(EntityKnockbackEvent.class, event -> {
            if (event.getKnockbackType() == EntityKnockbackEvent.KnockbackType.SWEEPING) {
                event.setCancelled(true);
            } else {
                event.setSettings(KnockbackSettings.builder().extraHorizontal(0.25).build());
            }
        });
        assertTrue(feature.applyAttackKnockback(attacker, target, 0.5));
        assertEquals(0.25 * tps, target.getVelocity().z(), 1e-9);
        var velocity = target.getVelocity();
        assertFalse(feature.applySweepingKnockback(attacker, target));
        assertEquals(velocity, target.getVelocity());
    }
}
