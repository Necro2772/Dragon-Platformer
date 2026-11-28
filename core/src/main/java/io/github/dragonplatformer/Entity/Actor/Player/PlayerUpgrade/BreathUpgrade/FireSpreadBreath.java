package io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.BreathUpgrade;

import com.badlogic.gdx.math.Vector2;
import io.github.dragonplatformer.Entity.Actor.Player.DragonElement;
import io.github.dragonplatformer.Entity.Actor.Player.Player;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.FireBreathProjectile;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.FireStream;
import io.github.dragonplatformer.Entity.EffectManager;

public class FireSpreadBreath extends BreathUpgrade {
    public FireSpreadBreath() {
        super(DragonElement.FIRE, 1);
    }

    @Override
    protected void useCharged(Player player, EffectManager effectManager, AnimationManager animManager) {
        float spreadAngle = 60;
        float spreadDelay = 0.15f;
        int numProjectiles = 5;
        Vector2 startPos = getBreathStartPos(player);
        Vector2 dirVec = new Vector2(player.getTargetPos()).sub(startPos);
        float startAngle = dirVec.angleDeg();
        for (int i = 0; i < numProjectiles; i++) {
            Vector2 spreadVec = new Vector2(dirVec).setAngleDeg(
                startAngle + i * spreadAngle / (numProjectiles - 1) - spreadAngle / 2
            );
            new FireBreathProjectile(
                0.3f, 0, 1, 0.3f, getBreathStartPos(player),
                1.0f, spreadVec.add(startPos), effectManager, animManager, player.getBody().getWorld()
            ).setSpawnDelay(spreadDelay / (numProjectiles - 1) * i);
        }
    }

    @Override
    protected void useUncharged(float charge, Player player, EffectManager effectManager, AnimationManager animationManager) {

    }

    protected float getChargeCost() {
        return 30f;
    }
}
