package io.github.dragonplatformer.Entity.Effect.Portal;

import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.physics.box2d.*;
import io.github.dragonplatformer.Entity.AnimationKey;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Actor.Player.Player;
import io.github.dragonplatformer.Entity.Effect.Effect;
import io.github.dragonplatformer.Entity.EffectManager;
import io.github.dragonplatformer.GameScreen.GameContactListener;
import io.github.dragonplatformer.GameScreen.GameScreen;

public class Portal extends Effect {
    public final String destination;
    public final GameScreen screen;
    private ParticleEffect effect;
    private boolean active = false;

    public Portal(float x, float y, float width, float height, EffectManager effectManager,
                  AnimationManager animManager, World world, String destination, GameScreen screen) {
        super(x, y, width, height, AnimationKey.EFFECT_EMPTY, effectManager, animManager, world);
        getBody().setType(BodyDef.BodyType.StaticBody);
        this.destination = destination;
        this.screen = screen;

        PolygonShape collisionRec = new PolygonShape();
        collisionRec.setAsBox(width / 2f, height / 2f);
        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = collisionRec;
        fixtureDef.isSensor = true;
        Fixture fixture = getBody().createFixture(fixtureDef);
        fixture.getFilterData().categoryBits = GameContactListener.FilterBits.SENSOR.getBit();
        fixture.setUserData(this);
        collisionRec.dispose();
        init();

    }

    public void setActive(boolean active) {
        if (this.active == active) return;
        this.active = active;
        if (active) {
            effect = effectManager.obtainPortal();
            effect.setPosition(getPosition().x, getPosition().y);
        } else {
            effect.allowCompletion();
            effect = null;
        }
    }

    public boolean isActive() {
        return active;
    }

    @Override
    public void act(float delta) {
        if (effect != null) {
            effect.setPosition(getPosition().x, getPosition().y);
        }
    }

    @Override
    public void beginContact(Fixture entityFixture, Fixture contactFixture) {
        if (!isActive()) return;
        if (contactFixture.getBody().getUserData() instanceof Player) {
            screen.changeLevel(destination);
        }
    }

    @Override
    public void endContact(Fixture entityFixture, Fixture contactFixture) {

    }

    @Override
    public void destroy() {
        super.destroy();
        if (effect != null) {
            effect.allowCompletion();
        }
    }
}
