package com.temog.unnamedanimalmod.common.entity.util.ai;

import com.temog.unnamedanimalmod.CapybaraConfig;
import com.temog.unnamedanimalmod.CapybaraTags;
import com.temog.unnamedanimalmod.common.SoundRegistry;
import com.temog.unnamedanimalmod.common.entity.Capybara;
import com.temog.unnamedanimalmod.common.entity.CapybaraActivity;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * Walks to a mud block and wallows in it: a lowered, rolling pose, mud particles and vanilla mud squelches,
 * leaving the capybara coated in mud that dries and washes off (see {@link Capybara#setMudStage}).
 * A pup is much keener when its adult is already bathing and heads for the same mud.
 */
public class CapybaraMudBathGoal extends Goal implements CapybaraDailyGoal {
    private static final int WALK_TIMEOUT = 800; // ~45 blocks at a capybara's amble, through several path searches
    private static final int PUP_JOIN_CHANCE = 40;
    private static final int MAX_PATH_TESTS = 3;
    private static final int ON_MUD_CHANCE = 30; // already standing in or beside mud: very keen

    private final Capybara capybara;
    private long nextStart;
    @Nullable
    private BlockPos spot;
    private boolean wallowing;
    private int walkTicks;
    private int wallowTicks;
    private int wallowDuration;

    public CapybaraMudBathGoal(Capybara capybara) {
        this.capybara = capybara;
        this.nextStart = capybara.level().getGameTime() + capybara.getRandom().nextInt(400);
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (!CapybaraConfig.mudBaths || this.capybara.level().isClientSide) return false;
        if (this.capybara.level().getGameTime() < this.nextStart) return false;
        // A tamed capybara bathes like any other as long as it is not sitting or leashed (isIdle): no owner-distance rule
        if (!CapybaraGoalHelper.isIdle(this.capybara)) {
            return false;
        }
        RandomSource random = this.capybara.getRandom();
        Capybara adult = this.capybara.isBaby() ? this.capybara.findFamilyAdult(16.0d) : null;
        boolean join = adult != null && adult.isWallowing();
        if (random.nextInt(reducedTickDelay(join ? PUP_JOIN_CHANCE : adjacentMud() != null ? ON_MUD_CHANCE : Math.max(1, CapybaraConfig.mudBathChance))) != 0) return false;

        PathNavigation navigation = this.capybara.getNavigation();
        List<BlockPos> rejected = new ArrayList<>(MAX_PATH_TESTS);
        boolean foundAny = false;
        for (int attempt = 0; attempt < MAX_PATH_TESTS; attempt++) {
            BlockPos candidate = attempt == 0 && !join ? adjacentMud() : null;
            if (candidate != null && missingMudNeighbours(this.capybara.level(), candidate) > 0) {
                candidate = null; // a border block: let the scan look for mud with mud all round it (it falls back to this one)
            }
            if (candidate == null) {
                candidate = join ? findSpotNear(adult.blockPosition(), 4, rejected)
                        : findSpotNear(this.capybara.blockPosition(), CapybaraConfig.mudBathRange, rejected);
            }
            if (candidate == null) break;
            foundAny = true;
            // accuracy 0: near mud the path must end on the mud itself, which is where the wallow trigger is measured
            Path path = navigation.createPath(candidate.above(), 0);
            // mud beyond one path search (the follow range) only gets a partial path: that is fine, the walk re-paths from
            // wherever it gets to; only near mud must be fully reachable
            boolean far = candidate.distSqr(this.capybara.blockPosition()) > 100.0d;
            if (path != null && (path.canReach() || far && path.getNodeCount() > 1)) {
                this.spot = candidate;
                return true;
            }
            rejected.add(candidate); // unreachable (pond edge, fence): try the next-nearest mud instead
        }
        this.spot = null;
        delay(foundAny ? 300 + random.nextInt(300) : 100 + random.nextInt(200)); // nothing muddy / reachable: don't rescan every tick
        return false;
    }

    /** The bath block underfoot or right beside the capybara (usable without a volume scan), or null. */
    @Nullable
    private BlockPos adjacentMud() {
        Level level = this.capybara.level();
        BlockPos feet = this.capybara.blockPosition();
        for (BlockPos pos : new BlockPos[] {feet, feet.below(), feet.north(), feet.south(), feet.east(), feet.west(),
                feet.below().north(), feet.below().south(), feet.below().east(), feet.below().west()}) {
            if (level.hasChunkAt(pos) && level.getBlockState(pos).is(CapybaraTags.MUD_BATH_SPOTS) && hasRoomAbove(level, pos)) return pos.immutable();
        }
        return null;
    }

    /** Nearest mud block with room above it within {@code range} blocks of {@code origin}, or null. */
    @Nullable
    private BlockPos findSpotNear(BlockPos origin, int range, List<BlockPos> excluded) {
        Level level = this.capybara.level();
        BlockPos min = origin.offset(-range, -3, -range);
        BlockPos max = origin.offset(range, 3, range);
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            if (!level.hasChunkAt(pos) || !level.getBlockState(pos).is(CapybaraTags.MUD_BATH_SPOTS)) continue; // never force chunk loads from an AI scan
            double dist = pos.distSqr(origin);
            if (dist >= bestDist || (!excluded.isEmpty() && nearRejected(excluded, pos)) || !hasRoomAbove(level, pos)) continue;
            // a patch's border block leaves half the body hanging over the grass: prefer mud with mud all around it
            // (each missing neighbour counts as 6 blocks of extra distance); a lone block is still a fine fallback
            dist += 36.0d * missingMudNeighbours(level, pos);
            if (dist >= bestDist) continue;
            bestDist = dist;
            best = pos.immutable();
        }
        return best;
    }

    /** True when the block directly under the capybara's feet is a bath block (so it is really in the mud, not at its edge). */
    private boolean standingOnBathBlock() {
        BlockPos under = BlockPos.containing(this.capybara.getX(), this.capybara.getY() - 0.2d, this.capybara.getZ());
        return this.capybara.level().getBlockState(under).is(CapybaraTags.MUD_BATH_SPOTS);
    }

    /** A rejected block rules out its whole neighbourhood, so a walled-off patch cannot use up every path test. */
    private static boolean nearRejected(List<BlockPos> rejected, BlockPos pos) {
        for (BlockPos r : rejected) {
            if (r.distSqr(pos) <= 9.0d) return true;
        }
        return false;
    }

    private static int missingMudNeighbours(Level level, BlockPos pos) {
        int missing = 0;
        for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            BlockPos n = pos.relative(d);
            if (!level.hasChunkAt(n) || !level.getBlockState(n).is(CapybaraTags.MUD_BATH_SPOTS)) missing++;
        }
        return missing;
    }

    private static boolean hasRoomAbove(Level level, BlockPos pos) {
        for (int i = 1; i <= 2; i++) {
            BlockPos above = pos.above(i);
            BlockState state = level.getBlockState(above);
            if (!state.getCollisionShape(level, above).isEmpty() || !state.getFluidState().isEmpty()) return false;
        }
        return true;
    }

    @Override
    public void start() {
        this.wallowing = false;
        this.walkTicks = 0;
        this.wallowTicks = 0;
        walkToSpot();
    }

    private void walkToSpot() {
        if (this.spot != null) {
            this.capybara.getNavigation().moveTo(this.spot.getX() + 0.5d, this.spot.getY() + 1.0d, this.spot.getZ() + 0.5d, 1.0d);
        }
    }

    @Override
    public boolean canContinueToUse() {
        if (!this.capybara.isAlive() || this.capybara.isInWaterOrBubble() || this.capybara.getTarget() != null
                || this.capybara.isInLove() || this.capybara.isOrderedToSit() || this.spot == null
                || this.capybara.isLeashed() || this.capybara.isPassenger() || this.capybara.getFirstPassenger() instanceof Player
                || !this.capybara.level().getBlockState(this.spot).is(CapybaraTags.MUD_BATH_SPOTS)) {
            return false;
        }
        if (this.wallowing) {
            // false as soon as something ends the activity from outside (hurt, interaction)
            return this.capybara.isWallowing() && this.wallowTicks < this.wallowDuration;
        }
        return !this.capybara.isBusy() && this.walkTicks < WALK_TIMEOUT;
    }

    @Override
    public void tick() {
        if (this.spot == null) return;
        if (!this.wallowing) {
            this.walkTicks++;
            double dx = this.spot.getX() + 0.5d - this.capybara.getX();
            double dz = this.spot.getZ() + 0.5d - this.capybara.getZ();
            double dy = this.capybara.getY() - (this.spot.getY() + 0.875d);
            if (dx * dx + dz * dz < 0.35d && Math.abs(dy) < 1.5d && standingOnBathBlock()) { // on the mud itself, not just beside it
                beginWallow();
            } else if (this.capybara.getNavigation().isDone()) {
                if (dx * dx + dz * dz < 9.0d) {
                    // the path ends at the mud's edge: take the last stretch straight onto the mud itself
                    this.capybara.getMoveControl().setWantedPosition(this.spot.getX() + 0.5d, this.spot.getY() + 1.0d, this.spot.getZ() + 0.5d, 0.8d);
                } else {
                    walkToSpot();
                }
            } else if (this.walkTicks % 40 == 0) {
                walkToSpot();
            }
            return;
        }
        this.wallowTicks++;
        this.capybara.getNavigation().stop();
        Vec3 motion = this.capybara.getDeltaMovement();
        this.capybara.setDeltaMovement(motion.x * 0.5d, motion.y, motion.z * 0.5d);
        RandomSource random = this.capybara.getRandom();
        if (this.wallowTicks % 6 == 0) {
            this.capybara.spawnMudParticles(Blocks.MUD, 3, 0.06d);
        }
        if (this.wallowTicks % 22 == 4) {
            this.capybara.playSound(SoundEvents.MUD_PLACE, 0.45f, 0.75f + random.nextFloat() * 0.35f);
        }
        if (this.wallowTicks % 60 == 25 && random.nextInt(4) != 0) {
            // mostly a contented hum, now and then the ordinary ambient call between them
            if (random.nextFloat() < 0.65f) {
                this.capybara.playSleepVoice(SoundRegistry.CAPYBARA_HAPPY.get(), 1.0f);
            } else {
                this.capybara.playAmbientSound();
            }
        }
        if (this.capybara.getMudStage() == Capybara.MUD_SPLASH && this.wallowTicks * 2 >= this.wallowDuration) {
            this.capybara.setMudStage(Capybara.MUD_WET);
        }
    }

    private void beginWallow() {
        this.wallowing = true;
        this.wallowTicks = 0;
        this.wallowDuration = 200 + this.capybara.getRandom().nextInt(240);
        this.capybara.getNavigation().stop();
        this.capybara.ejectMobPassengers(); // a rider hops off before the roll
        this.capybara.setActivity(CapybaraActivity.WALLOW);
        // every bath re-coats: fresh splash, and the colour of the mud it is rolling in now
        this.capybara.setMudTint(Capybara.mudTintFor(this.capybara.level().getBlockState(this.spot)));
        this.capybara.setMudStage(Capybara.MUD_SPLASH);
        this.capybara.playSound(SoundEvents.MUD_PLACE, 0.6f, 0.7f);
    }

    @Override
    public void stop() {
        this.capybara.getNavigation().stop();
        boolean completed = this.wallowing && this.wallowTicks >= this.wallowDuration;
        if (this.capybara.isWallowing()) {
            this.capybara.setActivity(CapybaraActivity.NONE);
        }
        if (this.wallowing) {
            // however long the bath lasted, whoever got muddy stays muddy; a full bath leaves the full coat
            if (completed || this.capybara.getMudStage() == Capybara.MUD_SPLASH && this.wallowTicks * 2 >= this.wallowDuration) {
                this.capybara.setMudStage(Capybara.MUD_WET);
            }
            if (completed) {
                this.capybara.onBathCompleted(); // comfort, a pup's growth, the one love roll
                this.capybara.boostSnoozing(2400); // a nap after the bath
            }
        }
        RandomSource random = this.capybara.getRandom();
        if (this.wallowing) {
            delay((this.capybara.isBaby() ? 2400 : 4800) + random.nextInt(this.capybara.isBaby() ? 2400 : 4800));
        } else {
            delay(400 + random.nextInt(400)); // the walk never reached the mud: try again soon
        }
        this.wallowing = false;
        this.spot = null;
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
