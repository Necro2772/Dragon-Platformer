package io.github.dragonplatformer.Entity.Effect.AttackEffect.StaticAttack;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.Actor.Enemy.Enemy;
import io.github.dragonplatformer.Entity.AnimationKey;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.Projectile;
import io.github.dragonplatformer.Entity.EffectManager;
import io.github.dragonplatformer.Entity.Entity;

import java.util.ArrayList;

public class ChainLightning extends StaticAttack {
    private final ArrayList<Entity<?>> nearbyEntities = new ArrayList<>();
    private final float jumpDst;
    private int jumps;
    public ChainLightning(Vector2 startPos, float jumpDst, int maxJumps, float damage,
                          float knockback, EffectManager effectManager, AnimationManager animManager, World world) {
        super(startPos.x, startPos.y, damage, knockback, 1f, 1f, 1f, AnimationKey.EFFECT_EMPTY, effectManager, animManager, true, world);
        this.jumps = maxJumps;
        this.jumpDst = jumpDst;
        init(jumpDst * maxJumps, new Vector2());
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        this.lifetime = 0;
    }

    @Override
    public void beginContact(Fixture entityFixture, Fixture contactFixture) {
        if (contactFixture.getUserData() instanceof Enemy) {
            nearbyEntities.add((Enemy) contactFixture.getUserData());
        } else if (contactFixture.getUserData() instanceof Projectile) {
            nearbyEntities.add((Projectile) contactFixture.getUserData());
        }
    }

    @Override
    public void endContact(Fixture entityFixture, Fixture contactFixture) {
    }

    @Override
    public void destroy() {
        ArrayList<Entity<?>> targets = new ArrayList<>();
        Vector2 boltPos = new Vector2().set(getPosition());
        float range2 = jumpDst * jumpDst;
        while (jumps > 0 && !nearbyEntities.isEmpty()) {
            Entity<?> nearestEntity = nearbyEntities.stream().reduce((
                (entity, entity2) ->
                    boltPos.dst2(entity.getPosition()) <= boltPos.dst2(entity2.getPosition()) ? entity : entity2
            )).orElse(null);
            if (boltPos.dst2(nearestEntity.getBody().getPosition()) <= range2) {
                targets.add(nearestEntity);
                nearbyEntities.remove(nearestEntity);
                boltPos.set(nearestEntity.getBody().getPosition());
                jumps--;
                continue;
            }
            break;
        }
        Vector2 nextTarget = new Vector2().set(getPosition());
        if (targets.isEmpty()) {
            boltPos.set(nextTarget);
            nextTarget.add(new Vector2(jumpDst, 0).setAngleDeg((float) (Math.random() * 360)));
            new LightningBolt(
                nextTarget, boltPos, getDamage(), getKnockback(), effectManager, animManager, getBody().getWorld()
            );
        }
        while (!targets.isEmpty()) {
            boltPos.set(nextTarget);
            nextTarget = targets.remove(0).getPosition();
            new LightningBolt(
                nextTarget, boltPos, getDamage(), getKnockback(), effectManager, animManager, getBody().getWorld()
            );
        }
        super.destroy();
    }
}
