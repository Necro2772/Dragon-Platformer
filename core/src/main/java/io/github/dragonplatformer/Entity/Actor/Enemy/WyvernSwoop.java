package io.github.dragonplatformer.Entity.Actor.Enemy;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.*;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.MeleeAttack.EmptyMelee;
import io.github.dragonplatformer.Screen.GameScreen;

public class WyvernSwoop extends Enemy {

    public WyvernSwoop(float x, float y, World world, GameScreen screen, EffectManager effectManager, AnimationManager animManager) {
        super(x, y, 1.5f, 1.5f, world, screen, effectManager, animManager, AnimationKey.ENEMY_WYVERN);
        setHitboxShapeCircle(1f);
        setPlayerSensorShape(new Vector2(15, 10), new Vector2(0, 0));
        init();
        stats().setMaxHealth(3);
        stats().setCrystalLoot(10);
        stats().setAggroRange(20);
        setDisperseDist(2);
        stats().walkSpeed = 2;
        stats().runSpeed = 4;
        stats().setAttackCD(3f);

        setFlying(true);
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (getState() == EnemyState.DEATH) return;

        switch (getState()) {
            case IDLE:
                if (stats().getComboCount() < 0) {
                    setState(EnemyState.ATTACK);
                } else if (stats().getAttackOffCD() && stats().isPlayerInRange()) {
                    stats().resetComboCount();
                    setState(EnemyState.ATTACK);
                    stats().resetAttackCD();
                }
                break;
            case ATTACK:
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
                break;
        }
    }

    @Override
    protected void onAnimEvent(AnimationEvent animEvent) {
        super.onAnimEvent(animEvent);
        if (animEvent.event == AnimationEventKey.hitframe) {
            attack();
        }
    }

    private void attack() {

    }

    @Override
    public boolean damage(float attackDamage, Vector2 attackOrigin, float knockback, Fixture entityFixture) {
        boolean result = super.damage(attackDamage, attackOrigin, knockback, entityFixture);
        if (result) {
            if (getState() == EnemyState.ATTACK) {
                setState(EnemyState.IDLE);
            }
        }
        return result;
    }

    @Override
    public void death() {
        super.death();
    }
}
