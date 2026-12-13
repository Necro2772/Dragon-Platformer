package io.github.dragonplatformer.Entity.Actor.Enemy;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.*;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.StaticAttack.EmptyMelee;
import io.github.dragonplatformer.GameScreen.GameScreen;

public class WyvernSwoop extends Enemy {
    final Vector2 homePos = new Vector2();
    public WyvernSwoop(float x, float y, World world, GameScreen screen, EffectManager effectManager, AnimationManager animManager) {
        super(x, y, 1.5f, 1.5f, world, screen, effectManager, animManager, AnimationKey.ENEMY_WYVERN_SWOOP);
        homePos.set(x, y);
        setHitboxShapeCircle(1f);
        setPlayerSensorShape(new Vector2(26, 14));
        init();
        stats().setMaxHealth(3);
        stats().setCrystalLoot(10);
        setDisperseDist(2);
        stats().walkSpeed = 4;
        stats().runSpeed = 10;
        stats().setMinDst(0);
        stats().setMaxDst(6);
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
                if (stateTime > 0.25f) {
                    setMovementType(MovementType.LINE);
                    setSpeed(30);
                    setAcceleration(60, 10);
                } else {
                    setSpeed(4);
                }
                break;
        }
    }

    @Override
    public void beginState() {
        super.beginState();
        if (getState() == EnemyState.ATTACK) {
            spawnPos().set(getPosition());
            setFloating(true);
            setFlying(false);
            stats().incrementComboCount();
        }
    }

    @Override
    protected void endState() {
        super.endState();
        if (getState() == EnemyState.ATTACK) {
            spawnPos().set(homePos);
            setTrackPlayer(true);
            setFloating(false);
            setFlying(true);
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
        setTrackPlayer(false);
        new EmptyMelee(
            1, 10, 1f, 2f, new Vector2(),
            effectManager, animManager, getBody()
        );
    }

    @Override
    public boolean damage(float attackDamage, Vector2 attackOrigin, float knockback, Fixture entityFixture, boolean stun) {
        boolean result = super.damage(attackDamage, attackOrigin, knockback, entityFixture, stun);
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
