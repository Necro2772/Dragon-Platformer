package io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile;

import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.graphics.g2d.ParticleEmitter;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import io.github.dragonplatformer.Entity.AnimationKey;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Actor.Actor;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.AttackEffect;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.StaticAttack.StaticAttack;
import io.github.dragonplatformer.Entity.EffectManager;
import io.github.dragonplatformer.Entity.MovementType;
import io.github.dragonplatformer.GameScreen.GameContactListener;
import io.github.dragonplatformer.Utils.Utils;

public abstract class Projectile extends AttackEffect {
    private float health;
    private final FixtureDef bodyFixtureDef = new FixtureDef();
    private final FixtureDef damageFixtureDef = new FixtureDef();
    private Shape bodyFixtureShape;
    private boolean reflectOnStatic = false;
    private boolean destroyOnStatic = true;
    private float restitution;
    private boolean destroyOnEnemy = true;
    private boolean hitProjectile = true;
    private final boolean isPlayer;
    protected final ParticleEffect effect;
    private float effectScale = 1;
    private int hitboxFixtureIndex = -1;
    public float mass = 1;

    public Projectile(float damage, float knockback, float health, float lifetime, float x, float y,
                      float radius, ParticleEffect effect, AnimationKey animKey, EffectManager effectManager,
                      AnimationManager animManager, boolean isPlayer, World world) {
        this(damage, knockback, health, lifetime, x, y, radius, radius, effect, animKey, effectManager, animManager, isPlayer, world);
        setCollisionAsCircle(radius, new Vector2());
    }

    public Projectile(float damage, float knockback, float health, float lifetime, float x, float y,
                      float width, float height, ParticleEffect effect, AnimationKey animKey, EffectManager effectManager,
                      AnimationManager animManager, boolean isPlayer, World world) {
        super(damage, knockback, lifetime, x, y, width, height, animKey, effectManager, animManager, world);
        this.health = health;
        this.isPlayer = isPlayer;
        bodyFixtureShape = new PolygonShape();
        ((PolygonShape) bodyFixtureShape).setAsBox(getWidth() / 2f, getHeight() / 2f, new Vector2(), 0);

        this.effect = effect;
        this.effect.start();
        this.effect.setPosition(getPosition().x, getPosition().y);
    }

    @Override
    public void init() {
        super.init();
        if (getTargetPos().x < spawnPos().x) {
            setSpriteDirection(-1);
            if (bodyFixtureShape instanceof CircleShape) {
                ((CircleShape) bodyFixtureShape).setPosition(((CircleShape) bodyFixtureShape).getPosition().scl(-1, 1));
            }
        } else {
            setSpriteDirection(1);
        }

        bodyFixtureDef.shape = bodyFixtureShape;
        bodyFixtureDef.filter.categoryBits = GameContactListener.FilterBits.EFFECT.getBit();
        if (isPlayer) {
            bodyFixtureDef.filter.maskBits = (short) (GameContactListener.FilterBits.EFFECT.getBit()
                + GameContactListener.FilterBits.ENEMY.getBit());
            bodyFixtureDef.filter.groupIndex = GameContactListener.FilterGroup.PLAYERATTACK.getBit();
        } else {
            bodyFixtureDef.filter.maskBits = (short) (GameContactListener.FilterBits.EFFECT.getBit()
                + GameContactListener.FilterBits.PLAYER.getBit());
            bodyFixtureDef.filter.groupIndex = GameContactListener.FilterGroup.ENEMYATTACK.getBit();
        }
        if (friendlyFire) {
            bodyFixtureDef.filter.maskBits = (short) (
                GameContactListener.FilterBits.EFFECT.getBit()
                + GameContactListener.FilterBits.PLAYER.getBit()
                + GameContactListener.FilterBits.ENEMY.getBit()
            );
            bodyFixtureDef.filter.groupIndex = 0;
        }

        if (reflectOnStatic || destroyOnStatic) {
            bodyFixtureDef.filter.maskBits += GameContactListener.FilterBits.STATIC.getBit();
            if (reflectOnStatic) {
                bodyFixtureDef.restitution = restitution;
            }
        }
        bodyFixtureDef.friction = 0;

        bodyFixtureDef.isSensor = destroyOnStatic;
//        if (damageFixtureDef != null) {
//            damageFixtureDef.shape = bodyFixtureShape;
//            Fixture damageFixture = getBody().createFixture(damageFixtureDef);
//            damageFixture.setUserData(this);
//        }
        Fixture fixture = getBody().createFixture(bodyFixtureDef);
        hitboxFixtureIndex = getBody().getFixtureList().indexOf(fixture, true);
        fixture.setUserData(this);
        bodyFixtureShape.dispose();
    }

    public void setMass(float mass) {
//        MassData massData = new MassData();
//        massData.mass = mass;
//        getBody().setMassData(massData);
        this.mass = mass;
    }

    @Override
    public void enableFriendlyFire() {
        super.enableFriendlyFire();
        if (hitboxFixtureIndex != -1) {
            Filter hitboxFilter = getBody().getFixtureList().get(hitboxFixtureIndex).getFilterData();
            hitboxFilter.maskBits = (short) (
                GameContactListener.FilterBits.EFFECT.getBit()
                    + GameContactListener.FilterBits.PLAYER.getBit()
                    + GameContactListener.FilterBits.ENEMY.getBit()
            );
            hitboxFilter.groupIndex = 0;
            getBody().getFixtureList().get(hitboxFixtureIndex).setFilterData(hitboxFilter);
        }
    }

    @Override
    public boolean isHitboxFixture(Fixture entityFixture) {
        return getBody().getFixtureList().indexOf(entityFixture, true) == hitboxFixtureIndex;
    }

    public void setCollisionAsCircle(float radius, Vector2 center) {
        bodyFixtureShape.dispose();
        bodyFixtureShape = new CircleShape();
        bodyFixtureShape.setRadius(radius);
        ((CircleShape) bodyFixtureShape).setPosition(center);
    }

    public void setReflectOnStatic() {
        this.destroyOnStatic = false;
        this.reflectOnStatic = true;
        this.restitution = 1;
    }

    public void setReflectOnStatic(float restitution) {
        this.destroyOnStatic = false;
        this.reflectOnStatic = true;
        this.restitution = restitution;
    }

    public void setPassThroughStatic() {
        this.destroyOnStatic = false;
        this.reflectOnStatic = false;
    }

    public void setPassThroughEnemies() {
        destroyOnEnemy = false;
    }

    public void setPassThroughProjectiles() {
        hitProjectile = false;
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        effect.setPosition(getPosition().x, getPosition().y);
        if (health <= 0) delayedDestroy();
        if (!enabled) setVelFromSpeed(0);
    }

    @Override
    public void destroy() {
        effect.allowCompletion();
        super.destroy();
    }

    @Override
    public boolean hit(Fixture contactFixture) {
        boolean result = super.hit(contactFixture);
        if (contactFixture.getUserData() instanceof Actor) {
            if (result && destroyOnEnemy) this.health = 0;
        } else if (contactFixture.getUserData() instanceof Projectile) {
            Projectile collideProjectile = (Projectile) contactFixture.getUserData();
            if (!hitProjectile || !collideProjectile.hitProjectile) return false;
            float damage = collideProjectile.health;
            collideProjectile.health -= this.health;
            this.health -= damage;
            return true;
        } else if (contactFixture.getUserData() instanceof StaticAttack) {
            StaticAttack collideAttack = (StaticAttack) contactFixture.getUserData();
            if (collideAttack.getReflect()) reflect();
            else this.health -= collideAttack.getDamage() * 1.5f;
            return collideAttack.getDamage() > 0;
        } else {
            if (destroyOnStatic) this.health = 0;
            return true;
        }
        return result;
    }

    public void reflect() {
        applyWeightedImpulse(new Vector2(getBody().getLinearVelocity()).scl(-2));
        if (getMovementType() == MovementType.LINE) {
            Vector2 target = new Vector2(getTargetPos());
            setTargetPos(new Vector2(spawnPos()));
            spawnPos().set(target);
        }

        for (Fixture fixture : getBody().getFixtureList()) {
            Filter filter = fixture.getFilterData();
            if (filter.groupIndex == GameContactListener.FilterGroup.ENEMYATTACK.getBit()) {
                filter.groupIndex = GameContactListener.FilterGroup.PLAYERATTACK.getBit();
            }
            if ((filter.maskBits & GameContactListener.FilterBits.PLAYER.getBit())
                == GameContactListener.FilterBits.PLAYER.getBit()) {
                filter.maskBits -= GameContactListener.FilterBits.PLAYER.getBit();
                filter.maskBits += GameContactListener.FilterBits.ENEMY.getBit();
            }
            fixture.setFilterData(filter);
        }
    }

    @Override
    public void setRotation(float rotation) {
        super.setRotation(rotation);
        Utils.rotateParticleEffect(effect, rotation, effectScale);
    }

    public void scaleEffect(float scale) {
        this.effectScale = scale;
        effect.scaleEffect(scale);
    }

    public void setHealth(float health) {
        this.health = health;
    }

    public float getHealth() {
        return health;
    }

    public boolean getIsPlayer() {
        return isPlayer;
    }
}
