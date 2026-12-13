package io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.MeleeUpgrade;

import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.math.Vector2;
import io.github.dragonplatformer.Entity.Actor.Player.DragonElement;
import io.github.dragonplatformer.Entity.Actor.Player.Player;
import io.github.dragonplatformer.Entity.Actor.Player.PlayerState;
import io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.PlayerUpgrade;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.StaticAttack.EmptyMelee;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.StaticAttack.GlideAttack;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.StaticAttack.StaticAttack;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.VisualEffect.MeleeElementalVisual;
import io.github.dragonplatformer.Entity.EffectManager;
import io.github.dragonplatformer.Entity.Entity;
import io.github.dragonplatformer.Utils.SweetspotCallback;

import java.util.Arrays;
import java.util.List;

public abstract class MeleeUpgrade extends PlayerUpgrade {
    protected boolean reflect = false;
    protected float hitboxSizeModifier = 1;
    public boolean elementalMeleeUsed = false;
    private StaticAttack currentAttack = null;

    public MeleeUpgrade() {
        super();
    }

    public MeleeUpgrade(DragonElement element, int rarity) {
        super(element, rarity);
    }

    public void startMelee(Player player) {
        //float angle = new Vector2(player.getTargetPos()).sub(player.getPosition()).angleDeg();
        if (player.stats().getGlideAttackCD() > 0) return;
        if (player.input().isGliding()) {
            elementalMeleeUsed = false;
            if (player.input.downMove && !player.isGrounded()) {
                player.setState(PlayerState.ATTACK_DIVE);
            } else if (player.input.upMove) {
                player.setState(PlayerState.ATTACK_SOAR);
            } else {
                player.setState(PlayerState.ATTACK_GLIDE);
            }
            player.stats().resetGlideAttackCD();
        } else {
            if (player.input.getInputDirection() != 0) {
                player.setSpriteDirection(player.input.getInputDirection());
            }
            if (player.input.upMove) {
                player.setState(PlayerState.ATTACK_UP);
            } else if (player.input.downMove && !player.isGrounded()) {
                player.setState(PlayerState.ATTACK_DOWN);
            } else if (player.isGrounded()) {
                if (player.getState() == PlayerState.ATTACK_GROUND1) player.setState(PlayerState.ATTACK_GROUND2);
                else player.setState(PlayerState.ATTACK_GROUND1);
            } else {
                if (player.getState() == PlayerState.ATTACK_FORWARD1) player.setState(PlayerState.ATTACK_FORWARD2);
                else player.setState(PlayerState.ATTACK_FORWARD1);
            }
        }
    }

    public void useElementalMelee(Player player, EffectManager effectManager, AnimationManager animManager) {
        elementalMeleeUsed = true;
        player.input.useProjectileCharge(getElementalMeleeCost(player));
    }

    public abstract float getElementalMeleeCost(Player player);

    @Override
    public void use(Player player, EffectManager effectManager, AnimationManager animManager) {
        List<Entity.PatrolPoint> curve = getMeleeCurve(player);
        if (!curve.isEmpty()) {
            new MeleeElementalVisual(player.getPosition().x, player.getPosition().y, player.getBody().getPosition(),
                player.getBody().getLinearVelocity(), getMeleeCurve(player), getMeleeEffect(effectManager),
                effectManager, animManager, player.getBody().getWorld());
        }
        switch (player.getState()) {
            case ATTACK_GROUND1:
            case ATTACK_FORWARD1:
            case ATTACK_GROUND2:
            case ATTACK_FORWARD2:
                new EmptyMelee(
                    1, 10, 0.1f,
                    3 * hitboxSizeModifier, 1.5f * hitboxSizeModifier,
                    player.getHitboxPosition().add(2f * player.getSpriteDirection(), 0.2f),
                    effectManager, animManager, player.getBody()
                ).setSpawnDelay(0.2f).setReflect(reflect);
                player.applyTimedImpulse(player.stats().attackImpulse * player.getSpriteDirection(), 0, 0.1f);
                player.stats().setAttackBoost(true);
                break;
            case ATTACK_DOWN:
                new EmptyMelee(
                    1, 10, 0.1f,
                    2 * hitboxSizeModifier, 2 * hitboxSizeModifier,
                    player.getHitboxPosition().add(0, -2), effectManager, animManager, player.getBody()
                ).setSpawnDelay(0.2f).setReflect(reflect);
                player.applyTimedImpulse(0, -player.stats().attackImpulse, 0.1f);
                player.stats().setAttackBoost(true);
                break;
            case ATTACK_UP:
                new EmptyMelee(
                    1, 10, 0.1f,
                    2 * hitboxSizeModifier, 2 * hitboxSizeModifier,
                    player.getHitboxPosition().add(0, 2), effectManager, animManager, player.getBody()
                ).setSpawnDelay(0.2f).setReflect(reflect);
                player.applyTimedImpulse(0, player.stats().attackImpulse, 0.1f);
                player.stats().setAttackBoost(true);
                break;
            case ATTACK_GLIDE:
            case ATTACK_DIVE:
            case ATTACK_SOAR:
                currentAttack = new GlideAttack(
                    1, 15, 0.15f,
                    1f,
                    new Vector2(0, 0),
                    player.getBody().getLinearVelocity().angleDeg(),
                    getGlideAttackEffect(effectManager),
                    effectManager, animManager, player
                );
                currentAttack.setSpawnDelay(0.4f).setReflect(reflect);
                player.applyTimedImpulse(
                    new Vector2(player.getBody().getLinearVelocity()).setLength(player.stats().glideAttackImpulse),
                    0.1f
                );
//                attack.addSweetspot(new DefaultSweetspotCallback(effectManager, attack, player));
                break;
        }
    }

    protected void cancelMelee() {
        currentAttack.delayedDestroy();
    }

    public ParticleEffect getMeleeEffect(EffectManager effectManager) {
        return effectManager.obtainNeutralMelee();
    }

    public ParticleEffect getGlideAttackEffect(EffectManager effectManager) {
        return effectManager.obtainGlideAttack();
    }

    public List<Entity.PatrolPoint> getMeleeCurve(Player player) {
        switch (player.getState()) {
            case ATTACK_GROUND1:
            case ATTACK_FORWARD1:
                return Arrays.asList(
                    new Entity.PatrolPoint(0.05f, new Vector2(1f * player.getSpriteDirection(), -1).scl(hitboxSizeModifier)),
                    new Entity.PatrolPoint(0.1f, new Vector2(3.5f * player.getSpriteDirection(), 0).scl(hitboxSizeModifier)),
                    new Entity.PatrolPoint(0.2f, new Vector2(2f * player.getSpriteDirection(), 0.5f).scl(hitboxSizeModifier)),
                    new Entity.PatrolPoint(0.25f, new Vector2(1f * player.getSpriteDirection(), 0f).scl(hitboxSizeModifier))
                );
            case ATTACK_GROUND2:
            case ATTACK_FORWARD2:
                return Arrays.asList(
                    new Entity.PatrolPoint(0.05f, new Vector2(1f * player.getSpriteDirection(), 1f).scl(hitboxSizeModifier)),
                    new Entity.PatrolPoint(0.1f, new Vector2(3.5f * player.getSpriteDirection(), 0f).scl(hitboxSizeModifier)),
                    new Entity.PatrolPoint(0.2f, new Vector2(2f * player.getSpriteDirection(), -1f).scl(hitboxSizeModifier)),
                    new Entity.PatrolPoint(0.25f, new Vector2(1f * player.getSpriteDirection(), -0.5f).scl(hitboxSizeModifier))
                );
            case ATTACK_UP:
                return Arrays.asList(
                    new Entity.PatrolPoint(0.05f, new Vector2(-0.5f * player.getSpriteDirection(), 1).scl(hitboxSizeModifier)),
                    new Entity.PatrolPoint(0.1f, new Vector2(0f * player.getSpriteDirection(), 2f).scl(hitboxSizeModifier)),
                    new Entity.PatrolPoint(0.2f, new Vector2(0.5f * player.getSpriteDirection(), 2.5f).scl(hitboxSizeModifier)),
                    new Entity.PatrolPoint(0.3f, new Vector2(1f * player.getSpriteDirection(), 1f).scl(hitboxSizeModifier))
                );
            case ATTACK_DOWN:
                return Arrays.asList(
                    new Entity.PatrolPoint(0.05f, new Vector2(-0.5f * player.getSpriteDirection(), 1f).scl(hitboxSizeModifier)),
                    new Entity.PatrolPoint(0.1f, new Vector2(0f * player.getSpriteDirection(), -2.5f).scl(hitboxSizeModifier)),
                    new Entity.PatrolPoint(0.2f, new Vector2(0.5f * player.getSpriteDirection(), -3f).scl(hitboxSizeModifier)),
                    new Entity.PatrolPoint(0.3f, new Vector2(1f * player.getSpriteDirection(), 0f).scl(hitboxSizeModifier))
                );
            default: return List.of();
        }
    }

    public void hitEffect(Player player, EffectManager effectManager, AnimationManager animationManager) {
    }

    private static class DefaultSweetspotCallback implements SweetspotCallback {
        private final EffectManager effectManager;
        private final StaticAttack attack;
        private final Player player;

        public DefaultSweetspotCallback(EffectManager effectManager, StaticAttack attack, Player player) {
            this.effectManager = effectManager;
            this.attack = attack;
            this.player = player;
        }
        @Override
        public void onSweetspot() {
            Vector2 pos = attack.getPosition().add(new Vector2(1.75f, 0).setAngleDeg(attack.getRotation()));
            ParticleEffect hitEffect = effectManager.obtainCritHit();
            hitEffect.setPosition(pos.x, pos.y);
            hitEffect.reset();
            hitEffect.start();
            player.sweetspotHit(0.1f);
            player.input().projectileCharge += 1f;
        }
    }
}
