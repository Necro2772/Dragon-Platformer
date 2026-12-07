package io.github.dragonplatformer.Entity.Actor.Player;

import io.github.dragonplatformer.Entity.EntityState;

public enum PlayerState implements EntityState {
    IDLE,
    RUN,
    FLY,
    JUMP(FLY),
    GLIDE,
    DIVE,
    SOAR,
    GLIDE_SOAR_TRANSITION(SOAR),
    SOAR_GLIDE_TRANSITION(GLIDE),
    GLIDE_DIVE_TRANSITION(DIVE),
    DIVE_GLIDE_TRANSITION(GLIDE),
    FLAP(GLIDE),
    EVADE(GLIDE),
    EVADE_HORIZONTAL(GLIDE),
    EVADE_UP(SOAR),
    EVADE_DOWN(DIVE),
    ATTACK_FORWARD1(FLY),
    ATTACK_FORWARD2(FLY),
    ATTACK_UP(FLY),
    ATTACK_DOWN(FLY),
    ATTACK_GLIDE(GLIDE),
    ATTACK_SOAR(SOAR),
    ATTACK_DIVE(FLY),
    ATTACK_GROUND1(IDLE),
    ATTACK_GROUND2(IDLE),
    DEATH(IDLE);

    private final PlayerState autoTransition;
    private final boolean isBlocking;

    PlayerState() {
        this.autoTransition = null;
        this.isBlocking = false;
    }

    PlayerState(PlayerState autoTransition) {
        this.autoTransition = autoTransition;
        this.isBlocking = autoTransition != null;
    }

    PlayerState(PlayerState autoTransition, boolean isBlocking) {
        this.autoTransition = autoTransition;
        this.isBlocking = isBlocking;
    }

    public boolean isNonBlocking() {
        return !isBlocking;
    }

    public PlayerState nextState() {
        return autoTransition;
    }

}
