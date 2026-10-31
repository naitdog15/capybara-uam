package com.temog.unnamedanimalmod.common.entity.util.ai;

import com.temog.unnamedanimalmod.common.entity.Capybara;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Shared preconditions for the capybara's optional daily-life goals (baths, naps, pup play). */
final class CapybaraGoalHelper {
    private CapybaraGoalHelper() {
    }

    /** On the ground, dry and not committed to anything else: the state every optional behaviour starts from. */
    static boolean isIdle(Capybara capybara) {
        return capybara.isAlive()
                && !capybara.level().isClientSide
                && !capybara.isBusy()
                && capybara.onGround()
                && !capybara.isInWaterOrBubble()
                && !capybara.isLeashed()
                && !capybara.isPassenger()
                && !(capybara.getFirstPassenger() instanceof Player)
                && capybara.getTarget() == null
                && !capybara.isInLove()
                && !capybara.isOrderedToSit();
    }

    /** True when a tamed capybara's owner is more than {@code blocks} away (naps and pup play use this; mud baths deliberately do not). */
    static boolean ownerFar(Capybara capybara, double blocks) {
        LivingEntity owner = capybara.getOwner();
        return owner != null && capybara.distanceToSqr(owner) > blocks * blocks;
    }
}
