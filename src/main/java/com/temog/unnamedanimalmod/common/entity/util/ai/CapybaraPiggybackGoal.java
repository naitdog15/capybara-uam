package com.temog.unnamedanimalmod.common.entity.util.ai;

import com.temog.unnamedanimalmod.CapybaraConfig;
import com.temog.unnamedanimalmod.common.entity.Capybara;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * A pup runs to its parent and climbs onto its back for a ride of 20-60 seconds, then hops off. The boarding itself
 * is the adult's own mob-riding snap ({@link Capybara#canCarry}), so every size, water and cooldown rule applies.
 * While the pup is on its way the adult waits for it ({@link CapybaraWaitForPupGoal}). If the adult dozes off during
 * the ride the pup stays aboard (and may nap there too, see {@link CapybaraSnoozeGoal}).
 */
public class CapybaraPiggybackGoal extends Goal implements CapybaraDailyGoal {
    private static final int WALK_TIMEOUT = 360;
    private static final double SPEED = 1.3d;

    private final Capybara capybara;
    private long nextStart;
    @Nullable
    private Capybara adult;
    private boolean riding;
    private int walkTicks;
    private int rideTicks;

    public CapybaraPiggybackGoal(Capybara capybara) {
        this.capybara = capybara;
        this.nextStart = capybara.level().getGameTime() + capybara.getRandom().nextInt(1200);
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!CapybaraConfig.pupPlay || !CapybaraConfig.capybaraAttractionGoal || !this.capybara.isBaby()
                || this.capybara.level().isClientSide) {
            return false;
        }
        if (this.capybara.level().getGameTime() < this.nextStart) return false;
        if (!CapybaraGoalHelper.isIdle(this.capybara) || this.capybara.isVehicle()) return false;
        Capybara family = this.capybara.findFamilyAdult(16.0d);
        if (family == null || !family.canCarry(this.capybara)) return false;
        int chance = family.distanceToSqr(this.capybara) < 36.0d ? 300 : 600;
        if (this.capybara.getRandom().nextInt(reducedTickDelay(chance)) != 0) return false;
        this.adult = family;
        return true;
    }

    @Override
    public void start() {
        this.riding = false;
        this.walkTicks = 0;
        this.capybara.setBoardTarget(this.adult);
        this.capybara.getNavigation().moveTo(this.adult, SPEED);
    }

    @Override
    public boolean canContinueToUse() {
        if (this.adult == null || !this.adult.isAlive() || this.adult.isWallowing() || !this.capybara.isAlive()
                || this.capybara.isInWaterOrBubble() || this.capybara.getTarget() != null) {
            return false;
        }
        if (this.riding) {
            // A dozing parent ends the game but not the ride; stop() leaves the pup where it is
            return this.capybara.getVehicle() == this.adult && this.rideTicks > 0 && !this.adult.isSnoozing();
        }
        if (this.capybara.getVehicle() == this.adult) {
            return true; // boarded since the last tick(): tick() starts the ride timer
        }
        return this.walkTicks < WALK_TIMEOUT && this.adult.getBackRider() == null && !this.capybara.isBusy();
    }

    @Override
    public void tick() {
        if (this.adult == null) return;
        if (!this.riding) {
            this.walkTicks++;
            if (this.capybara.getVehicle() == this.adult) {
                this.riding = true;
                this.rideTicks = 400 + this.capybara.getRandom().nextInt(800);
                this.capybara.setPiggybackUntil(this.capybara.level().getGameTime() + this.rideTicks);
                this.capybara.setBoardTarget(null);
                this.capybara.getNavigation().stop();
                return;
            }
            // The adult's own snap normally picks the pup up; give it a nudge when the pup is right there
            if (this.capybara.distanceToSqr(this.adult) < 1.7d && this.adult.canCarry(this.capybara)) {
                this.capybara.startRiding(this.adult);
            } else if (this.walkTicks % 8 == 1) {
                this.capybara.getNavigation().moveTo(this.adult, SPEED);
            }
            return;
        }
        this.rideTicks--;
        this.capybara.getNavigation().stop();
    }

    @Override
    public void stop() {
        this.capybara.setBoardTarget(null);
        if (this.riding && this.adult != null && this.capybara.getVehicle() == this.adult && !this.adult.isSnoozing()) {
            this.capybara.stopRiding();
            Vec3 motion = this.capybara.getDeltaMovement();
            double side = this.capybara.getRandom().nextBoolean() ? 1.0d : -1.0d;
            this.capybara.setDeltaMovement(motion.x + side * 0.12d, 0.25d, motion.z + (this.capybara.getRandom().nextDouble() - 0.5d) * 0.2d);
            this.capybara.hasImpulse = true;
        }
        this.capybara.setPiggybackUntil(0L);
        this.riding = false;
        this.adult = null;
        delay(3600 + this.capybara.getRandom().nextInt(4800));
    }

    /** Earliest game time this goal may start again. Time stamps, not a countdown: non-running goals are only polled every other tick. */
    private void delay(int ticks) {
        this.nextStart = this.capybara.level().getGameTime() + ticks;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
}
