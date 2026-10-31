package com.temog.unnamedanimalmod.common.entity.util.ai;

import com.temog.unnamedanimalmod.common.entity.Capybara;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;

/**
 * Vanilla follow-parent, except it is off while the pup is busy or running one of its own errands (joining a bath,
 * zoomies around the parent, napping beside it): vanilla's goal has no flags, so it would keep walking the pup
 * back to within three blocks of the parent and fight those goals.
 */
public class CapybaraFollowParentGoal extends FollowParentGoal {
    private final Capybara capybara;

    public CapybaraFollowParentGoal(Capybara capybara, double speedModifier) {
        super(capybara, speedModifier);
        this.capybara = capybara;
    }

    @Override
    public boolean canUse() {
        return !this.capybara.isBusy() && !this.capybara.isRunningDailyGoal() && super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return !this.capybara.isBusy() && !this.capybara.isRunningDailyGoal() && super.canContinueToUse();
    }
}
