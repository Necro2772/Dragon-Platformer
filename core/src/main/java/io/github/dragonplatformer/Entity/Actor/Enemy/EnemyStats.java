package io.github.dragonplatformer.Entity.Actor.Enemy;

import com.badlogic.gdx.math.Vector2;
import io.github.dragonplatformer.Entity.Actor.ActorStats;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.AttackEffect;

import java.util.ArrayList;
import java.util.List;

public class EnemyStats extends ActorStats {
    private float hitTimer = 0;
    private float attackCurrentCD;
    private float attackCD;
    private float attackMinStunDelay;
    private float projectileSpd;
    private boolean playerSighted;
    private boolean playerInRange;
    private Vector2 playerPos;
    private Vector2 playerVel;
    private float aggroRange;
    private boolean stunOnHit;
    private int crystalLoot;
    private int comboCount;
    private float disperseForce;
    public final List<AttackEffect> activeAttackEffects;
    private float minDst;
    private float maxDst;

    // Movement stats
    protected float walkSpeed = 3;
    protected float runSpeed = 5;
    protected float acceleration = 30;
    protected float flyDampingX = 30;
    protected float flyDampingY = 40;

    protected EnemyStats() {
        super();
        activeAttackEffects = new ArrayList<>();
        setAttackCD(0);
        setProjectileSpd(0);
        setPlayerSighted(false);
        setPlayerPos(new Vector2(0, 0));
        setPlayerVel(new Vector2(0, 0));
        setAggroRange(0);
        setStunOnHit(true);
        setCrystalLoot(0);
        resetComboCount();
        setDisperseForce(40);
        setMinDst(6);
        setMaxDst(10);
        attackMinStunDelay = 0f;
    }

    public void update(float delta) {
        super.update(delta);
        if (hitTimer > 0) hitTimer -= delta;
        if (hitTimer <= 0 && attackCurrentCD > 0) attackCurrentCD -= delta;
    }

    public void setAttackMinStunDelay(float attackMinStunDelay) {
        this.attackMinStunDelay = attackMinStunDelay;
    }

    public void resetAttackCD() {
        setAttackCurrentCD(getAttackCD());
    }

    public boolean getAttackOffCD() {
        return getAttackCurrentCD() <= 0;
    }

    public float getHitTimer() {
        return hitTimer;
    }

    public void setHitTimer(float hitTimer) {
        this.hitTimer = hitTimer;
        attackCurrentCD = Math.max(attackCurrentCD, attackMinStunDelay);
    }

    public float getProjectileSpd() {
        return projectileSpd;
    }

    public float getAttackCurrentCD() {
        return attackCurrentCD;
    }

    public void setAttackCurrentCD(float attackCurrentCD) {
        this.attackCurrentCD = attackCurrentCD;
    }

    public float getAttackCD() {
        return attackCD;
    }

    public void setAttackCD(float attackCD) {
        this.attackCD = attackCD;
        staggerAttackCD();
    }

    public void staggerAttackCD() {
        setAttackCurrentCD((float) (attackCD * (0.1 + Math.random() * 0.7)));
    }

    public void setProjectileSpd(float projectileSpd) {
        this.projectileSpd = projectileSpd;
    }

    public boolean isPlayerSighted() {
        return playerSighted;
    }

    public void setPlayerSighted(boolean playerSighted) {
        this.playerSighted = playerSighted;
    }

    public boolean isPlayerInRange() {
        return playerInRange;
    }

    public void setPlayerInRange(boolean playerInRange) {
        this.playerInRange = playerInRange;
    }

    public Vector2 getPlayerPos() {
        return playerPos;
    }

    public void setPlayerPos(Vector2 playerPos) {
        this.playerPos = playerPos;
    }

    public Vector2 getPlayerVel() {
        return playerVel;
    }

    public void setPlayerVel(Vector2 playerVel) {
        this.playerVel = playerVel;
    }

    public float getAggroRange() {
        return aggroRange;
    }

    public void setAggroRange(float aggroRange) {
        this.aggroRange = aggroRange;
    }

    public boolean isStunOnHit() {
        return stunOnHit;
    }

    public void setStunOnHit(boolean stunOnHit) {
        this.stunOnHit = stunOnHit;
    }

    public int getCrystalLoot() {
        return crystalLoot;
    }

    public void setCrystalLoot(int crystalLoot) {
        this.crystalLoot = crystalLoot;
    }

    public int getComboCount() {
        return comboCount;
    }

    public void resetComboCount() {
        comboCount = 0;
    }

    public void incrementComboCount() {
        this.comboCount++;
    }

    public float getDisperseForce() {
        return disperseForce;
    }

    public void setDisperseForce(float disperseForce) {
        this.disperseForce = disperseForce;
    }

    public float getMinDst() {
        return minDst;
    }

    public void setMinDst(float minDst) {
        this.minDst = minDst;
    }

    public float getMaxDst() {
        return maxDst;
    }

    public void setMaxDst(float maxDst2) {
        this.maxDst = maxDst2;
    }
}
