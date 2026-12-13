package io.github.dragonplatformer.Entity.Effect;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.graphics.g2d.ParticleEffectPool;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.AnimationKey;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.EffectManager;
import io.github.dragonplatformer.Entity.Entity;
import io.github.dragonplatformer.Utils.Utils;

public abstract class Effect extends Entity<EffectState> {
    private ParticleEffect effect;
    protected ParticleEffectPool destroyEffectPool;
    protected float effectScale = 1;
    private boolean isDisjointFixture = false;
    public Effect(float width, float height, AnimationKey animKey, EffectManager effectManager,
                  AnimationManager animManager, Body body) {
        super(width, height, animManager.getEffectAnims(animKey), animManager.getEffectAnimEvents(animKey),
            effectManager, animManager, body);
    }

    public Effect(float x, float y, float width, float height, AnimationKey animKey, EffectManager effectManager,
                  AnimationManager animManager, World world) {
        super(x, y, width, height, animManager.getEffectAnims(animKey), animManager.getEffectAnimEvents(animKey),
            effectManager, animManager, world);
    }

    @Override
    public void init() {
        super.init();
        setState(EffectState.IDLE);
        if (!isDisjointFixture()) {
            setFloating(true);
            damping().set(0, 0);
        }
        setVisible(false);
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (effect != null) effect.setPosition(getPosition().x, getPosition().y);
        if (!anims.containsKey(getState()) || (getState() == EffectState.DESTROYED && anims.get(getState()).isAnimationFinished(getStateTime()))) {
            destroy();
        } else if (anims.get(getState()).getPlayMode() == Animation.PlayMode.NORMAL
            && anims.get(getState()).isAnimationFinished(getStateTime())) {
            setState(EffectState.DESTROYED);
        }
    }

    public void delayedDestroy() {
        if (getState() != EffectState.DESTROYED) setState(EffectState.DESTROYED);
    }

    @Override
    protected void beginState() {
        super.beginState();
    }

    @Override
    protected void destroy() {
        if (effect != null) effect.allowCompletion();
        if (destroyEffectPool != null) {
            ParticleEffect effect = effectManager.obtainEffect(destroyEffectPool);
            effect.setPosition(getPosition().x, getPosition().y);
            effect.scaleEffect(effectScale);
            effect.reset();
            effect.start();
        }
        super.destroy();
    }

    @Override
    public void setRotation(float rotation) {
        super.setRotation(rotation);
        if (effect != null) Utils.rotateParticleEffect(effect, rotation, effectScale);
    }

    public void scaleEffect(float scale) {
        this.effectScale = scale;
        if (effect != null) effect.scaleEffect(scale);
    }

    public boolean isDisjointFixture() {
        return isDisjointFixture;
    }

    public void setDisjointFixture(boolean disjointFixture) {
        isDisjointFixture = disjointFixture;
        setAutoMove(false);
    }

    protected void setDestroyEffect(ParticleEffectPool effectPool) {
        this.destroyEffectPool = effectPool;
    }

    public ParticleEffect getEffect() {
        return effect;
    }

    public void setEffect(ParticleEffect effect) {
        this.effect = effect;
        this.effect.start();
        this.effect.setPosition(getPosition().x, getPosition().y);
    }
}
