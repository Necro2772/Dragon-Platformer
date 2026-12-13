package io.github.dragonplatformer.Entity.Actor.Enemy;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import io.github.dragonplatformer.Entity.AnimationKey;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.VisualEffect.EnemyDeathVisual;
import io.github.dragonplatformer.Entity.Actor.Actor;
import io.github.dragonplatformer.Entity.Actor.Player.Player;
import io.github.dragonplatformer.Entity.Effect.Loot.Crystal;
import io.github.dragonplatformer.Entity.EffectManager;
import io.github.dragonplatformer.Entity.MovementType;
import io.github.dragonplatformer.GameScreen.GameContactListener;
import io.github.dragonplatformer.GameScreen.GameScreen;

import java.util.ArrayList;

public abstract class Enemy extends Actor<EnemyState> {
    private Vector2 playerSensorSize = new Vector2(15, 10);
    private Vector2 playerSensorCenter = new Vector2(0, -playerSensorSize.y/2);
    private int playerSensorIndex = -1;
    private final FixtureDef playerSensorDef;
    private final ArrayList<Fixture> nearbyEnemies = new ArrayList<>();
    private float disperseDist = 5;
    private int nearbyEnemySensorIndex = -1;
    private final FixtureDef nearbyEnemySensorDef;
    private boolean trackPlayer = true;

    public Enemy(float x, float y, float width, float height, World world, GameScreen screen, EffectManager effectManager,
                 AnimationManager animManager, AnimationKey animKey) {
        super(x, y, width, height, animManager.getEnemyAnims(animKey), animManager.getEnemyAnimEvents(animKey),
            world, screen, effectManager, animManager);
        setAsEnemy();
        this.setStats(new EnemyStats());

        playerSensorDef = new FixtureDef();
        playerSensorDef.filter.categoryBits = GameContactListener.FilterBits.SENSOR.getBit();
        playerSensorDef.filter.maskBits = GameContactListener.FilterBits.PLAYER.getBit();
        playerSensorDef.isSensor = true;
        nearbyEnemySensorDef = new FixtureDef();
        nearbyEnemySensorDef.filter.categoryBits = GameContactListener.FilterBits.SENSOR.getBit();
        nearbyEnemySensorDef.filter.maskBits = GameContactListener.FilterBits.NONE.getBit();
        nearbyEnemySensorDef.filter.groupIndex = GameContactListener.FilterGroup.ENEMYDEFAULT.getBit();
        nearbyEnemySensorDef.isSensor = true;
        setState(EnemyState.IDLE);
        damping().set(10, 20);
    }

    @Override
    public void init() {
        super.init();
        PolygonShape playerSensorShape = new PolygonShape();
        playerSensorShape.setAsBox(playerSensorSize.x, playerSensorSize.y, playerSensorCenter, 0);
        playerSensorDef.shape = playerSensorShape;
        Fixture playerSensorFixture = getBody().createFixture(playerSensorDef);
        playerSensorIndex = getBody().getFixtureList().indexOf(playerSensorFixture, true);
        playerSensorShape.dispose();

        CircleShape nearbyEnemyShape = new CircleShape();
        nearbyEnemyShape.setRadius(disperseDist);
        nearbyEnemySensorDef.shape = nearbyEnemyShape;
        Fixture nearbyEnemyFixture = getBody().createFixture(nearbyEnemySensorDef);
        nearbyEnemyFixture.setUserData(this);
        nearbyEnemySensorIndex = getBody().getFixtureList().indexOf(nearbyEnemyFixture, true);
        nearbyEnemyShape.dispose();
    }

    public void setNearbyEnemyGroupIndex(short groupIndex) {
        nearbyEnemySensorDef.filter.groupIndex = groupIndex;
    }

    public void setPlayerSensorShape(Vector2 playerSensorSize) {
        setPlayerSensorShape(playerSensorSize, new Vector2());
    }

    public void setPlayerSensorShape(Vector2 playerSensorSize, Vector2 playerSensorCenter) {
        this.playerSensorSize = playerSensorSize;
        this.playerSensorCenter = playerSensorCenter;
    }

    public void setDisperseDist(float disperseDist) {
        this.disperseDist = disperseDist;
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (stats().getHealth() <= 0) {
            setState(EnemyState.DEATH);
        }
        if (anims.get(getState()) == null || anims.get(getState()).isAnimationFinished(getStateTime())) {
            if (getState() == EnemyState.DEATH) {
                death();
                return;
            }
            else if (getState().nextState() != null) {
                setState(getState().nextState());
            }
        }
        if (stats().isPlayerInRange() && !stats().isPlayerSighted()) {
            if (getLOS(stats().getPlayerPos())) stats().setPlayerSighted(true);
        }
        if (stats().isPlayerSighted() && !stats().isPlayerInRange()) {
            if (getBody().getPosition().dst(stats().getPlayerPos()) > stats().getAggroRange()) {
                stats().setPlayerSighted(false);
            }
        }
        if (stats().isPlayerSighted() && getState().isNonBlocking()) {
            if (getBody().getPosition().x < stats().getPlayerPos().x) setSpriteDirection(1);
            else setSpriteDirection(-1);
        }
        if (!nearbyEnemies.isEmpty()) {
            float disperseTotal = 0;
            for (Fixture enemy : nearbyEnemies) {
                float disperseDist = this.disperseDist + ((Enemy) enemy.getUserData()).disperseDist;
                disperseTotal += (float) (stats().getDisperseForce() *
                                    Math.sin(90 * (disperseDist - getPosition().dst(enemy.getBody().getPosition())) / disperseDist));
            }
            applyWeightedForce(getNearbyEnemyDirection().scl(-disperseTotal));
        }
        updateMovementType();
    }

    private void updateMovementType() {
        damping().set(stats().flyDampingX, stats().flyDampingY);
        setAcceleration(stats().acceleration);
        if (stats().isPlayerSighted()) {
            if (trackPlayer) getTargetPos().set(stats().getPlayerPos());
            float dst = stats().getPlayerPos().dst(getPosition());
            if (dst < stats().getMinDst()) {
                setMovementType(MovementType.FLEE);
                setSpeed(stats().runSpeed);
            } else if (dst < stats().getMaxDst()) {
                setMovementType(MovementType.CAUTION);
                setSpeed(stats().walkSpeed);
            } else {
                setMovementType(MovementType.APPROACH);
                setSpeed(stats().runSpeed);
            }
        } else {
            setMovementType(MovementType.IDLE);
            setSpeed(stats().walkSpeed);
        }
    }

    public void setTrackPlayer(boolean trackPlayer) {
        this.trackPlayer = trackPlayer;
    }

    @Override
    public void beginContact(Fixture entityFixture, Fixture contactFixture) {
        super.beginContact(entityFixture, contactFixture);
        if (getBody().getFixtureList().indexOf(entityFixture, true) == playerSensorIndex) {
            if (contactFixture.getUserData() instanceof Player) {
                stats().setPlayerInRange(true);
                stats().staggerAttackCD();
                stats().setPlayerPos(contactFixture.getBody().getPosition());
                stats().setPlayerVel(contactFixture.getBody().getLinearVelocity());
            }
        }
        if (getBody().getFixtureList().indexOf(entityFixture, true) == nearbyEnemySensorIndex) {
            if (nearbyEnemies.size() <= 5) nearbyEnemies.add(contactFixture);
        }
    }

    @Override
    public void endContact(Fixture entityFixture, Fixture contactFixture) {
        super.endContact(entityFixture, contactFixture);
        if (getBody().getFixtureList().indexOf(entityFixture, true) == playerSensorIndex) {
            if (contactFixture.getUserData() instanceof Player) {
                stats().setPlayerInRange(false);
            }
        }
        if (getBody().getFixtureList().indexOf(entityFixture, true) == nearbyEnemySensorIndex) {
            nearbyEnemies.remove(contactFixture);
        }
    }

    @Override
    public void death() {
        // TODO: cap spawn rate so these don't all overlap and cause physics to happen
        for (int i = 0; i < stats().getCrystalLoot(); i++) {
            Crystal loot = new Crystal(
                (float) (getBody().getPosition().x + (Math.random() - 0.5f) * getWidth()),
                (float) (getBody().getPosition().y + (Math.random() - 0.5f) * getHeight()), 1f, 1f,
                getBody().getWorld(), effectManager, animManager
            );
            float impulse = (float) Math.random() * 10 + 3;
            Vector2 dir = new Vector2((float) (Math.random() * 10 - 5), 3).nor();
            loot.applyWeightedImpulse(dir.scl(impulse));
        }
        new EnemyDeathVisual(getBody().getPosition().x, getBody().getPosition().y, effectManager, animManager, getBody().getWorld());
        destroy();
        screen.enemyDeath();
    }

    @Override
    public boolean damage(float attackDamage, Vector2 attackOrigin, float knockback, Fixture entityFixture, boolean stun) {
        if (super.damage(attackDamage, attackOrigin, knockback, entityFixture, stun)) {
            if (stats().isStunOnHit()) stats().setHitTimer(0.2f);
            return true;
        }
        return false;
    }

    @Override
    public EnemyStats stats() {
        return (EnemyStats) super.stats();
    }

    private Vector2 getNearbyEnemyDirection() {
        if (nearbyEnemies.isEmpty()) return new Vector2();
        Vector2 average = new Vector2(nearbyEnemies.get(0).getBody().getPosition());
        for (int i = 1; i < nearbyEnemies.size(); i++) {
            average.add(nearbyEnemies.get(i).getBody().getPosition());
        }
        average.scl(1f / nearbyEnemies.size());
        return average.sub(getPosition()).nor();
    }

    protected Vector2 getPredictedPlayerPos(float time) {
        return new Vector2(stats().getPlayerPos()).add(new Vector2(stats().getPlayerVel()).scl(time));
    }

}
