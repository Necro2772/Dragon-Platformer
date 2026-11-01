package io.github.dragonplatformer.Entity.Actor.Enemy;

import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.*;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.*;
import io.github.dragonplatformer.Screen.GameScreen;

public abstract class Wyvern extends Enemy {
    private ParticleEffect projectileChargeEffect;

    public Wyvern(float x, float y, World world, GameScreen screen, EffectManager effectManager, AnimationManager animManager,
                  AnimationKey animKey) {
        super(x, y, 1.5f, 1.5f, world, screen, effectManager, animManager, animKey);
        setPlayerSensorShape(new Vector2(15, 20), new Vector2(0, 0));
        init();
        stats().setMaxHealth(3);
        stats().setCrystalLoot(2);
        stats().setAggroRange(50);
        stats().walkSpeed = 2;
        stats().runSpeed = 4;
        stats().setAttackMaxCD(2f);

        setFlying(true);
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (getState() == EnemyState.DEATH) return;

        switch (getState()) {
            case IDLE:
                if (stats().getComboCount() < 1) {
                    setState(EnemyState.ATTACK);
                } else if (stats().getAttackOffCD() && stats().isPlayerInRange()) {
                    stats().resetComboCount();
                    setState(EnemyState.ATTACK);
                    stats().resetAttackCD();
                }
                break;
            case ATTACK:
                projectileChargeEffect.setPosition(getPosition().x + 0.7f * getSpriteDirection(), getPosition().y);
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
                projectileChargeEffect = getProjectileChargeEffect();
                projectileChargeEffect.start();
                projectileChargeEffect.setPosition(getPosition().x + 0.7f * getSpriteDirection(), getPosition().y);
                break;
        }
    }

    @Override
    protected void onAnimEvent(AnimationEvent animEvent) {
        super.onAnimEvent(animEvent);
        if (animEvent.event == AnimationEventKey.hitframe) {
            projectileChargeEffect.allowCompletion();
            attack();
        }
    }

    @Override
    public boolean damage(float attackDamage, Vector2 attackOrigin, float knockback, Fixture entityFixture) {
        boolean result = super.damage(attackDamage, attackOrigin, knockback, entityFixture);
        if (result) {
            if (getState() == EnemyState.ATTACK) {
                setState(EnemyState.IDLE);
                projectileChargeEffect.allowCompletion();
            }
        }
        return result;
    }

    @Override
    public void death() {
        super.death();
        if (projectileChargeEffect != null) projectileChargeEffect.allowCompletion();
    }

    public abstract ParticleEffect getProjectileChargeEffect();

    public abstract void attack();
}
