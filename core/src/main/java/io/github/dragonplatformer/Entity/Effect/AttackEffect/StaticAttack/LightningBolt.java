package io.github.dragonplatformer.Entity.Effect.AttackEffect.StaticAttack;

import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.AnimationKey;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.EffectManager;

public class LightningBolt extends StaticAttack {

    private static final float SEGMENT_LENGTH = 1f;

    public LightningBolt(Vector2 headPos, Vector2 tailPos, float damage, float knockback,
                         EffectManager effectManager, AnimationManager animManager, World world) {
        super(headPos.x, headPos.y, damage, knockback, 0.1f, 2f, 2f, AnimationKey.EFFECT_EMPTY, effectManager, animManager, true, world);
        init(2f, new Vector2());
        float length = headPos.dst(tailPos);
        int numSegments = (int) (length / SEGMENT_LENGTH);
        Vector2 segment = new Vector2(headPos).sub(tailPos).scl(1f / numSegments);
        Vector2 currentPos = new Vector2(tailPos);
        while (length > 0) {
            ParticleEffect effect = effectManager.obtainLightningBreath();
            effect.setPosition(currentPos.x, currentPos.y);
            effect.reset();
            effect.start();
            currentPos.add(segment);
            length -= SEGMENT_LENGTH;
        }
    }
}
