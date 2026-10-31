package com.temog.unnamedanimalmod.common.entity.util.ai;

import com.temog.unnamedanimalmod.CapybaraConfig;
import com.temog.unnamedanimalmod.common.entity.Capybara;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/** A pup runs laps around an adult: the "zoomies". Ends after a few seconds or as soon as the adult settles down. */
public class CapybaraZoomiesGoal extends Goal implements CapybaraDailyGoal {
    private static final double SPEED = 1.5d;

    private final Capybara capybara;
    private long nextStart;
    private int ticksLeft;
    @Nullable
    private Capybara adult;
    private double angle;
    private double radius;
    private int direction;

    public CapybaraZoomiesGoal(Capybara capybara) {
        this.capybara = capybara;
        this.nextStart = capybara.level().getGameTime() + capybara.getRandom().nextInt(1200);
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!CapybaraConfig.pupPlay || !this.capybara.isBaby() || this.capybara.level().isClientSide) return false;
        if (this.capybara.level().getGameTime() < this.nextStart) return false;
        if (!CapybaraGoalHelper.isIdle(this.capybara) || this.capybara.isVehicle()) return false;
        if (this.capybara.getRandom().nextInt(reducedTickDelay(400)) != 0) return false;
        Capybara family = this.capybara.findFamilyAdult(14.0d);
        if (family == null || family.isBusy() || family.isVehicle()) return false;
        this.adult = family;
        return true;
    }

    @Override
    public void start() {
        RandomSource random = this.capybara.getRandom();
        this.radius = 3.0d + random.nextDouble() * 1.5d;
        this.direction = random.nextBoolean() ? 1 : -1;
        this.ticksLeft = 120 + random.nextInt(120);
        this.angle = Math.atan2(this.capybara.getZ() - this.adult.getZ(), this.capybara.getX() - this.adult.getX());
    }

    @Override
    public boolean canContinueToUse() {
        return this.ticksLeft > 0 && this.adult != null && this.adult.isAlive() && !this.adult.isBusy()
                && !this.capybara.isBusy() && !this.capybara.isInWaterOrBubble() && this.capybara.getTarget() == null
                && !this.capybara.isPassenger() && this.capybara.distanceToSqr(this.adult) < 24.0d * 24.0d;
    }

    @Override
    public void tick() {
        this.ticksLeft--;
        if (this.adult == null) return;
        this.capybara.getLookControl().setLookAt(this.adult, 30.0f, 30.0f);
        if (this.ticksLeft % 4 == 0) {
            this.angle += this.direction * 0.45d;
            this.capybara.getNavigation().moveTo(this.adult.getX() + Math.cos(this.angle) * this.radius, this.adult.getY(),
                    this.adult.getZ() + Math.sin(this.angle) * this.radius, SPEED);
        }
        if (this.ticksLeft % 40 == 0 && this.capybara.onGround()) {
            Vec3 motion = this.capybara.getDeltaMovement();
            this.capybara.setDeltaMovement(motion.x, 0.2d, motion.z);
            this.capybara.hasImpulse = true;
        }
    }

    @Override
    public void stop() {
        this.capybara.getNavigation().stop();
        this.adult = null;
        delay(1200 + this.capybara.getRandom().nextInt(2400));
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
