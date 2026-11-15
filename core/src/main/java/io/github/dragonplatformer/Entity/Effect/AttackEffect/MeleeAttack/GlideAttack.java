package io.github.dragonplatformer.Entity.Effect.AttackEffect.MeleeAttack;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import io.github.dragonplatformer.Entity.Actor.Actor;
import io.github.dragonplatformer.Entity.Actor.Enemy.Enemy;
import io.github.dragonplatformer.Entity.Actor.Player.Player;
import io.github.dragonplatformer.Entity.AnimationKey;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.EffectManager;
import io.github.dragonplatformer.Screen.GameContactListener;
import io.github.dragonplatformer.Utils.SweetspotCallback;
import io.github.dragonplatformer.Utils.Utils;

import javax.security.auth.callback.Callback;
import java.util.ArrayList;

public class GlideAttack extends MeleeAttack {
    private final ParticleEffect glideAttackEffect;
    private final Player player;
    public final int sweetspotIndex;
    private final ArrayList<Enemy> sweetspotEnemies = new ArrayList<>();
    private final float maxDuration;
    private SweetspotCallback sweetspotCallback;

    public GlideAttack(float damage, float knockback, float duration, float radius, Vector2 offset, float rotation,
                       ParticleEffect effect, EffectManager effectManager, AnimationManager animManager, Player player) {
        super(player.getBody().getPosition().x + offset.x, player.getBody().getPosition().y + offset.y, damage,
            knockback, duration, 1, 1, AnimationKey.EFFECT_CLAWSWIPE, effectManager,
            animManager, true, player.getBody().getWorld());
        init(radius, offset);
        FixtureDef sweetspotFixtureDef = new FixtureDef();
        CircleShape sweetspotShape = new CircleShape();
        sweetspotShape.setPosition(new Vector2(0.8f, 0));
        sweetspotShape.setRadius(0.3f);
        sweetspotFixtureDef.shape = sweetspotShape;
        sweetspotFixtureDef.isSensor = true;
        sweetspotFixtureDef.filter.maskBits = GameContactListener.FilterBits.ENEMY.getBit();
        sweetspotFixtureDef.filter.categoryBits = GameContactListener.FilterBits.SENSOR.getBit();
        sweetspotFixtureDef.filter.groupIndex = GameContactListener.FilterGroup.PLAYERATTACK.getBit();
        Fixture sweetspotFixture = getBody().createFixture(sweetspotFixtureDef);
        sweetspotShape.dispose();
        sweetspotFixture.setUserData(this);
        sweetspotIndex = getBody().getFixtureList().indexOf(sweetspotFixture, true);

        this.player = player;
        getBody().setType(BodyDef.BodyType.KinematicBody);

        glideAttackEffect = effect;

        glideAttackEffect.start();
        glideAttackEffect.setPosition(getPosition().x, getPosition().y);
        glideAttackEffect.getEmitters().forEach((emmiter) ->
                emmiter.getAngle().setLow(rotation)
        );
        maxDuration = duration;
    }

    public void addSweetspot(SweetspotCallback sweetspotCallback) {
        this.sweetspotCallback = sweetspotCallback;
    }

    public Vector2 getSweetspotCenter() {
        return getPosition().add(new Vector2(1.75f, 0).setAngleDeg(getRotation()));
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        Body playerBody = player.getBody();
        float rot = playerBody.getLinearVelocity().angleDeg();
        setRotation(rot);
        glideAttackEffect.getEmitters().forEach((emmiter) ->
            emmiter.getAngle().setLow(rot));
        glideAttackEffect.setPosition(getSweetspotCenter().x + getBody().getLinearVelocity().x / 5, getSweetspotCenter().y + getBody().getLinearVelocity().y / 5);
        if (getLifetime() <= 0.1f) glideAttackEffect.allowCompletion();
        getBody().setTransform(playerBody.getPosition().add(player.getHitboxPosition()), playerBody.getLinearVelocity().angleRad());
    }

    @Override
    public boolean isSweetspot(Actor<?> hitActor) {
        return hitActor instanceof Enemy && sweetspotEnemies.contains((Enemy) hitActor)
            && getLifetime() < maxDuration;
    }

    @Override
    public boolean hit(Fixture contactFixture) {
        boolean result = super.hit(contactFixture);
        if (result) {
            System.out.printf("Hit %s%n", contactFixture.getUserData());
        }
        return super.hit(contactFixture);
    }

    @Override
    public void sweetspotHitEffect() {
        if (sweetspotCallback != null) sweetspotCallback.onSweetspot();
    }

    @Override
    public float getSweetspotDamage() {
        return getDamage() * 2f;
    }

    @Override
    public void beginContact(Fixture entityFixture, Fixture contactFixture) {
        super.beginContact(entityFixture, contactFixture);
        if (getBody().getFixtureList().indexOf(entityFixture, true) == sweetspotIndex) {
            if (contactFixture.getUserData() instanceof Enemy) {
                sweetspotEnemies.add((Enemy) contactFixture.getUserData());
            }
        }
    }

    @Override
    public void endContact(Fixture entityFixture, Fixture contactFixture) {
        super.endContact(entityFixture, contactFixture);
        if (getBody().getFixtureList().indexOf(entityFixture, true) == sweetspotIndex) {
            if (contactFixture.getUserData() instanceof Enemy) {
                sweetspotEnemies.remove((Enemy) contactFixture.getUserData());
            }
        }
    }

    @Override
    public void debugDraw(Matrix4 projectionMatrix) {
        super.debugDraw(projectionMatrix);
        Utils.drawLine(getBody().getPosition(), getPosition(), 5, Color.WHITE, projectionMatrix);
    }

    @Override
    public void destroy() {
        glideAttackEffect.allowCompletion();
        super.destroy();
    }
}
