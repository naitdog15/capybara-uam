package com.temog.unnamedanimalmod.common.entity.util.ai;

import com.temog.unnamedanimalmod.common.entity.Capybara;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Vanilla's wander goal refuses to run for any mob that {@code isVehicle()}, so a capybara with a mob riding on its
 * back (the whole mob-riding feature) stood still and only ever moved when panicking. This one keeps wandering
 * while it carries mobs and still stays put for a player rider.
 */
public class CapybaraStrollGoal extends RandomStrollGoal {
    public CapybaraStrollGoal(PathfinderMob mob, double speedModifier) {
        super(mob, speedModifier);
    }

    private boolean carriesPlayer() {
        return this.mob.getPassengers().stream().anyMatch(Player.class::isInstance);
    }

    /** A capybara with something perched on its snout holds still. */
    private boolean hasSnoutRider() {
        return this.mob instanceof Capybara capybara && capybara.getSnoutRider() != null;
    }

    @Override
    public boolean canUse() {
        if (hasSnoutRider()) {
            return false;
        }
        if (!this.mob.isVehicle()) {
            return super.canUse();
        }
        if (carriesPlayer()) {
            return false;
        }
        // super.canUse() returns false for every vehicle, so repeat its body here for a mob-carrying capybara
        if (!this.forceTrigger) {
            if (this.mob.getNoActionTime() >= 100) {
                return false;
            }
            if (this.mob.getRandom().nextInt(reducedTickDelay(this.interval)) != 0) {
                return false;
            }
        }
        Vec3 target = this.getPosition();
        if (target == null) {
            return false;
        }
        this.wantedX = target.x;
        this.wantedY = target.y;
        this.wantedZ = target.z;
        this.forceTrigger = false;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return !this.mob.getNavigation().isDone() && !carriesPlayer() && !hasSnoutRider();
    }
}
