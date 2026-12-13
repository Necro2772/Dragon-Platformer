package io.github.dragonplatformer.Entity.Actor.Player;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import io.github.dragonplatformer.Entity.AnimationEvent;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Actor.Actor;
import io.github.dragonplatformer.Entity.Actor.Enemy.Enemy;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.AttackEffect;
import io.github.dragonplatformer.Entity.Effect.Loot.Loot;
import io.github.dragonplatformer.Entity.Effect.Loot.LootType;
import io.github.dragonplatformer.Entity.EffectManager;
import io.github.dragonplatformer.GameScreen.GameContactListener;
import io.github.dragonplatformer.GameScreen.GameScreen;
import io.github.dragonplatformer.Utils.Utils;

import java.util.ArrayList;

public class Player extends Actor<PlayerState> {
    public final PlayerInput input = new PlayerInput();
    private final int itemPickupFixtureIndex;
    private final int evadeFixtureIndex;
    private final int nearbyEnemyFixtureIndex;
    private int enemyContact = 0;
    private int evadeContact = 0;
    private final ArrayList<AttackEffect> evadeContactEntities = new ArrayList<>();
    private final ArrayList<Enemy> nearbyEnemies = new ArrayList<>();
    private Enemy enemyContactEntity;
    private ParticleEffect glideEffect;
    private final ParticleEffect cursorEffect;

    public Player(float x, float y, PlayerStats stats, World world, GameScreen screen, EffectManager effectManager, AnimationManager animManager) {
        super(x, y, 2, 2, animManager.getPlayerAnimations(), animManager.getPlayerAnimEvents(),
            world, screen, effectManager, animManager);

        setAsPlayer();
        setHitboxShapeCircle(0.6f);
        setMass(2f);
        setStats(stats);
        setAutoMove(false);
        init();

        FixtureDef itemPickupDef = new FixtureDef();
        itemPickupDef.isSensor = true;
        CircleShape itemPickupShape = new CircleShape();
        itemPickupShape.setRadius(15);
        itemPickupDef.shape = itemPickupShape;
        Fixture itemPickupFixture = getBody().createFixture(itemPickupDef);
        itemPickupFixture.setUserData(this);
        itemPickupFixture.getFilterData().categoryBits = GameContactListener.FilterBits.SENSOR.getBit();
        itemPickupFixture.getFilterData().maskBits = GameContactListener.FilterBits.LOOT.getBit();
        itemPickupFixtureIndex = getBody().getFixtureList().indexOf(itemPickupFixture, true);
        itemPickupShape.dispose();

        FixtureDef evadeDef = new FixtureDef();
        evadeDef.isSensor = true;
        evadeDef.filter.categoryBits = GameContactListener.FilterBits.PLAYER.getBit();
        evadeDef.filter.maskBits = GameContactListener.FilterBits.EFFECT.getBit();
        CircleShape evadeShape = new CircleShape();
        evadeShape.setRadius(2.5f);
        evadeShape.setPosition(getHitboxPosition());
//        PolygonShape evadeShape = new PolygonShape();
//        evadeShape.setAsBox(0.2f, 2.0f);
        evadeDef.shape = evadeShape;
        Fixture evadeFixture = getBody().createFixture(evadeDef);
        evadeFixture.setUserData(this);
        evadeFixtureIndex = getBody().getFixtureList().indexOf(evadeFixture, true);
        evadeShape.dispose();

        FixtureDef nearbyEnemyDef = new FixtureDef();
        nearbyEnemyDef.isSensor = true;
        nearbyEnemyDef.filter.categoryBits = GameContactListener.FilterBits.PLAYER.getBit();
        nearbyEnemyDef.filter.maskBits = GameContactListener.FilterBits.ENEMY.getBit();
        CircleShape nearbyEnemyShape = new CircleShape();
        nearbyEnemyShape.setRadius(20f);
        nearbyEnemyShape.setPosition(getHitboxPosition());
        nearbyEnemyDef.shape = nearbyEnemyShape;
        Fixture nearbyEnemyFixture = getBody().createFixture(nearbyEnemyDef);
        nearbyEnemyFixture.setUserData(this);
        nearbyEnemyFixtureIndex = getBody().getFixtureList().indexOf(nearbyEnemyFixture, true);
        nearbyEnemyShape.dispose();

        state = PlayerState.IDLE;
        cursorEffect = effectManager.obtainChargeFirePlayer();
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        getTargetPos().set(input().getCursor());
//        float cursorRange = 4;
//        Vector2 cursorPosition = new Vector2(getPosition())
//            .add(new Vector2(getTargetPos()).sub(getPosition()).setLength(cursorRange));
        cursorEffect.setPosition(getTargetPos().x, getTargetPos().y);
        //if (stats().isEvading() && evadeContact > 0) input().setEvadeDash(true);
        input().update(delta);
        updatePlayerState(delta);
        updatePlayerMovement(delta);
        if (input().meleeHit) {
            stats().getMeleeUpgrade().hitEffect(this, effectManager, animManager);
            input().resetMeleeHit();
        }

        if (stats().glideLevelChanged) {
            if (glideEffect != null) glideEffect.allowCompletion();
            switch (stats().glideLevel) {
                case 1:
                    glideEffect = effectManager.obtainGlideCharge1();
                    glideEffect.start();
                    break;
                case 2:
                    glideEffect = effectManager.obtainGlideCharge2();
                    glideEffect.start();
                    break;
                case 3:
                    glideEffect = effectManager.obtainGlideCharge3();
                    glideEffect.start();
                    break;
                default:
                    break;
            }
            stats().glideLevelChanged = false;
        }
        if (glideEffect != null && !glideEffect.isComplete()) {
            glideEffect.setPosition(getPosition().x, getPosition().y);
        }

//        if (input().isGliding()) {
//            if (glideEffect == null) {
//                glideEffect = effectManager.obtainGlide();
//                glideEffect.start();
//                for (ParticleEmitter emitter : glideEffect.getEmitters()) {
//                    emitter.setContinuous(true);
//                }
//            }
//            Vector2 pos = getPosition();
//            glideEffect.setPosition(pos.x, pos.y);
//        } else {
//            if (glideEffect != null) {
//                glideEffect.allowCompletion();
//                glideEffect = null;
//            }
//        }
        if (getState() == PlayerState.EVADE && evadeContact > 0) {
            setState(PlayerState.EVADE_UP);
            stats().resetEvadeCD();
            stats().getEvadeUpgrade().use(this, effectManager, animManager);
        }
        stats().getMeleeUpgrade().act(delta, this, effectManager, animManager);
        stats().getBreathUpgrade().act(delta, this, effectManager, animManager);
        stats().getBreathUpgrade2().act(delta, this, effectManager, animManager);
        stats().getEvadeUpgrade().act(delta, this, effectManager, animManager);
    }

    private void updatePlayerState(float delta) {
        if (getState().isNonBlocking() || getCurrentAnim().isAnimationFinished(getStateTime())
            || getState() == PlayerState.JUMP) {
            if (input().getUseMelee()) {
                stats().getMeleeUpgrade().startMelee(this);
                input().resetMelee();
                return;
            }
        }

        // TODO: restrict this to not use breath while using melee attack
        if (input().getUseProjectile()) {
            if (getState() == PlayerState.ATTACK_GLIDE
                || getState() == PlayerState.ATTACK_DIVE
                || getState() == PlayerState.ATTACK_SOAR) {
                if (!stats().getMeleeUpgrade().elementalMeleeUsed) {
                    stats().getMeleeUpgrade().useElementalMelee(this, effectManager, animManager);
                }
            } else if (stats().getBreathUpgrade().currentAutoFireCD <= 0) {
                stats().getBreathUpgrade().use(this, effectManager, animManager);
                input().resetBreathCD();
            }

        }
//        else if (input().getUseProjectile2() && stats().getBreathUpgrade2().currentAutoFireCD <= 0) {
//            stats().getBreathUpgrade2().use(this, effectManager, animManager);
//            input().resetBreathCD();
//        }

        if (getCurrentAnim().isAnimationFinished(getStateTime())) {
             if (getState() == PlayerState.DEATH) {
                death();
                setState(PlayerState.IDLE);
                return;
            } else if (getState().nextState() != null) {
                setState(getState().nextState());
            }
        }

        PlayerState nextState = PlayerState.IDLE;
        if (isGrounded()) {
            if (input().getInputDirection() != 0) nextState = PlayerState.RUN;
            if (input().upMove) nextState = PlayerState.JUMP;
        } else {
            if (input().isGliding()) {
                if (input().upMove) {
                    if (getState() == PlayerState.GLIDE) {
                        nextState = PlayerState.GLIDE_SOAR_TRANSITION;
                    } else if (getState() == PlayerState.DIVE) {
                        nextState = PlayerState.DIVE_GLIDE_TRANSITION;
                    } else {
                        nextState = PlayerState.SOAR;
                    }
                } else {
                    if (getState() == PlayerState.SOAR) {
                        nextState = PlayerState.SOAR_GLIDE_TRANSITION;
                    } else if (getState() == PlayerState.DIVE) {
                        nextState = PlayerState.DIVE_GLIDE_TRANSITION;
                    } else nextState = PlayerState.GLIDE;
                }
            } else {
                if (getState() == PlayerState.DIVE) nextState = PlayerState.DIVE_GLIDE_TRANSITION;
                else nextState = PlayerState.FLY;
                if (input().upMove) {
                    nextState = PlayerState.JUMP;
                }
            }
            if (input.downMove) {
                if (getState() != PlayerState.DIVE) {
                    nextState = PlayerState.GLIDE_DIVE_TRANSITION;
                } else nextState = PlayerState.DIVE;
            }
        }

        if ((input().evade && stats().getEvadeCD() <= 0) || (getState() == PlayerState.EVADE && getStateTime() < stats().evadeStartLag)) {
            nextState = PlayerState.EVADE;
        } else if (getState() == PlayerState.EVADE) {
            if (input().upMove) {
                nextState = PlayerState.SOAR;
            } else if (input().downMove) {
                nextState = PlayerState.DIVE;
            } else {
                nextState = PlayerState.GLIDE;
            }
        }

        if (stats().getHealth() <= 0) {
            nextState = PlayerState.DEATH;
        }

        if (getState().isNonBlocking() && nextState != getState()) setState(nextState);
        else if (getState() == PlayerState.JUMP
            && (nextState == PlayerState.GLIDE_DIVE_TRANSITION || nextState == PlayerState.EVADE)) {
            setState(nextState);
        }

        if (getState() == PlayerState.ATTACK_GLIDE || getState() == PlayerState.ATTACK_DIVE || getState() == PlayerState.ATTACK_SOAR) {
            float angle = getBody().getLinearVelocity().angleDeg();
            if (getSpriteDirection() == 1 && angle > 100 && angle < 260) setSpriteDirection(-1);
            else if (getSpriteDirection() == -1 && (angle < 80 || angle > 280)) setSpriteDirection(1);
            if (angle > 45 && angle < 135) state = PlayerState.ATTACK_SOAR;
            else if (angle > 225 && angle < 315) state = PlayerState.ATTACK_DIVE;
            else state = PlayerState.ATTACK_GLIDE;
        }
    }

    private void updatePlayerMovement(float delta) {
        Vector2 accel = new Vector2(stats().groundAccX, 0);
        Vector2 maxVel = new Vector2(stats().groundVelX, 0);
        Vector2 vel = new Vector2(getBody().getLinearVelocity());
        damping().set(stats().flyDampingX, stats().flyDampingY);
        if (vel.y < 0) damping().y = stats().fallDamping;
        boolean gravityEnabled = true;

        if (input.getInputDirection() != 0 && getSpriteDirection() != input.getInputDirection()
            && (getState().isNonBlocking() || getState() == PlayerState.JUMP)) {
            setSpriteDirection(input.getInputDirection());
        }

        switch (getState()) {
            case DIVE:
            case GLIDE_DIVE_TRANSITION:
            case EVADE_DOWN:
                maxVel.set(stats().diveVelX, stats().diveVelY);
                accel.set(stats().diveAccX, stats().diveAccY);
                damping().y *= 0.6f;
                gravityEnabled = false;
                stats().chargeSoar(delta);
                stats().setGlideCharge(stats().getGlideCharge() + delta);
                if (stats().getGlideCharge() > stats().diveGlideMin) input().setGlide(true);
                break;
            case SOAR:
                if (vel.y < 0) input.setGlide(false);
            case GLIDE_SOAR_TRANSITION:
            case EVADE_UP:
                float scale = (stats().getWindCharge() / 20 + 1);
                maxVel.set(stats().soarVelX * scale, stats().soarVelY * scale);
                accel.set(stats().soarAccX, stats().soarAccY);
//                if (vel.y <= 0) accel.set(stats().diveAccX, stats().soarAccY * 2);
                gravityEnabled = false;
                if (vel.y >= 0) stats().chargeSoar(-delta);
                if (stats().getSoarCharge() <= 0) input().setGlide(false);
                break;
            case GLIDE:
            case DIVE_GLIDE_TRANSITION:
            case SOAR_GLIDE_TRANSITION:
                if (stats().getWindCharge() < 1) stats().setWindCharge(1);
            case EVADE_HORIZONTAL:
            case FLAP:
                maxVel.set(stats().getGlideVel());
                accel.set(stats().glideAccX, stats().glideAccY);
                if (vel.y < 0) damping().y = stats().glideDampingYNeg;
                else damping().y = stats().glideDampingYPos;
                stats().setGlideCharge(stats().getGlideCharge() + delta / 5);
                stats().chargeSoar(delta / 5);

                if (input().getInputDirection() * getBody().getLinearVelocity().x <= 0) {
                    input().setGlide(false);
//                    stats().setGlideCharge(stats().getGlideCharge() - delta * 2);
                }
                break;
            case EVADE:
                maxVel.x = stats().evadeVelX;
                accel.x = stats().evadeAccX;
                damping().set(stats().evadeDamping, stats().evadeDamping);
                gravityEnabled = false;
                break;
            case JUMP:
                maxVel.x = stats().flyVelX;
                accel.x = stats().jumpAccX;
                stats().setGlideCharge(stats().getGlideCharge() - delta);
                break;
            case FLY:
                maxVel.x = stats().flyVelX;
                accel.x = stats().flyAccX;
                stats().setGlideCharge(stats().getGlideCharge() - delta);
                break;
            case ATTACK_GLIDE:
            case ATTACK_SOAR:
            case ATTACK_DIVE:
                damping().set(1, 1);
                if (vel.y < -5) damping().y = 5;
                accel.x = 0;

                int turnDir = 1;
                float turnAngle = input.getInputVector().angleDeg(getBody().getLinearVelocity());
                if (turnAngle > 180) {
                    turnAngle = 360 - turnAngle;
                    turnDir = -1;
                }
                float clampAngle = 30;
                turnAngle = Math.min(turnAngle, clampAngle) / clampAngle;

                applyTurnForce(turnAngle * (stats().glideAttackTurnAcc * Math.max(1, (float) stats().glideLevel) / 3), turnDir);
                //applyWeightedForce(getBody().getLinearVelocity().setLength(stats().glideAttackAcc));
                //gravityEnabled = false;
                break;
            case ATTACK_FORWARD1:
            case ATTACK_FORWARD2:
            case ATTACK_GROUND1:
            case ATTACK_GROUND2:
            case ATTACK_UP:
            case ATTACK_DOWN:
                damping().x = stats().flyDampingX;
                if (vel.y < 0) damping().y = stats().glideDampingYNeg;
                else damping().y = stats().glideDampingYPos;
                accel.x = stats().flyAccX;
                stats().setGlideCharge(stats().getGlideCharge() - delta);
                break;
            case IDLE:
            case RUN:
                stats().setGlideCharge(stats().getGlideCharge() - delta * 2);
                break;
        }

        if (isGrounded() || (input.isGliding() && stats().getGlideCharge() <= 0) || input().getInputVector().isZero()) {
            input().setGlide(false);
        }

        // Input based movement
        applyClampedForce(new Vector2(accel.x * input().getInputDirection(), accel.y),
            new Vector2(maxVel).scl(-1), maxVel);

        // Ground Friction
        if (vel.x != 0 && input().getInputDirection() == 0 && isGrounded()) {
            if (Math.abs(vel.x) >= 1) {
                damping().x = stats().groundDampingX;
            } else {
                getBody().setLinearVelocity(0, vel.y);
            }
        }
        if (!gravityEnabled) applyWeightedForce(0, -getBody().getWorld().getGravity().y);
    }

    @Override
    protected void beginState() {
        Vector2 vel = new Vector2(getBody().getLinearVelocity());
        Vector2 pos = getBody().getPosition();
        input.resetMeleeHit();
        switch(state) {
            case JUMP:
                float jumpForce = stats().jumpImpulseAir;
                if (stats().isAttackBoost()) {
                    stats().setAttackBoost(false);
                    jumpForce *= 1.4f;
                }
                if (input().numJumps == stats().getMaxJumps()) jumpForce = stats().jumpImpulseGround;
                applyTimedImpulse(0, jumpForce - vel.y * 0.8f, 0.3f);
                input().numJumps--;
                stats().resetJumpCD();
                ParticleEffect wingFlapEffect = effectManager.obtainJumpWind();
                wingFlapEffect.setPosition(getPosition().x, getPosition().y);
                wingFlapEffect.reset();
                break;
            case DIVE_GLIDE_TRANSITION:
                applyTimedImpulse(0, stats().glideImpulseY, 0.3f);
            case SOAR_GLIDE_TRANSITION:
                if (stats().getGlideCharge() > stats().glideChargeMin) {
                    float impulseMult = Math.max(0, -vel.y - 10) / 5 + 1;
                    applyWeightedImpulse(input().getInputDirection() * stats().glideImpulseX * impulseMult, 0);
                }
                if (stats().getGlideCharge() > stats().glideChargeMin) input().setGlide(true);
//                stats().setGlideCharge(stats().glideChargeBase);
                break;
            case GLIDE_DIVE_TRANSITION:
                applyWeightedImpulse(0, -stats().diveImpulseY);
                break;
            case GLIDE_SOAR_TRANSITION:
                stats().chargeSoar(-0.1f);
                applyTimedImpulse(0, stats().soarImpulseY, 0.3f);
                break;
            case EVADE:
//                stats().getEvadeUpgrade().flapStart(this, effectManager, animManager);
                break;
            case EVADE_HORIZONTAL:
            case EVADE_UP:
            case EVADE_DOWN:
                //stats().getEvadeUpgrade().use(this, effectManager, animManager);
                break;
            case ATTACK_FORWARD1:
            case ATTACK_FORWARD2:
            case ATTACK_GROUND1:
            case ATTACK_GROUND2:
            case ATTACK_UP:
            case ATTACK_DOWN:
//                stats().setGlideCharge(stats().glideChargeBase);
            case ATTACK_GLIDE:
            case ATTACK_DIVE:
            case ATTACK_SOAR:
                stats().getMeleeUpgrade().use(this, effectManager, animManager);
                break;
        }
    }

    @Override
    protected void endState() {
        if (stats().isEvading()) stats().setEvading(false);
        if (stats().isiFramesActive()) stats().setiFramesActive(false);
        if (getState() == PlayerState.EVADE) {
//            stats().getEvadeUpgrade().flapEnd(this, effectManager, animManager);
        }
    }

    @Override
    protected void onAnimEvent(AnimationEvent animEvent) {
        super.onAnimEvent(animEvent);
        switch (animEvent.event) {
//            case evadestart:
//                break;
//            case evadeend:
//                break;
            case iframestart:
                stats().setiFramesActive(true);
                break;
            case iframeend:
                stats().setiFramesActive(false);
                break;
//            case hitframe:
//                break;
            default:
                System.err.printf("Unknown Player AnimationEvent in state [%s]: %s%n",
                    state.name(), animEvent);
        }
    }

    @Override
    public boolean isGrounded() {
        return super.isGrounded() && getState() != PlayerState.JUMP;
    }

    @Override
    public void land() {
        super.land();
        cancelTimedImpulses((TimedImpulse timedImpulse) -> timedImpulse.impulse.y > 0);
        setState(PlayerState.IDLE);
    }

    @Override
    public void beginContact(Fixture entityFixture, Fixture contactFixture) {
        super.beginContact(entityFixture, contactFixture);
        if (getBody().getFixtureList().indexOf(entityFixture, true) == getJumpSensorIndex()) {
            input().numJumps = stats().getMaxJumps();
        } else if (getBody().getFixtureList().indexOf(entityFixture, true) == getHitboxIndex()) {
//            if (contactFixture.getUserData() instanceof Enemy) {
//                enemyContact++;
//                Enemy e = (Enemy) contactFixture.getUserData();
//                enemyContactEntity = e;
//                if (e.getState() != EnemyState.DEATH && e.stats().getHitTimer() <= 0) {
//                    //damage(1, e.getBody().getPosition(), 5);
//                }
//            } else
                if (contactFixture.getUserData() instanceof Loot) {
                Loot loot = (Loot) contactFixture.getUserData();
                if (!loot.isLooted()) {
                    loot(loot);
                    loot.setLooted();
                }
            }
        } else if (getBody().getFixtureList().indexOf(entityFixture, true) == evadeFixtureIndex) {
            evadeContact++;
            if (contactFixture.getUserData() instanceof AttackEffect
                && !((AttackEffect) contactFixture.getUserData()).isPlayer) {
                evadeContactEntities.add((AttackEffect) contactFixture.getUserData());
            }
        } else if (getBody().getFixtureList().indexOf(entityFixture, true) == itemPickupFixtureIndex) {
            Loot item = (Loot) contactFixture.getUserData();
            item.moveToPlayer(getBody().getPosition());
        } else if (getBody().getFixtureList().indexOf(entityFixture, true) == nearbyEnemyFixtureIndex) {
            if (contactFixture.getUserData() instanceof Enemy) nearbyEnemies.add((Enemy) contactFixture.getUserData());
        }
    }

    public void loot(Loot item) {
        if (item.type == LootType.CRYSTAL) {
            stats().addCrystals(item.value);
        }
    }

    @Override
    public void endContact(Fixture entityFixture, Fixture contactFixture) {
        super.endContact(entityFixture, contactFixture);
        if (getBody().getFixtureList().indexOf(entityFixture, true) == itemPickupFixtureIndex) {
            Loot item = (Loot) contactFixture.getUserData();
            item.stopMove();
        } else if (getBody().getFixtureList().indexOf(entityFixture, true) == getHitboxIndex()) {
            if (contactFixture.getUserData() instanceof Enemy) {
                enemyContact--;
            }
        } else if (getBody().getFixtureList().indexOf(entityFixture, true) == evadeFixtureIndex) {
            evadeContact--;
            if (contactFixture.getUserData() instanceof AttackEffect) {
                if (evadeContactEntities.remove((AttackEffect) contactFixture.getUserData())) {
                    stats().getEvadeUpgrade().use(this, effectManager, animManager);
                }
            }
        } else if (getBody().getFixtureList().indexOf(entityFixture, true) == nearbyEnemyFixtureIndex) {
            if (contactFixture.getUserData() instanceof Enemy) nearbyEnemies.remove((Enemy) contactFixture.getUserData());
        }
    }

    /**
     * Finds the nearest enemy within range. Will not detect enemies more than 20 units away.
     * @param maxRange range (0,20) within which enemies are checked
     * @return nearest enemy in range, or null if none are found
     */
    public Enemy nearestEnemy(float maxRange) {
        float range2 = maxRange * maxRange;
        return nearbyEnemies.stream().filter((enemy) -> getBody().getPosition().dst2(enemy.getPosition()) <= range2).reduce((
            (enemy, enemy2) ->
                getBody().getPosition().dst2(enemy.getPosition()) > getBody().getPosition().dst2(enemy2.getPosition()) ? enemy : enemy2
            )).orElse(null);
    }

    @Override
    public boolean damage(float attackDamage, Vector2 attackOrigin, float knockback, Fixture entityFixture, boolean stun) {
//        if (getBody().getFixtureList().indexOf(entityFixture, true) == evadeFixtureIndex) {
//            if (stats().isEvading()) input().setEvadeDash(true);
//            return false;
//        }
        if (stats().isIntangible()) return false;
        if (super.damage(attackDamage, attackOrigin, knockback, entityFixture, stun)) {
            stats().setInvulnerable(1.5f);
            input().setGlide(false);
            if (getState() == PlayerState.EVADE || getState() == PlayerState.EVADE_UP) {
                stats().setEvading(false);
                setState(PlayerState.FLY);
            }
            evadeContactEntities.clear();
            return true;
        }
        return false;
    }

    public void sweetspotHit(float duration) {
        screen.addGlobalHitStun(duration);
    }

    @Override
    public void death() {
        screen.gameOver();
    }

    @Override
    public void destroy() {
        super.destroy();
        cursorEffect.allowCompletion();
    }

    @Override
    public void debugDraw(Matrix4 projectionMatrix) {
        super.debugDraw(projectionMatrix);
        Utils.drawLine(new Vector2(getPosition()).add(getHitboxPosition()), getTargetPos(), 2, Color.BLUE, projectionMatrix);
        Utils.drawLine(getPosition(), new Vector2(getPosition()).add(getBody().getLinearVelocity()), 2,
            Color.YELLOW, projectionMatrix);
    }

    public PlayerInput input() {
        return input;
    }

    @Override
    public PlayerStats stats() {
        return (PlayerStats) super.stats();
    }

//    public int getEvadeContact() {
//        return evadeContact;
//    }
}
