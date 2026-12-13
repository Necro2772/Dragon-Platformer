package io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.*;
import io.github.dragonplatformer.Entity.Actor.Enemy.Enemy;
import io.github.dragonplatformer.Entity.Actor.Player.Player;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.AttackEffect;

public class WaterBubble extends Projectile {
    float popforce = 4f;
    float slowRatio = 0.5f;
    public WaterBubble(Vector2 position, float rotationDeg, float lifetime, float radius, EffectManager effectManager,
                       AnimationManager animManager, World world) {
        super(position.x, position.y, 0, 0, 0.1f, lifetime, radius, effectManager.obtainIceSpike(),
            AnimationKey.EFFECT_EMPTY, effectManager, animManager, true, world);
        scaleEffect(radius * 2.5f);
        setRotation(rotationDeg);
        setSpeed(8);
        setAcceleration(0);
        setMass(3);
        setMovementType(MovementType.FORWARD);
        setReflectOnStatic();
        enableFriendlyFire();
        init();
        damping().set(5, 5);
    }

    @Override
    public boolean hit(Fixture contactFixture) {
        if (
            contactFixture.getUserData() instanceof Player
            || contactFixture.getUserData() instanceof WaterBubble
            || (contactFixture.getUserData() instanceof AttackEffect
                && ((AttackEffect) contactFixture.getUserData()).isPlayer)
        ) {
            return false;
        } else if (contactFixture.getUserData() instanceof Enemy
            || contactFixture.getUserData() instanceof Projectile) {
            Entity<?> e = (Entity<?>) contactFixture.getUserData();
            e.applyWeightedImpulse(new Vector2(e.getBody().getLinearVelocity()).scl(-slowRatio));
            e.applyWeightedImpulse(e.getPosition().sub(getPosition()).setLength(popforce));
        }
        return super.hit(contactFixture);
    }
}
