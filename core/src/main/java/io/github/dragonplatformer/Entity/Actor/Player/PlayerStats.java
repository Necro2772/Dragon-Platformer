package io.github.dragonplatformer.Entity.Actor.Player;
import com.badlogic.gdx.math.Vector2;
import io.github.dragonplatformer.Entity.Actor.ActorStats;
import io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.EvadeUpgrade.DefaultEvade;
import io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.EvadeUpgrade.EvadeUpgrade;
import io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.MeleeUpgrade.DefaultMelee;
import io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.MeleeUpgrade.MeleeUpgrade;
import io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.PlayerUpgrade;
import io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.BreathUpgrade.DefaultBreath;
import io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.BreathUpgrade.BreathUpgrade;

public class PlayerStats extends ActorStats {
    private BreathUpgrade breathUpgrade = new DefaultBreath(0);
    private BreathUpgrade breathUpgrade2 = new DefaultBreath(0);
    private MeleeUpgrade meleeUpgrade = new DefaultMelee(0);
    private EvadeUpgrade evadeUpgrade = new DefaultEvade(0);
    private int maxJumps;
    private float projectileMaxCD;
    private float projectileCD = 0;
    private float jumpMaxCD;
    private float jumpCD = 0;
    private final float evadeMaxCD;
    private float evadeCD = 0;
    private final float glideAttackMaxCD;
    public float glideAttackCD = 0;
    private int crystals;
    private float soarCharge = 0;
    private float glideCharge = 0;
    private float windCharge = 0;
    private boolean evading = false;
    private boolean iFramesActive = false;
    private boolean attackBoost = false;
    public float evadeStartLag = 0.3f;

    public int glideLevel = 0;
    public boolean glideLevelChanged = false;
    public static final float windChargeLevel1 = 4;
    public static final float windChargeLevel2 = 7;
    public static final float windChargeMax = 10;

    // Movement Stats
    public float groundVelX = 6;
    public float glideVelX = 8;
    public float glideVelY = -2;
    public float flyVelX = 6;
    public float diveVelX = 3;
    public float diveVelY = 20;
    public float soarVelX = 4;
    public float soarVelY = 10;
    public float evadeVelX = 0;

    public float groundAccX = 60;
    public float glideAccX = 16;
    public float glideAccY = 0;
    public float jumpAccX = 36;
    public float flyAccX = 12;
    public float diveAccX = 48;
    public float diveAccY = -48;
    public float soarAccX = 20;
    public float soarAccY = 12;
    public float evadeAccX = 0;

    public float glideAttackAcc = 0;
    public float glideAttackTurnAcc = 80;

    public float glideImpulseX = 3;
    public float glideImpulseY = 6;
    public float diveImpulseY = 2;
    public float soarImpulseY = 10;
    public float jumpImpulseAir = 10;
    public float jumpImpulseGround = jumpImpulseAir + 4;
    public float evadeImpulse = 12;
    public float attackImpulse = 5;
    public float glideAttackImpulse = 6;

    public float attackGlideImpulseX = 10;
    public float attackGlideImpulseY = 4;
    public float attackDiveImpulse = 4;
    public float attackSoarImpulse = 10;
    public float recoilAttackGroundX = 5;
    public float recoilAttackGroundY = 0;
    public float recoilAttackGlideX = 10;
    public float recoilAttackGlideY = 10;
    public float recoilAttackDiveY = 5;
    public float recoilAttackSoarY = 5;

    public float fireballLargeRecoil = 16;

    public float groundDampingX = 500;
    public float flyDampingX = 8;
    public float flyDampingY = 10;
    public float fallDamping = 20;
    public float evadeDamping = 30;
    public float glideDampingYNeg = 80;
    public float glideDampingYPos = 0;

    // GlideCharge
    public float glideChargeBase = 0.1f;
    public float glideChargeMin = 0.2f;
    public float diveGlideMin = 0.4f;
    public float glideChargeMax = 1.5f;
    public float soarChargeMax = 1.5f;

    public PlayerStats(int maxHealth, int health, int crystals) {
        super();
        setMaxHealth(maxHealth);
        setHealth(health);
        this.crystals = crystals;
        setProjectileMaxCD(0.5f);
        setJumpMaxCD(0.75f);
        evadeMaxCD = 0.75f;
        glideAttackMaxCD = 1.0f;
    }

    @Override
    public void update(float delta) {
        super.update(delta);
//        if (getProjectileCD() > 0) setProjectileCD(getProjectileCD() - delta);
        if (getJumpCD() > 0) setJumpCD(getJumpCD() - delta);
        if (getEvadeCD() > 0) setEvadeCD(getEvadeCD() - delta);
        if (glideAttackCD > 0) glideAttackCD -= delta;
        if (windCharge > 0) setWindCharge(getWindCharge() - delta);
    }

    public Vector2 getGlideVel() {
        return new Vector2(glideVelX * (windCharge / 10 + 2), glideVelY);
    }

    public void resetProjectileCD() {
        setProjectileCD(getProjectileMaxCD());
    }

    public void resetProjectileCD(float cooldown) {
        setProjectileCD(cooldown);
    }

    public int getMaxJumps() {
        return maxJumps;
    }

    public void setMaxJumps(int maxJumps) {
        this.maxJumps = maxJumps;
    }

    public float getProjectileMaxCD() {
        return projectileMaxCD;
    }

    public void setProjectileMaxCD(float projectileMaxCD) {
        this.projectileMaxCD = projectileMaxCD;
    }

    public float getJumpMaxCD() {
        return jumpMaxCD;
    }

    public void setJumpMaxCD(float jumpMaxCD) {
        this.jumpMaxCD = jumpMaxCD;
    }

    public float getEvadeCD() {
        return evadeCD;
    }

    public void setEvadeCD(float evadeCD) {
        this.evadeCD = evadeCD;
    }

    public void resetEvadeCD() {
        setEvadeCD(evadeMaxCD);
    }

    public float getGlideAttackCD() {
        return glideAttackCD;
    }

    public void resetGlideAttackCD() {
        glideAttackCD = glideAttackMaxCD;
    }

//    public float getProjectileCD() {
//        return projectileCD;
//    }

    public void setProjectileCD(float projectileCD) {
        this.projectileCD = projectileCD;
    }

    public void addCrystals(int newCrystals) {
        this.crystals += newCrystals;
    }

    public int getCrystals() {
        return this.crystals;
    }

    public float getJumpCD() {
        return jumpCD;
    }

    public void setJumpCD(float jumpCD) {
        this.jumpCD = jumpCD;
    }

    public void resetJumpCD() {
        jumpCD = getJumpMaxCD();
    }

    public void chargeSoar(float charge) {
        this.soarCharge = Math.max(Math.min(getSoarCharge() + charge, soarChargeMax), 0);
    }

    public float getSoarCharge() {
        return soarCharge;
    }

//    public void chargeGlide(float charge) {
//        this.glideCharge = Math.max(Math.min(getGlideCharge() + charge, glideChargeMax), 0);
//    }

    public float getGlideCharge() {
        return glideCharge;
    }

    public void setGlideCharge(float glideCharge) {
        this.glideCharge = Math.max(Math.min(glideCharge, glideChargeMax), 0);
    }

    public void setEvading(boolean evading) {
        this.evading = evading;
    }

    public boolean isEvading() {
        return evading;
    }

    public boolean isiFramesActive() {
        return iFramesActive;
    }

    public void setiFramesActive(boolean iFramesActive) {
        this.iFramesActive = iFramesActive;
    }

    @Override
    public boolean isIntangible() {
        return super.isIntangible() || isiFramesActive();
    }

    public BreathUpgrade getBreathUpgrade() {
        return breathUpgrade;
    }

    public BreathUpgrade getBreathUpgrade2() {
        return breathUpgrade2;
    }

    public MeleeUpgrade getMeleeUpgrade() {
        return meleeUpgrade;
    }

    public EvadeUpgrade getEvadeUpgrade() {
        return evadeUpgrade;
    }

    public void upgrade(PlayerUpgrade upgrade) {
        if (upgrade instanceof BreathUpgrade) {
            breathUpgrade = (BreathUpgrade) upgrade;
        } else if (upgrade instanceof MeleeUpgrade) {
            meleeUpgrade = (MeleeUpgrade) upgrade;
        } else if (upgrade instanceof EvadeUpgrade) {
            evadeUpgrade = (EvadeUpgrade) upgrade;
        }
    }

    public void upgrade(PlayerUpgrade upgrade, int slot) {
        if (upgrade instanceof BreathUpgrade) {
            if (slot == 0) {
                breathUpgrade = (BreathUpgrade) upgrade;
            } else if (slot == 1) {
                breathUpgrade2 = (BreathUpgrade) upgrade;
            }
        } else if (upgrade instanceof MeleeUpgrade) {
            meleeUpgrade = (MeleeUpgrade) upgrade;
        } else if (upgrade instanceof EvadeUpgrade) {
            evadeUpgrade = (EvadeUpgrade) upgrade;
        }
    }

    public boolean isAttackBoost() {
        return attackBoost;
    }

    public void setAttackBoost(boolean attackBoost) {
        this.attackBoost = attackBoost;
    }

    public void setGlideLevel(int glideLevel) {
        if (this.glideLevel != glideLevel) glideLevelChanged = true;
        this.glideLevel = glideLevel;
    }

    public float getWindCharge() {
        return windCharge;
    }

    public void setWindCharge(float windCharge) {
        this.windCharge = Math.min(windCharge, 10);
        if (this.windCharge > windChargeLevel2) {
            setGlideLevel(3);
        } else if (this.windCharge > windChargeLevel1) {
            setGlideLevel(2);
        } else if (this.windCharge > 0) {
            setGlideLevel(1);
        } else {
            setGlideLevel(0);
        }
    }
}
