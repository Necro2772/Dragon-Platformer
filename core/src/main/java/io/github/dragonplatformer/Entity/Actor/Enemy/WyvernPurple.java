package io.github.dragonplatformer.Entity.Actor.Enemy;

import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.*;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.Fireball;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.PredictiveFireball;
import io.github.dragonplatformer.Screen.GameScreen;

public class WyvernPurple extends Enemy {
    private final float idleWait = 1.5f;
    private float attackTimer = (float) (idleWait * (1 + Math.random()));

    private ParticleEffect fireChargeEffect;

    public WyvernPurple(float x, float y, World world, GameScreen screen, EffectManager effectManager, AnimationManager animManager) {
        super(x, y, 1.5f, 1.5f, world, screen, effectManager, animManager, AnimationKey.ENEMY_WYVERN_PURPLE);
        setPlayerSensorShape(new Vector2(15, 20), new Vector2(0, 0));
        init();
        stats().setMaxHealth(3);
        stats().setCrystalLoot(2);
        stats().setAggroRange(50);
        stats().walkSpeed = 2;
        stats().runSpeed = 4;

        setFlying(true);
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (getState() == EnemyState.DEATH) return;
        if (stats().getHitTimer() >= 0) return;
        attackTimer -= delta;

        switch (getState()) {
            case IDLE:
                if (stats().getComboCount() < 1) {
                    setState(EnemyState.ATTACK);
                } else if (attackTimer < 0 && stats().isPlayerInRange()) {
                    stats().resetComboCount();
                    setState(EnemyState.ATTACK);
                }
                break;
            case ATTACK:
                fireChargeEffect.setPosition(getPosition().x + 0.7f * getSpriteDirection(), getPosition().y);
                break;
        }
    }

    @Override
    public void beginState() {
        super.beginState();
        switch (getState()) {
            case IDLE:
                break;
            case ATTACK:
                stats().incrementComboCount();
                fireChargeEffect = effectManager.obtainChargeFirePurple();
                fireChargeEffect.start();
                fireChargeEffect.setPosition(getPosition().x + 0.7f * getSpriteDirection(), getPosition().y);
                break;
        }
    }

    @Override
    protected void onAnimEvent(AnimationEvent animEvent) {
        super.onAnimEvent(animEvent);
        if (animEvent.event == AnimationEventKey.hitframe) {
            fireChargeEffect.allowCompletion();
            attack();
        }
    }

    private void attack() {
        // Predictive, purple
        new PredictiveFireball(
            1, 5, 1, getBody().getPosition().x,
            getBody().getPosition().y + getWidth() / 2f, 2,
            stats().getPlayerPos(), stats().getPlayerVel(),
            effectManager, animManager, false, getBody().getWorld()
        );
    }



    @Override
    public void death() {
        super.death();
        if (fireChargeEffect != null) fireChargeEffect.allowCompletion();
    }
}
