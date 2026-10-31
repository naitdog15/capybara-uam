package com.temog.unnamedanimalmod.common.entity.util.ai;

import com.temog.unnamedanimalmod.CapybaraConfig;
import com.temog.unnamedanimalmod.common.entity.Capybara;
import com.temog.unnamedanimalmod.common.entity.CapybaraActivity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * A pup spins on the spot after its own rump, hopping and squeaking. The spin itself is drawn by the renderer
 * from the synced activity; this goal only holds the pup still, times the hops and ends the game.
 */
public class CapybaraTailChaseGoal extends Goal implements CapybaraDailyGoal {
    private static final int SOLO_CHANCE = 500;
    private static final int FAMILY_CHANCE = 250;

    private final Capybara capybara;
    private long nextStart;
    private int ticksLeft;
    private int hopTimer;

    public CapybaraTailChaseGoal(Capybara capybara) {
        this.capybara = capybara;
        this.nextStart = capybara.level().getGameTime() + capybara.getRandom().nextInt(1200);
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!CapybaraConfig.pupPlay || !this.capybara.isBaby() || this.capybara.level().isClientSide) return false;
        if (this.capybara.level().getGameTime() < this.nextStart) return false;
        if (!CapybaraGoalHelper.isIdle(this.capybara) || this.capybara.isVehicle()) return false;
        // Livelier with the family around: roll the livelier odds, and only a lone pup has to roll again
        if (this.capybara.getRandom().nextInt(reducedTickDelay(FAMILY_CHANCE)) != 0) return false;
        return this.capybara.findFamilyAdult(12.0d) != null || this.capybara.getRandom().nextInt(SOLO_CHANCE / FAMILY_CHANCE) == 0;
    }

    @Override
    public void start() {
        this.capybara.getNavigation().stop();
        this.capybara.setActivity(CapybaraActivity.TAIL_CHASE);
        this.ticksLeft = 70 + this.capybara.getRandom().nextInt(90);
        this.hopTimer = 8;
    }

    @Override
    public boolean canContinueToUse() {
        return this.ticksLeft > 0 && this.capybara.isAlive() && this.capybara.isTailChasing()
                && !this.capybara.isInWaterOrBubble() && this.capybara.getTarget() == null;
    }

    @Override
    public void tick() {
        this.ticksLeft--;
        this.capybara.getNavigation().stop();
        if (--this.hopTimer <= 0) {
            this.hopTimer = 14 + this.capybara.getRandom().nextInt(10);
            if (this.capybara.onGround()) {
                Vec3 motion = this.capybara.getDeltaMovement();
                this.capybara.setDeltaMovement(motion.x, 0.2d, motion.z);
                this.capybara.hasImpulse = true;
            }
            if (this.capybara.getRandom().nextBoolean()) {
                this.capybara.playAmbientSound(); // a pup squeak
            }
        }
    }

    @Override
    public void stop() {
        if (this.capybara.isTailChasing()) {
            this.capybara.setActivity(CapybaraActivity.NONE);
        }
        delay(900 + this.capybara.getRandom().nextInt(1500));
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
