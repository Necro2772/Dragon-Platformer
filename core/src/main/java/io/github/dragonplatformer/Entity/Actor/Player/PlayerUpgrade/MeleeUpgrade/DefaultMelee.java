package io.github.dragonplatformer.Entity.Actor.Player.PlayerUpgrade.MeleeUpgrade;

import io.github.dragonplatformer.Entity.Actor.Player.DragonElement;
import io.github.dragonplatformer.Entity.Actor.Player.Player;

public class DefaultMelee extends MeleeUpgrade {
    public DefaultMelee() {
        super();
    }

    @Override
    public float getElementalMeleeCost(Player player) {
        return 0;
    }

    public DefaultMelee(int rarity) {
        super(DragonElement.NONE, rarity);
    }
}
