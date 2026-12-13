package io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.AnimationKey;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.EffectManager;
import io.github.dragonplatformer.Entity.MovementType;

public class ConduitBreathProjectile extends Projectile {
    private final float attackDelay = 1f;
    private float attackCD = attackDelay;
    private final Vector2 playerPos;
    private float moveTimer;
    private final float range2 = (float) Math.pow(30, 2);

    private final float damage;
    private final float knockback;

    public ConduitBreathProjectile(float damage, float knockback, float lifetime, float moveTime, Vector2 position, Vector2 playerPos,
                                   Vector2 targetPos, EffectManager effectManager, AnimationManager animManager, World world) {
        super(position.x, position.y, 0, 0, 20, lifetime, 1,
            effectManager.obtainLightningBreath(), AnimationKey.EFFECT_EMPTY, effectManager, animManager, true, world);
        this.playerPos = playerPos;
        moveTimer = moveTime;
        this.damage = damage;
        this.knockback = knockback;
        setPassThroughEnemies();
        setReflectOnStatic(0.5f);
        setAutoMove(true);
        setTargetPos(new Vector2(targetPos));
        setMovementType(MovementType.LINE);
        setSpeed(30);
        setAcceleration(0);
        init();
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (enabled) {
            if (moveTimer > 0) {
                moveTimer -= delta;
                if (moveTimer <= 0) disableMovement();
            }
            if (moveTimer <= 0) {
                attackCD -= delta;
                if (attackCD <= 0) {
                    attackCD = attackDelay;
                    if (playerPos.dst2(getPosition()) <= range2 && getLOS(playerPos)) {
//                        new ConduitBolt(
//                            damage, knockback, 1, getPosition(), 1, playerPos, effectManager,
//                            animManager, getBody().getWorld()
//                        );
                    }
                }
            }
        }
    }

    @Override
    public boolean hit(Fixture contactFixture) {
        return false;
    }

    private void disableMovement() {
        setSpeed(0);
        setAcceleration(0);
        damping().set(100, 100);
        setVelFromSpeed(0);
    }

}
