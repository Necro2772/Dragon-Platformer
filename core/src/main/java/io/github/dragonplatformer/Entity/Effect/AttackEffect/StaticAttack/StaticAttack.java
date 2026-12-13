package io.github.dragonplatformer.Entity.Effect.AttackEffect.StaticAttack;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import io.github.dragonplatformer.Entity.Actor.Actor;
import io.github.dragonplatformer.Entity.AnimationKey;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Actor.Player.Player;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.AttackEffect;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.VisualEffect.MeleeHitVisual;
import io.github.dragonplatformer.Entity.EffectManager;
import io.github.dragonplatformer.GameScreen.GameContactListener;
import io.github.dragonplatformer.Utils.Utils;

import java.util.ArrayList;

public abstract class StaticAttack extends AttackEffect {
    final AnimationManager animManager;
    private final ArrayList<Fixture> hitboxFixtures = new ArrayList<>();

    private boolean reflectProjectiles = false;

    /** Creates a new attack hitbox attached to the given body. Does not create the fixture until init() is called.
     *
     * @param damage damage dealt by the hitbox.
     * @param knockback knockback on anyone hit by the hixbox.
     * @param width width of the sprite in world units.
     * @param height height of the sprite in world units.
     * @param animKey animation key from AnimationManager.
     * @param body body to attach the hitbox fixture to.
     */
    public StaticAttack(float damage, float knockback, float lifetime, float width, float height, AnimationKey animKey,
                        EffectManager effectManager, AnimationManager animManager, Body body) {
        super(damage, knockback, lifetime, width, height, animKey, effectManager, animManager, body);
        setDisjointFixture(true);
        this.animManager = animManager;
    }

    /** Creates a new attack hitbox with its own body. Does not create the fixture until init() is called.
     *
     * @param x global x position in world units.
     * @param y global y position in world units.
     * @param damage damage dealt by the hitbox.
     * @param knockback knockback on anyone hit by the hixbox.
     * @param width width of the sprite in world units.
     * @param height height of the sprite in world units.
     * @param animKey animation key from AnimationManager.
     * @param isPlayer true if this should hit enemies, false if it should hit the player.
     * @param world Box2D world to create the body in.
     */
    public StaticAttack(float x, float y, float damage, float knockback, float lifetime, float width, float height, AnimationKey animKey,
                        EffectManager effectManager, AnimationManager animManager, boolean isPlayer, World world) {
        super(x, y, damage, knockback, lifetime, width, height, animKey, effectManager, animManager, isPlayer, world);
        this.animManager = animManager;
    }

    /** Initializes the fixture using a rectangle with the given width and height.
     *
     * @param width width in world units.
     * @param height height in world units.
     * @param offset center of the rectangle relative to its body in world units.
     */
    public void init(float width, float height, Vector2 offset) {
        PolygonShape fixtureShape = new PolygonShape();
        fixtureShape.setAsBox(width / 2f, height / 2f, offset, (float) Math.toRadians(getRotation()));
        init(fixtureShape, offset);
        fixtureShape.dispose();
    }

    /** Initializes the fixture using a circle with the given radius and center.
     *
     * @param radius radius of the fixture in world units.
     * @param offset center of the circle relative to its body in world units.
     */
    public void init(float radius, Vector2 offset) {
        CircleShape attackFixtureShape = new CircleShape();
        attackFixtureShape.setRadius(radius);
        attackFixtureShape.setPosition(offset);
        init(attackFixtureShape, offset);
        attackFixtureShape.dispose();
    }

    /** Initializes the fixture using the given shape. Remember to destroy the shape, it is not needed after use.
     *
     * @param shape fixture shape for the attack hitbox.
     * @param offset center of the shape relative to its body in world units.
     */
    private void init(Shape shape, Vector2 offset) {
        super.init();
        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.isSensor = true;
        fixtureDef.shape = shape;
        Filter filter = new Filter();
        filter.categoryBits = GameContactListener.FilterBits.EFFECT.getBit();
        if (friendlyFire) {
            filter.maskBits = (short)(GameContactListener.FilterBits.EFFECT.getBit()
                + GameContactListener.FilterBits.ENEMY.getBit()
                + GameContactListener.FilterBits.PLAYER.getBit());
        } else if (isPlayer) {
            filter.maskBits = (short)(GameContactListener.FilterBits.EFFECT.getBit()
                //+ GameContactListener.FilterBits.STATIC.getBit()
                + GameContactListener.FilterBits.ENEMY.getBit());
            filter.groupIndex = GameContactListener.FilterGroup.PLAYERATTACK.getBit();
        } else {
            filter.maskBits = (short)(GameContactListener.FilterBits.EFFECT.getBit()
                //+ GameContactListener.FilterBits.STATIC.getBit()
                + GameContactListener.FilterBits.PLAYER.getBit());
            filter.groupIndex = GameContactListener.FilterGroup.ENEMYATTACK.getBit();
        }
        Fixture attackFixture = getBody().createFixture(fixtureDef);
        attackFixture.setFilterData(filter);
        attackFixture.setUserData(this);
        hitboxFixtures.add(attackFixture);

        setPositionOffset(offset);
    }

    protected void addHitboxFixture(float width, float height, Vector2 pos, float angle) {
        Vector2 offset = new Vector2(pos).sub(getPosition());
        PolygonShape fixtureShape = new PolygonShape();
        fixtureShape.setAsBox(width / 2f, height / 2f, offset, (float) Math.toRadians(angle));
        addHitboxFixture(fixtureShape);
        fixtureShape.dispose();
    }

    protected void addHitboxFixture(float radius, Vector2 pos) {
        Vector2 offset = new Vector2(pos).sub(getPosition());
        CircleShape attackFixtureShape = new CircleShape();
        attackFixtureShape.setRadius(radius);
        attackFixtureShape.setPosition(offset);
        addHitboxFixture(attackFixtureShape);
        attackFixtureShape.dispose();
    }

    private void addHitboxFixture(Shape shape) {
        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.isSensor = true;
        fixtureDef.shape = shape;
        Filter filter = new Filter();
        filter.categoryBits = GameContactListener.FilterBits.EFFECT.getBit();
        if (friendlyFire) {
            filter.maskBits = (short)(GameContactListener.FilterBits.EFFECT.getBit()
                + GameContactListener.FilterBits.ENEMY.getBit()
                + GameContactListener.FilterBits.PLAYER.getBit());
        } else if (isPlayer) {
            filter.maskBits = (short)(GameContactListener.FilterBits.EFFECT.getBit()
                + GameContactListener.FilterBits.ENEMY.getBit());
            filter.groupIndex = GameContactListener.FilterGroup.PLAYERATTACK.getBit();
        } else {
            filter.maskBits = (short)(GameContactListener.FilterBits.EFFECT.getBit()
                + GameContactListener.FilterBits.PLAYER.getBit());
            filter.groupIndex = GameContactListener.FilterGroup.ENEMYATTACK.getBit();
        }
        Fixture attackFixture = getBody().createFixture(fixtureDef);
        attackFixture.setFilterData(filter);
        attackFixture.setUserData(this);
        hitboxFixtures.add(attackFixture);
    }

    @Override
    public boolean isHitboxFixture(Fixture entityFixture) {
        return hitboxFixtures.contains(entityFixture);
    }

    public ArrayList<Fixture> getHitboxFixtures() {
        return hitboxFixtures;
    }

    @Override
    public void destroy() {
        if (isDestroyed()) return;
        if (!isDisjointFixture()) super.destroy();
        else {
            if (getEffect() != null) getEffect().allowCompletion();
            if (destroyEffectPool != null) {
                ParticleEffect effect = effectManager.obtainEffect(destroyEffectPool);
                effect.setPosition(getPosition().x, getPosition().y);
                effect.scaleEffect(effectScale);
                effect.reset();
                effect.start();
            }
            setDestroyed();
            for (Fixture f : hitboxFixtures) {
                getBody().destroyFixture(f);
            }
        }
    }

    @Override
    public boolean hit(Fixture contactFixture) {
        boolean result = super.hit(contactFixture);
        if (result) {
            if (contactFixture.getUserData() instanceof Actor<?>) {
                new MeleeHitVisual(
                    getBody().getPosition().x + getPositionOffset().x,
                    getBody().getPosition().y + getPositionOffset().y,
                    new Vector2(contactFixture.getBody().getPosition()).sub(getBody().getPosition()).angleDeg(),
                    effectManager, animManager, getBody().getWorld()
                );
            }
            if (getBody().getUserData() instanceof Player) {
                Player player = ((Player) getBody().getUserData());
                player.input().incrementMeleeHit();
            }
        }
        return result;
    }

    @Override
    public StaticAttack setSpawnDelay(float spawnDelay) {
        super.setSpawnDelay(spawnDelay);
        return this;
    }

    public StaticAttack setReflect(boolean reflect) {
        reflectProjectiles = reflect;
        return this;
    }

    public boolean getReflect() {
        return reflectProjectiles;
    }

    public float getLifetime() {
        return lifetime;
    }

    @Override
    public void draw(SpriteBatch batch, float delta) {
        if (enabled) super.draw(batch, delta);
    }

    @Override
    public void debugDraw(Matrix4 projectionMatrix) {
        super.debugDraw(projectionMatrix);
        if (!enabled) {
            Utils.drawLine(getPosition().sub(1, 1), getPosition().add(1, 1), 1, Color.RED, projectionMatrix);
        } else {
            Utils.drawLine(getPosition().sub(1, 1), getPosition().add(1, 1), 1, Color.GREEN, projectionMatrix);
        }
    }
}
