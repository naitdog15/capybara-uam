package com.temog.unnamedanimalmod.common.entity.util.ai;

import com.temog.unnamedanimalmod.common.entity.Capybara;
import net.minecraft.world.entity.ai.goal.Goal;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

/** An adult stands still, looking at a pup that is running over to climb onto its back. */
public class CapybaraWaitForPupGoal extends Goal {
    private static final int MAX_WAIT = 160;

    private final Capybara capybara;
    @Nullable
    private Capybara pup;
    private int waited;

    public CapybaraWaitForPupGoal(Capybara capybara) {
        this.capybara = capybara;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.capybara.isBaby() || !this.capybara.isAlive() || this.capybara.level().isClientSide
                || this.capybara.tickCount % 10 >= 2 || this.capybara.isBusy() || this.capybara.isVehicle()) {
            return false;
        }
        List<Capybara> pups = this.capybara.level().getEntitiesOfClass(Capybara.class,
                this.capybara.getBoundingBox().inflate(8.0d, 3.0d, 8.0d),
                other -> other.isBaby() && other.getBoardTarget() == this.capybara);
        if (pups.isEmpty()) return false;
        this.pup = pups.get(0);
        return true;
    }

    @Override
    public void start() {
        this.waited = 0;
        this.capybara.getNavigation().stop();
    }

    @Override
    public boolean canContinueToUse() {
        return this.waited < MAX_WAIT && this.pup != null && this.pup.isAlive() && this.pup.getBoardTarget() == this.capybara
                && !this.capybara.isVehicle() && !this.capybara.isBusy();
    }

    @Override
    public void tick() {
        this.waited++;
        this.capybara.getNavigation().stop();
        if (this.pup != null) {
            this.capybara.getLookControl().setLookAt(this.pup, 30.0f, 30.0f);
        }
    }

    @Override
    public void stop() {
        this.pup = null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
}
