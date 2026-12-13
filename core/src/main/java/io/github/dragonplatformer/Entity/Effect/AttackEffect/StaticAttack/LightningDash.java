package io.github.dragonplatformer.Entity.Effect.AttackEffect.StaticAttack;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.Fixture;
import io.github.dragonplatformer.Entity.Actor.Enemy.Enemy;
import io.github.dragonplatformer.Entity.AnimationKey;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.Projectile;
import io.github.dragonplatformer.Entity.EffectManager;
import io.github.dragonplatformer.Entity.Entity;

import java.util.ArrayList;

public class LightningDash extends StaticAttack {
    public LightningDash(float damage, float knockback, float lifetime, float radius, EffectManager effectManager,
                         AnimationManager animManager, Body body) {
        super(damage, knockback, lifetime, radius, radius, AnimationKey.EFFECT_EMPTY, effectManager, animManager, body);
        setEffect(effectManager.obtainLightningBreath());
        init(radius, new Vector2());
    }

    @Override
    public boolean hit(Fixture contactFixture) {
        if (contactFixture.getUserData() instanceof Enemy ||
            (contactFixture.getUserData() instanceof Projectile
                && !((Projectile) contactFixture.getUserData()).getIsPlayer())) {
            new ChainLightning(
                getPosition(), 5f, 2, getDamage(), getKnockback(),
                effectManager, animManager, getBody().getWorld()
            );
        }
        return false;
    }
}
