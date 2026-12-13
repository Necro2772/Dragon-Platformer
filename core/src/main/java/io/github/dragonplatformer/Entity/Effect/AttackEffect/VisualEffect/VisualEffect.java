package io.github.dragonplatformer.Entity.Effect.AttackEffect.VisualEffect;

import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.AnimationKey;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.AttackEffect;
import io.github.dragonplatformer.Entity.EffectManager;

public abstract class VisualEffect extends AttackEffect {
    ParticleEffect effect;

    public VisualEffect(float x, float y, float lifetime, float rotation, ParticleEffect effect, EffectManager effectManager,
                        AnimationManager animationManager, World world) {
        super(x, y, 0, 0, lifetime, 1, 1, AnimationKey.EFFECT_EMPTY,
            effectManager, animationManager, true, world);
        this.effect = effect;
        setRotation(rotation);
        effect.reset();
        effect.setPosition(getPosition().x, getPosition().y);
        effect.getEmitters().forEach((emitter) -> emitter.getAngle().setLow(rotation));
        effect.start();
    }

    @Override
    public boolean isHitboxFixture(Fixture entityFixture) {
        return false;
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (effect != null) {
            effect.setPosition(getPosition().x, getPosition().y);
            effect.getEmitters().forEach((emitter) -> emitter.getAngle().setLow(getRotationClamped()));
        }
    }

    @Override
    public void destroy() {
        super.destroy();
        if (effect != null) effect.allowCompletion();
    }
}
