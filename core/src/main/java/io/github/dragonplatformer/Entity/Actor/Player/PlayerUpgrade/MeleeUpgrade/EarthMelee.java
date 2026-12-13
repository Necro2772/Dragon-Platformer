package io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.MeleeUpgrade;

import io.github.dragonplatformer.Entity.Actor.Player.Player;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.OrbitingCrystal;
import io.github.dragonplatformer.Entity.EffectManager;

import java.util.ArrayList;

public class EarthMelee extends MeleeUpgrade {
    private final ArrayList<OrbitingCrystal> crystals = new ArrayList<>();

    public EarthMelee() {
        super();
    }

    @Override
    public void useElementalMelee(Player player, EffectManager effectManager, AnimationManager animManager) {
        super.useElementalMelee(player, effectManager, animManager);
        for (OrbitingCrystal crystal : crystals) {
            if (!crystal.isDestroyed()) crystal.delayedDestroy();
        }
        crystals.clear();
        int numCrystals = player.stats().glideLevel;
        for (int i = 0; i < numCrystals; i++) {
            float angle = (float) Math.random() * 360;
            crystals.add(new OrbitingCrystal(
                player.getPosition(), player.getBody().getPosition(), 16 + i * 4, angle, 1, 10, 1, 8f, 1f,
                effectManager, animManager, player.getBody().getWorld()
            ));
        }
    }

    @Override
    public float getElementalMeleeCost(Player player) {
        return 50;
    }
}
