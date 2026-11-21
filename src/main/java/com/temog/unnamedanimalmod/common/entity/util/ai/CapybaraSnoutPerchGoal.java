package com.temog.unnamedanimalmod.common.entity.util.ai;

import com.temog.unnamedanimalmod.CapybaraConfig;
import com.temog.unnamedanimalmod.common.entity.Capybara;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.function.IntSupplier;

/**
 * A small mob walks to a nearby adult capybara and perches on its snout. Universal: the capybara's own pups use it
 * (low chance, {@link CapybaraConfig#pupSnoutChance}) and other mods attach it to their small mobs (Building Bridges
 * gives it to Naturalist ducklings). Eligibility and the ride length are the capybara's
 * ({@link Capybara#canSnoutCarry}, {@link Capybara#boardSnout}); this goal only gets the mob there and then holds
 * MOVE/LOOK for the whole perch, so the mob's own follow goals (a duckling train) cannot tug at a passenger.
 * <p>
 * Public constructor {@code (Mob, int priorityHint)} is looked up by reflection from Building Bridges - keep it stable.
 */
public class CapybaraSnoutPerchGoal extends Goal {
    private static final int WALK_TIMEOUT = 300;
    private static final double SEARCH_RANGE = 8.0d;
    private static final double SPEED = 1.2d;

    private final Mob mob;
    private final IntSupplier chance;
    private long nextStart;
    @Nullable
    private Capybara host;
    private int walkTicks;
    private boolean perched;

    /** For pups (chance from config). */
    public CapybaraSnoutPerchGoal(Capybara pup) {
        this(pup, () -> CapybaraConfig.pupSnoutChance);
    }

    /** For other mods' small mobs (chance from config {@code snout_perch_chance}). The int is unused and reserved. */
    public CapybaraSnoutPerchGoal(Mob mob, int reserved) {
        this(mob, () -> CapybaraConfig.snoutPerchChance);
    }

    private CapybaraSnoutPerchGoal(Mob mob, IntSupplier chance) {
        this.mob = mob;
        this.chance = chance;
        this.nextStart = mob.level().getGameTime() + mob.getRandom().nextInt(1200);
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (!CapybaraConfig.snoutRiding || this.mob.level().isClientSide || !this.mob.isAlive()) return false;
        if (this.mob.level().getGameTime() < this.nextStart) return false;
        if (this.mob.isPassenger() || this.mob.isVehicle() || this.mob.isLeashed() || this.mob.getTarget() != null) return false;
        if (this.mob instanceof Capybara pup && (!pup.isBaby() || pup.isBusy() || !pup.onGround() || pup.isInLove())) return false;
        // Grown-ups of a tagged type keep the goal but never fit the seat: skip before any search
        if (this.mob.getBbWidth() > Capybara.SNOUT_MAX_WIDTH || this.mob.getBbHeight() > Capybara.SNOUT_MAX_HEIGHT) return false;
        if (this.mob.getRandom().nextInt(reducedTickDelay(Math.max(1, this.chance.getAsInt()))) != 0) return false;
        Capybara found = findHost();
        if (found == null) {
            this.nextStart = this.mob.level().getGameTime() + 200;
            return false;
        }
        this.host = found;
        return true;
    }

    @Nullable
    private Capybara findHost() {
        if (this.mob instanceof Capybara pup) {
            Capybara family = pup.findFamilyAdult(SEARCH_RANGE * 2);
            if (family != null && family.canSnoutCarry(pup)) return family;
        }
        return this.mob.level().getEntitiesOfClass(Capybara.class, this.mob.getBoundingBox().inflate(SEARCH_RANGE),
                        capybara -> capybara.canSnoutCarry(this.mob))
                .stream().min(Comparator.comparingDouble(this.mob::distanceToSqr)).orElse(null);
    }

    @Override
    public void start() {
        this.walkTicks = 0;
        this.perched = false;
        if (this.mob instanceof Capybara pup) pup.setBoardTarget(this.host);
        moveToSnout();
    }

    private void moveToSnout() {
        if (this.host == null) return;
        Vec3 seat = this.host.getSnoutSeat();
        this.mob.getNavigation().moveTo(seat.x, this.host.getY(), seat.z, SPEED);
    }

    @Override
    public boolean canContinueToUse() {
        if (this.host == null || !this.host.isAlive() || !this.mob.isAlive() || this.mob.getTarget() != null) return false;
        if (this.mob.getVehicle() == this.host) return true; // perched: the capybara decides when it ends
        if (this.mob.isPassenger()) return false;
        return this.walkTicks < WALK_TIMEOUT && this.host.canSnoutCarry(this.mob);
    }

    @Override
    public void tick() {
        if (this.host == null) return;
        if (this.mob.getVehicle() == this.host) {
            this.perched = true;
            if (this.mob instanceof Capybara pup) pup.setBoardTarget(null);
            this.mob.getNavigation().stop();
            return;
        }
        this.walkTicks++;
        this.mob.getLookControl().setLookAt(this.host, 30.0f, 30.0f);
        Vec3 seat = this.host.getSnoutSeat();
        double dx = seat.x - this.mob.getX();
        double dz = seat.z - this.mob.getZ();
        if (dx * dx + dz * dz < 1.0d && this.host.boardSnout(this.mob)) {
            return;
        }
        if (this.walkTicks % 10 == 1) {
            moveToSnout();
        }
    }

    @Override
    public void stop() {
        if (this.mob instanceof Capybara pup) pup.setBoardTarget(null);
        this.mob.getNavigation().stop();
        this.host = null;
        // A finished perch earns a long rest; a walk that came to nothing (host got taken, moved off, timed out) retries soon
        this.nextStart = this.mob.level().getGameTime()
                + (this.perched ? 2400 + this.mob.getRandom().nextInt(3600) : 200 + this.mob.getRandom().nextInt(200));
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
}
