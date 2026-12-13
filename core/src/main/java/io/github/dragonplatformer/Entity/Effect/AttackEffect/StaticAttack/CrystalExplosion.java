package io.github.dragonplatformer.Entity.Effect.AttackEffect.StaticAttack;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.AnimationKey;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.EffectManager;

public class CrystalExplosion extends StaticAttack {
    public CrystalExplosion(Vector2 position, float damage, float knockback, float lifetime, float radius,
                            EffectManager effectManager, AnimationManager animManager, World world) {
        super(position.x, position.y, damage, knockback, lifetime, radius, radius, AnimationKey.EFFECT_EMPTY, effectManager, animManager, true, world);
        init(radius, new Vector2());
    }
}
