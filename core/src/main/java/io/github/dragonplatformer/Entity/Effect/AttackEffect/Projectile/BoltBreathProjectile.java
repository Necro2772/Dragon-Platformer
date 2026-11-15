package io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile;

import com.badlogic.gdx.graphics.g2d.ParticleEmitter;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.*;
import io.github.dragonplatformer.Entity.Actor.Enemy.Enemy;
import io.github.dragonplatformer.Entity.Actor.Enemy.EnemyState;
import io.github.dragonplatformer.Screen.GameContactListener;

import java.util.ArrayList;

public class BoltBreathProjectile extends Projectile {
    private final ArrayList<Entity<EnemyState>> hitEntities = new ArrayList<>();
    private int nearbyEnemySensorIndex;
    private final ArrayList<Enemy> nearbyEnemies = new ArrayList<>();
    private int chainCount = 4;

    private static final float CHAIN_DIST = 15;
    private static final float SPEED = 100;

    public BoltBreathProjectile(float damage, float knockback, float lifetime, float x, float y, float diameter,
                                Vector2 targetPos, EffectManager effectManager, AnimationManager animManager, World world) {
        super(damage, knockback, 2, lifetime, x, y, 1, effectManager.obtainLightningBreath(),
            AnimationKey.EFFECT_FIREBALL, effectManager, animManager, true, world);
        setCollisionAsCircle(diameter / 2 - 0.2f, new Vector2());
        setPassThroughEnemies();
        setTargetPos(new Vector2(targetPos));
        setAutoMove(false);
//        setMovementType(MovementType.LINE);
//        setSpeed(50);
//        setAcceleration(300);
        Vector2 impulse = new Vector2(targetPos).sub(getPosition()).setLength(SPEED);
        applyWeightedImpulse(impulse);
        setRotation(impulse.angleDeg());

        System.out.println(impulse.angleDeg());
        init();
    }

    @Override
    public void init() {
        super.init();

        FixtureDef nearbyEnemySensorDef = new FixtureDef();
        CircleShape nearbyEnemySensorShape = new CircleShape();
        nearbyEnemySensorShape.setPosition(new Vector2());
        nearbyEnemySensorShape.setRadius(CHAIN_DIST);
        nearbyEnemySensorDef.isSensor = true;
        nearbyEnemySensorDef.shape = nearbyEnemySensorShape;
        nearbyEnemySensorDef.filter.groupIndex = GameContactListener.FilterGroup.PLAYERATTACK.getBit();
        nearbyEnemySensorDef.filter.maskBits = GameContactListener.FilterBits.ENEMY.getBit();
        nearbyEnemySensorDef.filter.categoryBits = GameContactListener.FilterBits.SENSOR.getBit();
        Fixture nearbyEnemySensor = getBody().createFixture(nearbyEnemySensorDef);
        nearbyEnemySensor.setUserData(this);
        nearbyEnemySensorIndex = getBody().getFixtureList().indexOf(nearbyEnemySensor, true);

        nearbyEnemySensorShape.dispose();
    }

    @Override
    public void beginContact(Fixture entityFixture, Fixture contactFixture) {
        super.beginContact(entityFixture, contactFixture);
        if (getBody().getFixtureList().indexOf(entityFixture, true) == nearbyEnemySensorIndex) {
            if (contactFixture.getUserData() instanceof Enemy) {
                Enemy e = (Enemy) contactFixture.getUserData();
                if (!hitEntities.contains(e)) nearbyEnemies.add(e);
            }
        }
    }

    @Override
    public void endContact(Fixture entityFixture, Fixture contactFixture) {
        super.endContact(entityFixture, contactFixture);
        if (getBody().getFixtureList().indexOf(entityFixture, true) == nearbyEnemySensorIndex) {
            if (contactFixture.getUserData() instanceof Enemy) {
                Enemy e = (Enemy) contactFixture.getUserData();
                nearbyEnemies.remove(e);
            }
        }
    }

    @Override
    public boolean hit(Fixture contactFixture) {
        if (!(contactFixture.getUserData() instanceof Enemy)) return super.hit(contactFixture);
        Enemy e = (Enemy) contactFixture.getUserData();
        if (hitEntities.contains(e)) return false;
        boolean result = super.hit(contactFixture);
        if (result) {
            chainCount--;
            hitEntities.add(e);
            nearbyEnemies.removeIf(Entity::isDestroyed);
            nearbyEnemies.remove(e);

            if (chainCount > 0 && !nearbyEnemies.isEmpty()) {
                boolean validTarget = false;
                for (Enemy nextTarget : nearbyEnemies) {
                    if (getLOS(nextTarget.getPosition())) {
                        setSpawnPos(getPosition());
                        setTargetPos(new Vector2(nearbyEnemies.get(0).getPosition()));
                        applyWeightedImpulse(getBody().getLinearVelocity().scl(-1));
                        Vector2 newVel = new Vector2(getTargetPos()).sub(getPosition()).setLength(SPEED);
                        applyWeightedImpulse(newVel);
                        //applyWeightedImpulse(new Vector2(getTargetPos()).sub(getPosition()).setLength2(getBody().getLinearVelocity().len2()));
                        setRotation(newVel.angleDeg());
                        validTarget = true;
                        break;
                    }
                }
                if (!validTarget) delayedDestroy();
            } else {
                delayedDestroy();
            }
        }
        return result;
    }
}
