package com.temog.unnamedanimalmod.common.entity.util.ai;

import com.temog.unnamedanimalmod.CapybaraConfig;
import com.temog.unnamedanimalmod.common.SoundRegistry;
import com.temog.unnamedanimalmod.common.entity.Capybara;
import com.temog.unnamedanimalmod.common.entity.CapybaraActivity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.Goal;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Lazy daytime naps: a yawn, then lying down with a slow breathing animation and a snore once per breath, until
 * the nap runs out, dusk falls, or something disturbs it (damage, interaction, a nearby non-sneaking player).
 * Pups curl up beside a napping adult or, riding its back, on top of it.
 */
public class CapybaraSnoozeGoal extends Goal implements CapybaraDailyGoal {
    // Astra's clips start with the inhale: begin ~18 ticks into the 70-tick breath so it lands in the model's inhale
    // and the exhale peak falls ~ticks 41-53. Loudness lives in sounds.json (entry volumes), so the calls play at 1.0.
    private static final int SNORE_OFFSET = 18;
    private static final float VOICE_VOLUME = 1.0f;

    private final Capybara capybara;
    private long nextStart;
    private int ticksLeft;
    @Nullable
    private Capybara buddy;
    private boolean approaching;
    private int approachTicks;

    public CapybaraSnoozeGoal(Capybara capybara) {
        this.capybara = capybara;
        this.nextStart = capybara.level().getGameTime() + capybara.getRandom().nextInt(1200);
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!CapybaraConfig.snoozing || this.capybara.level().isClientSide) return false;
        if (this.capybara.level().getGameTime() < this.nextStart) return false;
        if (!this.capybara.isAlive() || this.capybara.isBusy() || this.capybara.isInWaterOrBubble()
                || this.capybara.isLeashed() || this.capybara.getTarget() != null || this.capybara.isInLove()
                || this.capybara.isOrderedToSit() || this.capybara.getFirstPassenger() instanceof Player) {
            return false;
        }
        boolean onNappingParent = this.capybara.getVehicle() instanceof Capybara host && host.isSnoozing();
        if (this.capybara.isPassenger() ? !onNappingParent : !this.capybara.onGround()) return false;
        if (!this.capybara.level().isDay() || this.capybara.level().isThundering()) return false;
        if (CapybaraGoalHelper.ownerFar(this.capybara, 10.0d)) return false;

        Capybara adult = this.capybara.isBaby() ? this.capybara.findFamilyAdult(10.0d) : null;
        boolean adultNapping = adult != null && adult.isSnoozing();
        int chance = CapybaraConfig.snoozeChance;
        if (this.capybara.isSnoozeBoosted()) chance = Math.max(20, chance / 8);
        if (adultNapping) chance = onNappingParent ? 20 : 60;
        if (this.capybara.getRandom().nextInt(reducedTickDelay(Math.max(1, chance))) != 0) return false;

        this.buddy = adultNapping ? adult : null;
        return true;
    }

    @Override
    public void start() {
        this.approachTicks = 0;
        this.approaching = this.buddy != null && !this.capybara.isPassenger() && this.capybara.distanceToSqr(this.buddy) > 6.25d;
        if (!this.approaching) {
            lieDown();
        }
    }

    private void lieDown() {
        this.approaching = false;
        this.capybara.getNavigation().stop();
        this.capybara.setActivity(CapybaraActivity.SNOOZE);
        this.ticksLeft = 800 + this.capybara.getRandom().nextInt(1600);
        this.capybara.playSleepVoice(SoundRegistry.CAPYBARA_YAWN.get(), VOICE_VOLUME);
    }

    @Override
    public boolean canContinueToUse() {
        if (!this.capybara.isAlive() || this.capybara.isInWaterOrBubble() || this.capybara.getTarget() != null
                || this.capybara.isInLove() || this.capybara.isLeashed() || CapybaraGoalHelper.ownerFar(this.capybara, 16.0d)) {
            return false;
        }
        if (this.approaching) {
            return this.approachTicks < 300 && this.buddy != null && this.buddy.isAlive() && this.buddy.isSnoozing();
        }
        return this.capybara.isSnoozing() // false once woken from outside
                && this.ticksLeft > 0
                && this.capybara.level().isDay()
                && !this.capybara.isOrderedToSit()
                && (this.capybara.isPassenger() || this.capybara.onGround());
    }

    @Override
    public void tick() {
        if (this.approaching) {
            this.approachTicks++;
            if (this.buddy == null) return;
            if (this.capybara.distanceToSqr(this.buddy) <= 5.0d) {
                lieDown();
            } else if (this.approachTicks % 10 == 1) {
                this.capybara.getNavigation().moveTo(this.buddy.getX(), this.buddy.getY(), this.buddy.getZ(), 1.0d);
            }
            return;
        }
        this.ticksLeft--;
        this.capybara.getNavigation().stop();
        int clock = (int) this.capybara.level().getGameTime() - this.capybara.getActivityStart();
        int phase = clock % CapybaraActivity.BREATH_PERIOD;
        if (phase == SNORE_OFFSET) {
            // mostly snores (the sounds.json pool mixes rattled takes with light breaths); now and then a contented sigh
            boolean sigh = this.capybara.getRandom().nextInt(9) == 0;
            this.capybara.playSleepVoice((sigh ? SoundRegistry.CAPYBARA_SLEEP_SIGH : SoundRegistry.CAPYBARA_SNORE).get(), VOICE_VOLUME);
        } else if (phase == (SNORE_OFFSET + 35) % CapybaraActivity.BREATH_PERIOD && this.capybara.getRandom().nextInt(14) == 0) {
            this.capybara.playSleepVoice(SoundRegistry.CAPYBARA_SLEEP_MURMUR.get(), VOICE_VOLUME); // a dream
        }
        if (this.capybara.tickCount % 10 == 0 && isDisturbed()) {
            this.capybara.setActivity(CapybaraActivity.NONE);
        }
    }

    /** A player who is not sneaking and not the owner within three blocks rouses a sleeper. */
    private boolean isDisturbed() {
        return this.capybara.level().getNearestPlayer(this.capybara.getX(), this.capybara.getY(), this.capybara.getZ(), 3.0d,
                entity -> entity instanceof Player player && !player.isCrouching() && !player.isSpectator()
                        && !this.capybara.isOwnedBy(player)) != null;
    }

    @Override
    public void stop() {
        boolean wasAsleep = !this.approaching; // lieDown() had run
        if (this.capybara.isSnoozing()) {
            this.capybara.setActivity(CapybaraActivity.NONE);
        }
        if (wasAsleep && this.ticksLeft > 0 && this.capybara.isAlive() && this.capybara.level().isDay()) {
            this.capybara.playSleepVoice(SoundRegistry.CAPYBARA_WAKE_GRUMBLE.get(), VOICE_VOLUME); // woken before the nap was over
        }
        this.approaching = false;
        this.buddy = null;
        delay(2400 + this.capybara.getRandom().nextInt(2400));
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
