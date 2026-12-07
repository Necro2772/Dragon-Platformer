package io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.BreathUpgrade;

import com.badlogic.gdx.math.Vector2;
import io.github.dragonplatformer.Entity.Actor.Player.DragonElement;
import io.github.dragonplatformer.Entity.Actor.Player.Player;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.FireBreathProjectile;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.FireStream;
import io.github.dragonplatformer.Entity.EffectManager;

public class FireBreath extends BreathUpgrade {
    public FireBreath() {
        super(DragonElement.FIRE, 1);
        continuous = true;
    }

    @Override
    protected void useCharged(Player player, EffectManager effectManager, AnimationManager animManager) {
        float spreadAngle = 30;
        Vector2 startPos = getBreathStartPos(player);
        Vector2 dirVec = new Vector2(player.getTargetPos()).sub(startPos);
        float startAngle = dirVec.angleDeg();

        Vector2 spreadVec = new Vector2(dirVec).setAngleDeg(
            startAngle + spreadAngle * (float) Math.random() - spreadAngle / 2
        );
        new FireStream(
            0.1f, 0, 1, 0.6f, getBreathStartPos(player).add(0, 0.2f),
            0.8f, spreadVec.add(startPos), effectManager, animManager, player.getBody().getWorld()
        );
    }

    @Override
    protected float getRecoil(Player player) {
        return 0;
    }

    @Override
    protected void useUncharged(float charge, Player player, EffectManager effectManager, AnimationManager animationManager) {

    }

    protected float getChargeCost() {
        return 1f;
    }
}
