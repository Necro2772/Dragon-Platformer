package io.github.dragonplatformer.Entity.Actor;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import io.github.dragonplatformer.Entity.*;
import io.github.dragonplatformer.GameScreen.GameContactListener;
import io.github.dragonplatformer.GameScreen.GameScreen;

import java.util.List;
import java.util.Map;

public abstract class Actor<T extends EntityState> extends Entity<T> {
    protected final GameScreen screen;
    private final FixtureDef bodyFixtureDef;
    private final FixtureDef hitboxDef;
    private int jumpSensorIndex = -1;
    private int hitboxIndex = -1;
    private int ragdollIndex = -1;
    private Vector2 hitboxSize;
    private float hitboxRadius = -1;
    private Vector2 hitboxCenter = new Vector2();
    private int groundContact = 0;
    //private final ArrayList<Fixture> overlapFixtures = new ArrayList<>();
    private float hitEffectTimer = 0;
    private ActorStats stats;
    private boolean bufferLand = false;

    public Actor(float x, float y, float width, float height, Map<T, AnimationWrapper> anims,
                 Map<T, List<AnimationEvent>> animEvents, World world, GameScreen screen,
                 EffectManager effectManager, AnimationManager animManager) {
        super(x, y, width, height, anims, animEvents, effectManager, animManager, world);
        bodyFixtureDef = new FixtureDef();
        bodyFixtureDef.density = 0.5f;
        bodyFixtureDef.friction = 0;
        bodyFixtureDef.filter.maskBits = GameContactListener.FilterBits.STATIC.getBit();
        hitboxSize = new Vector2(width/2, height/2);
        hitboxDef = new FixtureDef();
        hitboxDef.isSensor = true;
        this.screen = screen;
    }

    @Override
    public void init() {
        super.init();
        Shape bodyCollision;
        if (hitboxRadius <= 0) {
            bodyCollision = new PolygonShape();
            ((PolygonShape) bodyCollision).setAsBox(hitboxSize.x, hitboxSize.y, hitboxCenter, 0);
        } else {
            bodyCollision = new CircleShape();
            bodyCollision.setRadius(hitboxRadius);
            ((CircleShape) bodyCollision).setPosition(hitboxCenter);
        }
        bodyFixtureDef.shape = bodyCollision;
        bodyFixtureDef.restitution = 0;

        Fixture bodyFixture = getBody().createFixture(bodyFixtureDef);
        bodyFixture.setUserData(this);

        PolygonShape jumpSensorShape = new PolygonShape();
        if (hitboxRadius <= 0) {
            jumpSensorShape.setAsBox(hitboxSize.x - 0.1f, 0.2f,
                new Vector2(hitboxCenter.x, hitboxCenter.y - hitboxSize.y ), 0);
        } else {
            jumpSensorShape.setAsBox(hitboxRadius - 0.1f, 0.2f,
                new Vector2(hitboxCenter.x, hitboxCenter.y - hitboxRadius ), 0);
        }
        FixtureDef jumpSensorDef = new FixtureDef();
        jumpSensorDef.shape = jumpSensorShape;
        jumpSensorDef.isSensor = true;
        jumpSensorDef.filter.categoryBits = GameContactListener.FilterBits.SENSOR.getBit();
        jumpSensorDef.filter.maskBits = GameContactListener.FilterBits.STATIC.getBit();
        Fixture sensorFixture = getBody().createFixture(jumpSensorDef);
        sensorFixture.setUserData(this);

        hitboxDef.shape = bodyCollision;
        Fixture hitboxFixture = getBody().createFixture(hitboxDef);
        hitboxFixture.setUserData(this);

        ragdollIndex = getBody().getFixtureList().indexOf(bodyFixture, true);
        jumpSensorIndex = getBody().getFixtureList().indexOf(sensorFixture, true);
        hitboxIndex = getBody().getFixtureList().indexOf(hitboxFixture, true);

        jumpSensorShape.dispose();
        bodyCollision.dispose();
    }

    public void setAsEnemy() {
        bodyFixtureDef.filter.categoryBits = GameContactListener.FilterBits.ENEMY.getBit();
        bodyFixtureDef.filter.groupIndex = GameContactListener.FilterGroup.ENEMYATTACK.getBit();
        hitboxDef.filter.categoryBits = GameContactListener.FilterBits.ENEMY.getBit();
        hitboxDef.filter.maskBits = (short)(GameContactListener.FilterBits.PLAYER.getBit() +
            GameContactListener.FilterBits.SENSOR.getBit() + GameContactListener.FilterBits.EFFECT.getBit());
        hitboxDef.filter.groupIndex = GameContactListener.FilterGroup.ENEMYATTACK.getBit();
    }

    public void setAsPlayer() {
        bodyFixtureDef.filter.categoryBits = GameContactListener.FilterBits.PLAYER.getBit();
        bodyFixtureDef.filter.groupIndex = GameContactListener.FilterGroup.PLAYERATTACK.getBit();
        getBody().setSleepingAllowed(false);
        hitboxDef.filter.categoryBits = GameContactListener.FilterBits.PLAYER.getBit();
        hitboxDef.filter.maskBits = (short)(GameContactListener.FilterBits.ENEMY.getBit()
            + GameContactListener.FilterBits.SENSOR.getBit() + GameContactListener.FilterBits.EFFECT.getBit());
        hitboxDef.filter.groupIndex = GameContactListener.FilterGroup.PLAYERATTACK.getBit();
    }

    public void setDensity(float density) {
        bodyFixtureDef.density = density;
    }

    public void setMass(float mass) {
        float area;
        if (hitboxRadius <= 0) {
            area = hitboxSize.x * hitboxSize.y;
        } else {
            area = (float) (Math.pow(hitboxRadius, 2) * Math.PI);
        }
        setDensity(mass / area);
    }

    public void setHitboxShape(Vector2 hitboxSize) {
        this.hitboxSize = hitboxSize;
        this.hitboxCenter = new Vector2(0, hitboxSize.y - getHeight() / 2);
    }

    public void setHitboxShapeCircle(float radius, Vector2 offset) {
        this.hitboxCenter = offset;
        this.hitboxRadius = radius;
    }

    public void setHitboxShapeCircle(float radius) {
        this.hitboxRadius = radius;
        this.hitboxCenter = new Vector2(0, radius - (getHeight() / 2));
    }

    public void setHitboxShape(Vector2 hitboxSize, Vector2 hitboxCenter) {
        this.hitboxSize = hitboxSize;
        this.hitboxCenter = hitboxCenter;
    }

    public Vector2 getCenter() {
        return new Vector2( getWidth() / 2 + hitboxCenter.x, getHeight() / 2 + hitboxCenter.y);
    }

    public void setStats(ActorStats stats) {
        this.stats = stats;
    }

    @Override
    public float getFlapReflectForce() {
        if (stats().isSlowed()) return super.getFlapReflectForce() * (1 - stats().getSlowEffect());
        return super.getFlapReflectForce();
    }

    @Override
    public void act(float delta) {
        float timeScale = 1;
        if (stats().isSlowed()) {
            timeScale -= 0.8f * stats().getSlowEffect();
            applyWeightedForce(0, -10 * stats().getSlowEffect());
        }
        if (bufferLand) {
            bufferLand = false;
            land();
        }
        super.act(delta * timeScale);
        stats().update(delta * timeScale);
        if (hitEffectTimer >= 0) hitEffectTimer -= delta * timeScale;
    }

    public Vector2 getHitboxPosition() {
        return ((CircleShape) getBody().getFixtureList().get(getHitboxIndex()).getShape()).getPosition();
    }

    @Override
    public void beginContact(Fixture entityFixture, Fixture contactFixture) {
        if (getBody().getFixtureList().indexOf(entityFixture, true) == getJumpSensorIndex()) {
            groundContact++;
            if (groundContact == 1) bufferLand = true;
        }
//        if (getBody().getFixtureList().indexOf(entityFixture, true) == getHitboxIndex()
//            && contactFixture.getUserData() instanceof Actor) {
//            overlapFixtures.add(contactFixture);
//        }
    }

    @Override
    public void endContact(Fixture entityFixture, Fixture contactFixture) {
        if (getBody().getFixtureList().indexOf(entityFixture, true) == getJumpSensorIndex()) {
            groundContact--;
        }
//        if (getBody().getFixtureList().indexOf(entityFixture, true) == getHitboxIndex()) {
//            overlapFixtures.remove(contactFixture);
//        }
    }

    public boolean isGrounded() {
        return groundContact > 0;
    }

    public void land() { }

    public boolean damage(float attackDamage, Vector2 attackOrigin, float knockback, Fixture entityFixture, boolean stun) {
        if (!stats().isInvulnerable()) {
            stats().setHealth(stats().getHealth() - attackDamage);
            getBody().applyLinearImpulse(getPosition().sub(attackOrigin).setLength(knockback), getCenter(), true);
//            getBody().applyLinearImpulse(getBody().getLinearVelocity().scl(-1), getBody().getPosition(), true);
//            if (attackOrigin.x - getBody().getPosition().x < 0) {
//                getBody().applyLinearImpulse(
//                    new Vector2(knockback, knockback).add(getBody().getLinearVelocity().scl(-2)),
//                    getBody().getPosition(), true
//                );
//            } else {
//                getBody().applyLinearImpulse(
//                    new Vector2(-knockback, knockback).add(getBody().getLinearVelocity().scl(-2)),
//                    getBody().getPosition(), true
//                );
//            }
            startHitVisuals();
            return true;
        }
        return false;
    }

    private void startHitVisuals() {
        this.hitEffectTimer = 0.15f;
    }

    public float getHitEffectTimer() {
        return hitEffectTimer;
    }

    public boolean getHitFlash() {
        return hitEffectTimer > 0;
    }

    public abstract void death();

    public ActorStats stats() {
        return stats;
    }

    public int getJumpSensorIndex() {
        return jumpSensorIndex;
    }

    public int getHitboxIndex() {
        return hitboxIndex;
    }

    public int getRagdollIndex() {
        return ragdollIndex;
    }

}
