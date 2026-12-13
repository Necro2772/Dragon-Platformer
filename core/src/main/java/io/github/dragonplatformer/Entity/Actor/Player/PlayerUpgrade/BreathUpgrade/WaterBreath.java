package io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.BreathUpgrade;

import com.badlogic.gdx.math.Vector2;
import io.github.dragonplatformer.Entity.Actor.Player.Player;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.WaterBubble;
import io.github.dragonplatformer.Entity.EffectManager;

public class WaterBreath extends BreathUpgrade {
    public WaterBreath() {
        super();
        autoFireCD = 0.4f;
    }
    @Override
    protected void useCharged(Player player, EffectManager effectManager, AnimationManager animManager) {
        float scatter = 60f;
        Vector2 targetOffset = new Vector2(player.getTargetPos()).sub(player.getPosition());
        float rotation = targetOffset.angleDeg() + scatter * ((float) Math.random() - 0.5f);
        new WaterBubble(
            getBreathStartPos(player), rotation, 8f, 2f,
            effectManager, animManager, player.getBody().getWorld()
        );
    }

    @Override
    protected void useUncharged(float charge, Player player, EffectManager effectManager, AnimationManager animationManager) {

    }

    @Override
    protected float getChargeCost() {
        return 20;
    }

    @Override
    protected float getRecoil(Player player) {
        return 5f;
    }
}
