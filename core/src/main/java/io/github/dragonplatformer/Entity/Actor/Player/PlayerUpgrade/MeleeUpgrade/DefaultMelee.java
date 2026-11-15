package io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.MeleeUpgrade;

import io.github.dragonplatformer.Entity.Actor.Player.DragonElement;

public class DefaultMelee extends MeleeUpgrade {
    public DefaultMelee() {
        super();
    }

    public DefaultMelee(int rarity) {
        super(DragonElement.NONE, rarity);
    }
}
