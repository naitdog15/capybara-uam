package com.temog.unnamedanimalmod.common.entity;

import com.temog.unnamedanimalmod.CapybaraTags;
import com.temog.unnamedanimalmod.CapybaraConfig;
import com.temog.unnamedanimalmod.CapybaraUAM;
import com.temog.unnamedanimalmod.common.EntityRegistry;
import com.temog.unnamedanimalmod.common.SoundRegistry;
import com.temog.unnamedanimalmod.common.entity.util.ai.CapybaraAnimalAttractionGoal;
import com.temog.unnamedanimalmod.common.entity.util.ai.CapybaraDailyGoal;
import com.temog.unnamedanimalmod.common.entity.util.ai.CapybaraFollowOwnerGoal;
import com.temog.unnamedanimalmod.common.entity.util.ai.CapybaraFollowParentGoal;
import com.temog.unnamedanimalmod.common.entity.util.ai.CapybaraMudBathGoal;
import com.temog.unnamedanimalmod.common.entity.util.ai.CapybaraPiggybackGoal;
import com.temog.unnamedanimalmod.common.entity.util.ai.CapybaraSnoutPerchGoal;
import com.temog.unnamedanimalmod.common.entity.util.ai.CapybaraSnoozeGoal;
import com.temog.unnamedanimalmod.common.entity.util.ai.CapybaraStrollGoal;
import com.temog.unnamedanimalmod.common.entity.util.ai.CapybaraTailChaseGoal;
import com.temog.unnamedanimalmod.common.entity.util.ai.CapybaraWaitForPupGoal;
import com.temog.unnamedanimalmod.common.entity.util.ai.CapybaraZoomiesGoal;
import com.temog.unnamedanimalmod.common.item.ArmorCrackiness;
import com.temog.unnamedanimalmod.common.item.CapybaraArmorItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.UUID;

public class Capybara extends TamableAnimal implements MenuProvider, Saddleable {
    // Baby uses explicit dimensions since EntityDimensions.withEyeHeight doesn't exist in 1.20.1
    public static final EntityDimensions BABY_DIMENSIONS = EntityDimensions.scalable(0.4f, 0.55f);

    public static final int CONTAINER_NONE = 0;
    public static final int CONTAINER_CHEST = 1;
    public static final int CONTAINER_ENDER_CHEST = 2;
    public static final int CONTAINER_SHULKER_BOX = 3;

    /**
     * Temporary NBT marker applied to a dropped chest-shell stack so external compat
     * (Building Bridges' variant-chest bridge) can identify a genuine shell drop
     * during the same-tick {@code EntityJoinLevelEvent}, independent of drop order
     * relative to cargo. Always stripped right after the entity joins the level
     * ({@link #dropShell}) — never observable once this method returns, whether or
     * not anything consumed it.
     */
    public static final String CONTAINER_SHELL_MARKER = "CapybaraContainerShell";

    public static final EntityDataAccessor<Integer> CONTAINER_TYPE =
            SynchedEntityData.defineId(Capybara.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> CHEST_COUNT =
            SynchedEntityData.defineId(Capybara.class, EntityDataSerializers.INT);
    // DyeColor#getId() ordinal, or -1 for the undyed shulker box
    public static final EntityDataAccessor<Integer> SHULKER_COLOR =
            SynchedEntityData.defineId(Capybara.class, EntityDataSerializers.INT);
    // The equipped armour as a full stack (durability + colour NBT included) so the
    // renderer can read crack level / variant straight from the synced data. The
    // ITEM_STACK serializer ships NBT for damageable items, and ItemStack has identity
    // equals — so always set a NEW copy after mutating, never mutate the stored stack.
    public static final EntityDataAccessor<ItemStack> ARMOR_ITEM =
            SynchedEntityData.defineId(Capybara.class, EntityDataSerializers.ITEM_STACK);
    public static final EntityDataAccessor<Boolean> SADDLED =
            SynchedEntityData.defineId(Capybara.class, EntityDataSerializers.BOOLEAN);

    // Rare albino variant: natural spawn in mangrove swamps (Vanilla Backport loaded) or swamps (not loaded), see finalizeSpawn
    public static final EntityDataAccessor<Boolean> ALBINO =
            SynchedEntityData.defineId(Capybara.class, EntityDataSerializers.BOOLEAN);

    // What the capybara is visibly busy with (CapybaraActivity ordinal), when that started (game time, so the
    // client animation and the server snore timing share one clock) and how muddy it is (MUD_* stage)
    public static final EntityDataAccessor<Byte> ACTIVITY =
            SynchedEntityData.defineId(Capybara.class, EntityDataSerializers.BYTE);
    public static final EntityDataAccessor<Integer> ACTIVITY_START =
            SynchedEntityData.defineId(Capybara.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Byte> MUD_STAGE =
            SynchedEntityData.defineId(Capybara.class, EntityDataSerializers.BYTE);
    /** Which mud the coat came from (MUD_TINT_*); the mud layer multiplies its overlay by that colour. */
    public static final EntityDataAccessor<Byte> MUD_TINT =
            SynchedEntityData.defineId(Capybara.class, EntityDataSerializers.BYTE);

    // True while the carried mob was airborne when it snapped on; synced because
    // positionRider() runs on both sides
    public static final EntityDataAccessor<Boolean> RIDER_FLYING =
            SynchedEntityData.defineId(Capybara.class, EntityDataSerializers.BOOLEAN);
    /** Entity id of the small mob perched on the snout (-1 = none). Synced: positionRider() runs on both sides. */
    public static final EntityDataAccessor<Integer> SNOUT_RIDER =
            SynchedEntityData.defineId(Capybara.class, EntityDataSerializers.INT);

    // Snout seat. Only mobs at most this big (live hitbox) fit: a capybara pup (0.4 x 0.55) and a Naturalist duckling
    // (0.3 x 0.5) do, an adult duck (0.6 x 1.0) does not.
    public static final double SNOUT_MAX_WIDTH = 0.45d;
    public static final double SNOUT_MAX_HEIGHT = 0.6d;
    /** Rider persistent-data flag: this passenger sits on the snout. Lives on the rider so a reload re-seats it. */
    public static final String SNOUT_SEAT_TAG = "capybara_uam_snout_seat";
    private static final int SNOUT_RIDE_MIN = 600;
    private static final int SNOUT_RIDE_SPREAD = 1200;
    // Adult head geometry copied from CapybaraModel (common code cannot read the client model): head pivot 10 px
    // forward of the body centre, seat 5.5 px above the pivot (head top) and 8 px forward (3 px back from the nose tip).
    // Pivot heights per pose are the model's headY values; scale 0.77 and the renderer's 1.501 offset turn px into blocks.
    private static final double MODEL_SCALE = 0.77d;
    private static final double HEAD_PIVOT_FORWARD_PX = 10.0d;
    private static final double SNOUT_UP_PX = 5.5d;
    private static final double SNOUT_FORWARD_PX = 8.0d;
    private static final double HEAD_Y_STAND = 4.5d;
    private static final double HEAD_Y_SIT = 10.5d;
    private static final double HEAD_Y_SNOOZE = 13.4d;
    private static final double HEAD_PITCH_SNOOZE = 0.52d;
    private static final double HEAD_YAW_SNOOZE = 0.30d;
    private static final double HEAD_Y_WALLOW = 11.2d;
    private static final double HEAD_PITCH_WALLOW = -0.12d;
    /** Renderer's wallow drop (CapybaraRenderer: 0.04 + 0.23 eased over 12 ticks, in 0.77-scaled units). */
    private static final double WALLOW_DROP_BASE = 0.04d;
    private static final double WALLOW_DROP = 0.23d;
    /**
     * Fraction of the rider's own height sunk into the head: the legs disappear into the fur so the rider reads as
     * sitting (tucked down) rather than standing on the nose.
     */
    private static final double SNOUT_SIT_FRACTION = 0.3d;
    /** Wallow pose body drop (bodyY 17.9 vs standing 11.0 px, scaled), before the mud sink. */
    private static final double WALLOW_BACK_SINK = 6.9d * MODEL_SCALE / 16.0d;
    private long snoutRideUntil;

    protected SimpleContainer inventory;

    // How long (in ticks) a dismount of this capybara's rider is vetoed
    // (CapybaraMountEvents) right after a Shift+click mount — see the comment on
    // the startRiding() call in mobInteract for why this exists.
    private static final int MOUNT_GRACE_TICKS = 15;
    private int mountGraceTicks;

    // Mob riding (FX-24a). BACK_HEIGHT is the model's back surface (~0.96) sunk a little,
    // measured from the capybara's feet before the rider's own getMyRidingOffset() is added.
    private static final double BACK_HEIGHT = 0.8d;
    private static final double FLYER_SINK = 0.15d;
    private static final double LYING_SINK = 0.28d;
    public static final int MOB_REBOARD_COOLDOWN = 600;
    private static final int DISMOUNT_CHECK_INTERVAL = 20;
    private static final int DISMOUNT_CAPY_ROLL = 10;
    /** Persistent-data key (game time) before which a mob that left a capybara won't snap back on. */
    public static final String REBOARD_TAG = "capybara_uam_reboard_at";

    public Capybara(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new PanicGoal(this, 2.0d));
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(3, new BreedGoal(this, 1.0d));
        // 1.20.1 TemptGoal takes Ingredient, not Predicate<ItemStack>
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.25d, Ingredient.merge(java.util.List.of(
                Ingredient.of(CapybaraTags.CAPYBARA_FOOD), Ingredient.of(CapybaraTags.CAPYBARA_BREEDING_FOOD))), false));
        this.goalSelector.addGoal(5, new CapybaraFollowParentGoal(this, 1.25d));
        this.goalSelector.addGoal(5, new CapybaraWaitForPupGoal(this));
        this.goalSelector.addGoal(6, new CapybaraFollowOwnerGoal(this, 1.0d, 10.0f, 2.0f, false, 24.0f));
        // Mud baths outrank following the owner (5 < 6): a tamed capybara that is not sitting or leashed still bathes
        // while it trails its owner, and once started the bath is not cut short by the follow goal. Naps and (pups only)
        // play stay at the follow priority, so a pet far from its owner keeps heading home before those start.
        this.goalSelector.addGoal(5, new CapybaraMudBathGoal(this));
        this.goalSelector.addGoal(6, new CapybaraSnoozeGoal(this));
        this.goalSelector.addGoal(6, new CapybaraPiggybackGoal(this));
        this.goalSelector.addGoal(6, new CapybaraSnoutPerchGoal(this));
        this.goalSelector.addGoal(6, new CapybaraTailChaseGoal(this));
        this.goalSelector.addGoal(6, new CapybaraZoomiesGoal(this));
        // Own wander goal: vanilla's never runs for a mob that is carrying a rider
        this.goalSelector.addGoal(7, new CapybaraStrollGoal(this, 1.0d));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.goalSelector.addGoal(9, new CapybaraAnimalAttractionGoal(this));
    }

    // 1.20.1 uses no-arg defineSynchedData; entityData.define() called directly
    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(CONTAINER_TYPE, CONTAINER_NONE);
        this.entityData.define(CHEST_COUNT, 0);
        this.entityData.define(SHULKER_COLOR, -1);
        this.entityData.define(ARMOR_ITEM, ItemStack.EMPTY);
        this.entityData.define(SADDLED, false);
        this.entityData.define(ALBINO, false);
        this.entityData.define(RIDER_FLYING, false);
        this.entityData.define(SNOUT_RIDER, -1);
        this.entityData.define(ACTIVITY, (byte) 0);
        this.entityData.define(ACTIVITY_START, 0);
        this.entityData.define(MUD_STAGE, (byte) 0);
        this.entityData.define(MUD_TINT, (byte) 0);
    }

    public boolean isAlbino() {
        return entityData.get(ALBINO);
    }

    public void setAlbino(boolean albino) {
        entityData.set(ALBINO, albino);
    }

    // ---- Activities (mud bath, snooze, tail chase), the mud coat and the pup's family -------------------

    public static final int MUD_NONE = 0;
    public static final int MUD_SPLASH = 1;
    public static final int MUD_WET = 2;
    public static final int MUD_DRY = 3;
    private static final int SPLASH_TICKS = 1200;
    private static final int WET_TICKS = 4800;
    private static final int DRY_TICKS = 9600;
    /** Ticks the current splash/wet/dry coat has left, server side; saved so a reload keeps the mud. */
    private int mudTicks;
    /** Completed mud baths so far: the comfort that makes love after a bath likelier. */
    private int bathComfort;
    /** True once a bath has put this capybara in love at least once in its life (the chance then never drops below 65%). */
    private boolean loveWon;
    /** Game time before which a bath cannot roll for love again (the love-roll cooldown; the bath cooldown is separate). */
    private long nextLoveRoll;
    private int washTicks;
    /** Dozes off sooner for a while after a bath (a warm, full capybara is a sleepy capybara). */
    private int snoozeBoost;
    /** The adult a pup treats as its parent: the one that bred it, else the first one it adopts. */
    @Nullable
    private UUID familyParent;
    /** Set by a pup that is heading for an adult's back so the adult waits for it. */
    @Nullable
    private Capybara boardTarget;
    private long piggybackUntil;
    @Nullable
    private Capybara nearestAdult;
    private long nearestAdultCheckedAt = Long.MIN_VALUE / 2;

    public CapybaraActivity getActivity() {
        return CapybaraActivity.byId(entityData.get(ACTIVITY));
    }

    public void setActivity(CapybaraActivity activity) {
        if (getActivity() != activity) {
            entityData.set(ACTIVITY, (byte) activity.ordinal());
            entityData.set(ACTIVITY_START, (int) this.level().getGameTime());
        }
    }

    /** Game time (as an int) at which the current activity began: the animation and snore clock. */
    public int getActivityStart() {
        return entityData.get(ACTIVITY_START);
    }

    /** True while one of the optional daily-life goals (bath, nap, pup play) is running. */
    public boolean isRunningDailyGoal() {
        return this.goalSelector.getRunningGoals().anyMatch(wrapped -> wrapped.getGoal() instanceof CapybaraDailyGoal);
    }

    public boolean isBusy() {
        return getActivity() != CapybaraActivity.NONE;
    }

    public boolean isWallowing() {
        return getActivity() == CapybaraActivity.WALLOW;
    }

    public boolean isSnoozing() {
        return getActivity() == CapybaraActivity.SNOOZE;
    }

    public boolean isTailChasing() {
        return getActivity() == CapybaraActivity.TAIL_CHASE;
    }

    /** Vanilla-grey mud (the overlays as painted), warm brown mud, cool blue-grey mud. */
    public static final int MUD_TINT_VANILLA = 0;
    public static final int MUD_TINT_BROWN = 1;
    public static final int MUD_TINT_COOL = 2;

    /** Which coat colour a bath in this block leaves: modded browns and blue-greys get a tinted overlay, anything else is vanilla. */
    public static int mudTintFor(BlockState state) {
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(state.getBlock());
        if (id == null) return MUD_TINT_VANILLA;
        return switch (id.toString()) {
            case "regions_unexplored:peat_mud", "regions_unexplored:silt_mud", "thedunes:rich_silt", "thedunes:rooted_silt" -> MUD_TINT_BROWN;
            case "deep_aether:aether_mud", "deep_aether:muddy_yagroot_roots" -> MUD_TINT_COOL;
            default -> MUD_TINT_VANILLA;
        };
    }

    public int getMudTint() {
        return entityData.get(MUD_TINT);
    }

    public void setMudTint(int tint) {
        entityData.set(MUD_TINT, (byte) Mth.clamp(tint, MUD_TINT_VANILLA, MUD_TINT_COOL));
    }

    public int getMudStage() {
        return entityData.get(MUD_STAGE);
    }

    public void setMudStage(int stage) {
        int clamped = Mth.clamp(stage, MUD_NONE, MUD_DRY);
        entityData.set(MUD_STAGE, (byte) clamped);
        if (clamped == MUD_NONE) entityData.set(MUD_TINT, (byte) MUD_TINT_VANILLA);
        if (clamped == MUD_NONE || clamped == MUD_SPLASH) this.washTicks = 0; // a fresh coat starts dry
        this.mudTicks = switch (clamped) {
            case MUD_SPLASH -> SPLASH_TICKS;
            case MUD_WET -> WET_TICKS + this.random.nextInt(1200);
            case MUD_DRY -> DRY_TICKS + this.random.nextInt(2400);
            default -> 0;
        };
    }

    private static final float LOVE_BASE = 0.01f;
    private static final float LOVE_STEP = (0.65f - 0.01f) / 11.0f; // the 1st bath rolls 1%, the 12th rolls 65%
    private static final float LOVE_FLOOR_AFTER_WIN = 0.65f;
    private static final float LOVE_CAP_AFTER_WIN = 0.90f;
    private static final int LOVE_ROLL_COOLDOWN = 12000; // 10 minutes, plus up to 2 more
    private static final int LOVE_TICKS = 1200; // a minute in love to find a partner

    /** Hook for a pup age lock (golden dandelion): honoured when the flag is present; nothing in this pack sets it yet. */
    public boolean isAgeLocked() {
        return this.getPersistentData().getBoolean("AgeLocked");
    }

    /** Chance (0..1) that finishing a bath now puts this capybara in love; grows with every bath. */
    public float bathLoveChance() {
        float grown = LOVE_BASE + LOVE_STEP * this.bathComfort;
        return this.loveWon ? Mth.clamp(grown, LOVE_FLOOR_AFTER_WIN, LOVE_CAP_AFTER_WIN) : Math.min(grown, LOVE_FLOOR_AFTER_WIN);
    }

    /**
     * Called once when a bath runs its full length (never per tick). A pup grows a minute; an adult builds comfort and,
     * unless it is on a breeding or love-roll cooldown or already in love, rolls once for love.
     */
    public void onBathCompleted() {
        if (this.level().isClientSide) return;
        float chance = bathLoveChance(); // comfort before this bath
        if (this.bathComfort < 1000) this.bathComfort++;
        if (isBaby()) {
            if (!isAgeLocked()) this.ageUp(60);
            return;
        }
        long now = this.level().getGameTime();
        if (!CapybaraConfig.mudBathLove || this.getAge() != 0 || isInLove() || now < this.nextLoveRoll) {
            return; // on a cooldown it still bathed, it just is not in the mood
        }
        this.nextLoveRoll = now + LOVE_ROLL_COOLDOWN + this.random.nextInt(2400);
        if (this.random.nextFloat() < chance) {
            this.loveWon = true;
            this.setInLoveTime(LOVE_TICKS);
            this.level().broadcastEntityEvent(this, (byte) 18); // hearts
            playSleepVoice(SoundRegistry.CAPYBARA_HAPPY.get(), 1.0F); // and a happy hum
        }
    }

    public void boostSnoozing(int ticks) {
        this.snoozeBoost = ticks;
    }

    public boolean isSnoozeBoosted() {
        return this.snoozeBoost > 0;
    }

    public void setBoardTarget(@Nullable Capybara adult) {
        this.boardTarget = adult;
    }

    @Nullable
    public Capybara getBoardTarget() {
        return this.boardTarget;
    }

    public void setPiggybackUntil(long gameTime) {
        this.piggybackUntil = gameTime;
    }

    /** A pup that chose to ride its parent and has not had enough yet. */
    public boolean isPiggybacking() {
        return this.piggybackUntil > this.level().getGameTime();
    }

    /** Plays a sleep sound at this capybara's own voice pitch (pups higher, albinos a little lower). */
    public void playSleepVoice(SoundEvent sound, float volume) {
        this.playSound(sound, volume, this.getVoicePitch() * (isAlbino() ? 0.93F : 1.0F));
    }

    /**
     * The adult a pup belongs to, within {@code range} blocks: its recorded parent when that one is around,
     * otherwise the nearest adult, which the pup then adopts as parent when it has none yet. Null for adults.
     */
    @Nullable
    public Capybara findFamilyAdult(double range) {
        if (!isBaby() || !(this.level() instanceof ServerLevel serverLevel)) {
            return null;
        }
        if (this.familyParent != null && serverLevel.getEntity(this.familyParent) instanceof Capybara parent
                && parent.isAlive() && !parent.isBaby() && parent.distanceToSqr(this) <= range * range) {
            return parent;
        }
        long now = serverLevel.getGameTime();
        if (now >= this.nearestAdultCheckedAt + 20L || this.nearestAdult != null && !this.nearestAdult.isAlive()) {
            // One scan per second serves every goal; 16 blocks is the widest range any of them asks for
            this.nearestAdultCheckedAt = now;
            this.nearestAdult = null;
            double bestDist = 16.0d * 16.0d;
            for (Capybara other : serverLevel.getEntitiesOfClass(Capybara.class,
                    getBoundingBox().inflate(16.0d, 8.0d, 16.0d), c -> c != this && !c.isBaby() && c.isAlive())) {
                double dist = other.distanceToSqr(this);
                if (dist < bestDist) {
                    bestDist = dist;
                    this.nearestAdult = other;
                }
            }
            if (this.nearestAdult != null && this.familyParent == null) {
                this.familyParent = this.nearestAdult.getUUID();
            }
        }
        return this.nearestAdult != null && this.nearestAdult.distanceToSqr(this) <= range * range ? this.nearestAdult : null;
    }

    /** Server tick: the mud coat dries (splash -> wet -> dry -> clean) and washes off in water and rain. */
    private void tickMud() {
        if (this.level().isClientSide) return;
        if (this.snoozeBoost > 0) this.snoozeBoost--;
        int stage = getMudStage();
        if (stage == MUD_NONE || isWallowing()) return;

        if (isInWaterOrBubble()) {
            if (++this.washTicks >= 60) {
                washOffMud();
                return;
            }
        } else if (this.washTicks > 0) {
            this.washTicks--;
        }

        this.mudTicks -= this.level().isRainingAt(this.blockPosition()) ? 4 : 1;
        if (this.mudTicks <= 0) {
            if (stage == MUD_SPLASH) {
                setMudStage(MUD_WET);
            } else if (stage == MUD_WET) {
                setMudStage(MUD_DRY);
            } else {
                if (stage == MUD_DRY) spawnMudParticles(Blocks.PACKED_MUD, 12, 0.05d);
                setMudStage(MUD_NONE);
            }
            return;
        }
        if (this.level() instanceof ServerLevel serverLevel && this.tickCount % 10 == 0
                && this.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4d) {
            if (stage == MUD_WET) {
                serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MUD.defaultBlockState()),
                        getX(), getY() + 0.15d, getZ(), 1, 0.25d, 0.05d, 0.25d, 0.02d);
            } else if (stage == MUD_DRY && this.tickCount % 30 == 0) {
                serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_MUD.defaultBlockState()),
                        getX(), getY() + 0.4d, getZ(), 2, 0.3d, 0.2d, 0.3d, 0.02d);
            }
        }
    }

    private void washOffMud() {
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 0.6d, getZ(), 14, 0.4d, 0.3d, 0.4d, 0.1d);
        }
        this.playSound(SoundEvents.GENERIC_SPLASH, 0.3f, 1.3f);
        this.washTicks = 0;
        setMudStage(MUD_NONE);
    }

    /** Server-side burst of block-textured particles around the body. */
    public void spawnMudParticles(Block block, int count, double speed) {
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, block.defaultBlockState()),
                    getX(), getY() + 0.3d, getZ(), count, 0.4d, 0.2d, 0.4d, speed);
        }
    }

    // Lazily cached: ModList is populated long before any spawning happens
    private static Boolean vanillaBackportLoaded;

    private static boolean isVanillaBackportLoaded() {
        if (vanillaBackportLoaded == null) {
            vanillaBackportLoaded = ModList.get().isLoaded("vanillabackport");
        }
        return vanillaBackportLoaded;
    }

    // Only natural/chunk-generation spawns can roll albino, and only in one biome: the
    // mangrove swamp when Vanilla Backport is loaded, the regular swamp otherwise (matching
    // the capybara biome modifiers). Spawn eggs, commands and other biomes never do
    // ({Albino:1b} NBT still works via /summon).
    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType,
                                        @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        if ((spawnType == MobSpawnType.NATURAL || spawnType == MobSpawnType.CHUNK_GENERATION)
                && level.getBiome(this.blockPosition()).is(isVanillaBackportLoaded() ? Biomes.MANGROVE_SWAMP : Biomes.SWAMP)
                && this.random.nextInt(Math.max(1, CapybaraConfig.albinoSpawnChance)) == 0) {
            setAlbino(true);
        }
        return super.finalizeSpawn(level, difficulty, spawnType, spawnData, dataTag);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 14.0d)
                .add(Attributes.MOVEMENT_SPEED, 0.2d);
    }

    public static boolean checkCapybaraSpawnRules(
            EntityType<? extends Animal> animal, LevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random
    ) {
        return level.getBlockState(pos.below()).is(CapybaraTags.CAPYBARAS_SPAWN_ON) && isBrightEnoughToSpawn(level, pos);
    }

    @Override
    protected float getBlockSpeedFactor() {
        return 0.65f;
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        // Animal.mobInteract uses this for breeding and baby growth: only the breeding foods (cookie, glistering melon);
        // melon heals and tames through the CAPYBARA_FOOD branches in mobInteract
        return itemStack.is(CapybaraTags.CAPYBARA_BREEDING_FOOD);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        if (isSnoozing()) {
            return null; // asleep: the snore (played by the snooze goal) is the only voice
        }
        if (isBaby()) {
            return isAlbino() ? SoundRegistry.CAPYBARA_ALBINO_PUP_AMBIENT.get() : SoundRegistry.CAPYBARA_PUP_AMBIENT.get();
        }
        return isAlbino() ? SoundRegistry.CAPYBARA_ALBINO_AMBIENT.get() : SoundRegistry.CAPYBARA_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        if (isBaby()) {
            return isAlbino() ? SoundRegistry.CAPYBARA_ALBINO_PUP_HURT.get() : SoundRegistry.CAPYBARA_PUP_HURT.get();
        }
        return isAlbino() ? SoundRegistry.CAPYBARA_ALBINO_HURT.get() : SoundRegistry.CAPYBARA_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        if (isBaby()) {
            return isAlbino() ? SoundRegistry.CAPYBARA_ALBINO_PUP_DEATH.get() : SoundRegistry.CAPYBARA_PUP_DEATH.get();
        }
        return isAlbino() ? SoundRegistry.CAPYBARA_ALBINO_DEATH.get() : SoundRegistry.CAPYBARA_DEATH.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        if (this.isBaby()) {
            // Pup steps: quieter and higher (explicit pitch, so no voice-pitch boost to compensate)
            this.playSound(SoundEvents.COW_STEP, 0.06f, 1.2f);
        } else {
            this.playSound(SoundEvents.COW_STEP, 0.15f, 1.0f);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isInvulnerableTo(source)) {
            return false;
        } else {
            Entity entity = source.getEntity();
            this.setOrderedToSit(false);
            if (!this.level().isClientSide && isBusy()) {
                setActivity(CapybaraActivity.NONE); // being hurt ends any nap, bath or game
            }
            if (entity != null && !(entity instanceof Player) && !(entity instanceof AbstractArrow)) {
                amount = (amount + 1.0f) / 2.0f;
            }
            return super.hurt(source, amount);
        }
    }

    /**
     * Vanilla 1.20.5 wolf-armor protection model: equipped armour absorbs 100% of any
     * damage that doesn't bypass it, taking the amount as durability loss instead —
     * the capybara itself takes nothing until the armour breaks. Interception happens
     * here (not in {@link #hurt}) so it runs exactly once per applied damage event,
     * after invulnerability/owner checks and the capybara's damage-halving quirk.
     */
    @Override
    protected void actuallyHurt(DamageSource source, float amount) {
        if (this.level().isClientSide || !canArmorAbsorb(source)) {
            super.actuallyHurt(source, amount);
            return;
        }
        ItemStack armor = getArmorItem().copy();
        ArmorCrackiness before = ArmorCrackiness.of(armor);
        // Plain ceil, vanilla wolf parity: a 0-damage hit (e.g. snowball) is absorbed
        // without costing durability.
        armor.hurtAndBreak(Mth.ceil(amount), this, c -> { });
        this.playSound(SoundEvents.TURTLE_EGG_CRACK, 0.8f, 0.8f + this.random.nextFloat() * 0.4f);
        if (armor.isEmpty()) {
            breakArmor();
        } else {
            setArmorItem(armor);
            if (ArmorCrackiness.of(armor) != before) {
                this.playSound(SoundEvents.TURTLE_EGG_BREAK, 0.9f, 0.9f + this.random.nextFloat() * 0.2f);
            }
        }
    }

    private boolean canArmorAbsorb(DamageSource source) {
        return hasArmor() && !source.is(CapybaraTags.BYPASSES_CAPYBARA_ARMOR);
    }

    private void breakArmor() {
        ItemStack broken = getArmorItem();
        setArmorItem(ItemStack.EMPTY);
        this.playSound(SoundEvents.ITEM_BREAK, 1.0f, 1.0f);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, broken),
                    getX(), getY(0.6), getZ(), 12, 0.2, 0.2, 0.2, 0.05);
        }
    }

    public ItemStack getArmorItem() {
        return entityData.get(ARMOR_ITEM);
    }

    public void setArmorItem(ItemStack stack) {
        entityData.set(ARMOR_ITEM, stack);
    }

    public boolean hasArmor() {
        return getArmorItem().getItem() instanceof CapybaraArmorItem;
    }

    @Override
    public boolean isSaddled() {
        return entityData.get(SADDLED);
    }

    public void setSaddled(boolean saddled) {
        entityData.set(SADDLED, saddled);
    }

    @Override
    public boolean isSaddleable() {
        return this.isAlive() && this.isTame() && !this.isBaby();
    }

    @Override
    public void equipSaddle(@Nullable SoundSource soundSource) {
        setSaddled(true);
        if (soundSource != null) {
            this.playSound(SoundEvents.PIG_SADDLE, 0.5f, 1.0f);
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Item item = stack.getItem();

        // Match vanilla tameable interaction prediction. Returning PASS for these
        // on the client prevents the interaction packet from reaching the server,
        // which made server-only commands and armour equipping appear inert.
        if (this.level().isClientSide) {
            boolean canInteract = this.isTame()
                    || stack.is(CapybaraTags.CAPYBARA_FOOD) && !this.isTame();
            return canInteract ? InteractionResult.CONSUME : super.mobInteract(player, hand);
        }

        // Hands-on interaction rouses a napping or bathing capybara first
        if (isBusy()) {
            setActivity(CapybaraActivity.NONE);
        }

        // Heal tamed capybara with food
        if (this.isTame() && stack.is(CapybaraTags.CAPYBARA_FOOD) && this.getHealth() < this.getMaxHealth()) {
            if (!player.getAbilities().instabuild) stack.shrink(1);
            FoodProperties food = item.getFoodProperties();
            this.heal(food != null ? food.getNutrition() : 2);
            return InteractionResult.SUCCESS;
        }

        // Try to tame with capybara food
        if (stack.is(CapybaraTags.CAPYBARA_FOOD) && !isTame()) {
            if (this.random.nextInt(3) == 0 && !ForgeEventFactory.onAnimalTame(this, player)) {
                this.tame(player);
                this.navigation.stop();
                this.setTarget(null);
                this.setOrderedToSit(true);
                this.level().broadcastEntityEvent(this, (byte) 7);
            } else {
                this.level().broadcastEntityEvent(this, (byte) 6);
            }
            if (!player.getAbilities().instabuild) stack.shrink(1);
            return InteractionResult.SUCCESS;
        }

        if (this.isTame() && !this.isBaby()) {
            // Shears: container removal keeps its pre-armour priority; a second
            // use sheds the armour, and a third (or an otherwise bare capybara)
            // sheds the saddle, wolf-style — one piece at a time.
            if (item == Items.SHEARS) {
                if (getContainerType() != CONTAINER_NONE) {
                    removeContainer(player, stack, hand);
                    return InteractionResult.SUCCESS;
                }
                if (hasArmor() && this.isOwnedBy(player)) {
                    removeArmor(player, stack, hand);
                    return InteractionResult.SUCCESS;
                }
                if (isSaddled() && this.isOwnedBy(player)) {
                    removeSaddle(player, stack, hand);
                    return InteractionResult.SUCCESS;
                }
            }

            // Capybara armour: owner-only, one piece at a time (shear it off to swap),
            // mirroring wolf armour. Non-owners and an already-armoured capybara fall
            // through to the remaining interactions (ultimately a no-op PASS).
            if (item instanceof CapybaraArmorItem && this.isOwnedBy(player) && !hasArmor()) {
                equipArmor(player, stack);
                return InteractionResult.SUCCESS;
            }

            // Bricks repair armour in standalone 1.20.1; an available armadillo-scute
            // tag replaces bricks when a vanilla backport or another mod supplies it.
            // Undamaged armour consumes nothing (falls through).
            if (CapybaraArmorItem.isRepairMaterial(stack) && hasArmor() && this.isOwnedBy(player)
                    && getArmorItem().isDamaged()) {
                repairArmor(player, stack);
                return InteractionResult.SUCCESS;
            }

            // Saddle in hand: equip it. Mounting itself never requires a saddle — this
            // only gates whether a rider can steer (see getControllingPassenger()).
            if (stack.is(Items.SADDLE) && isSaddleable() && !isSaddled() && this.isOwnedBy(player)) {
                equipSaddle(player, stack);
                return InteractionResult.SUCCESS;
            }

            // Chest / ender chest / shulker box in hand: equip it (a capybara already
            // being ridden can't have a container attached, and vice versa)
            if (!isRiddenByPlayer() && equipContainer(player, stack)) {
                return InteractionResult.SUCCESS;
            }

            // Preserve breeding, baby growth, leads, spawn eggs, and other vanilla
            // mob interactions before applying Capybara command/riding fallbacks.
            InteractionResult interactionResult = super.mobInteract(player, hand);
            if (interactionResult.consumesAction()) {
                return interactionResult;
            }

            // A recognized management item that cannot currently act should remain
            // a no-op instead of unexpectedly commanding or mounting the capybara.
            if (isConflictingInteractionItem(stack)) {
                return interactionResult;
            }

            // Only the owner can command or ride a tamed capybara.
            if (!this.isOwnedBy(player)) {
                return interactionResult;
            }

            // Shift-use opens fitted storage; an unladen capybara is mounted.
            if (player.isCrouching()) {
                if (getContainerType() != CONTAINER_NONE) {
                    player.openMenu(this);
                    return InteractionResult.SUCCESS;
                }
                if (!isRiddenByPlayer()) {
                    this.setOrderedToSit(false);
                    ejectMobPassengers(); // a carried mob makes room for its owner
                    // Entity#canRide() refuses to mount a sneaking player (it's the
                    // same isShiftKeyDown() flag vanilla's own Player#rideTick() reads
                    // to auto-dismount), and our mount gesture requires sneaking to
                    // trigger at all — so the plain startRiding() call always failed
                    // silently. Force past that gate. Clearing the flag alone isn't
                    // enough in practice — establishing the vehicle link appears to
                    // make the client re-report the still-held sneak key as a fresh
                    // press, re-setting the server's flag right back to true — so also
                    // open a short grace window (see tick()/isInMountGracePeriod())
                    // during which CapybaraMountEvents vetoes any dismount of this
                    // rider outright, regardless of how many times the flag flips.
                    if (player.startRiding(this, true)) {
                        player.setShiftKeyDown(false);
                        this.mountGraceTicks = MOUNT_GRACE_TICKS;
                    }
                    return InteractionResult.SUCCESS;
                }
                return interactionResult;
            }

            // A laden capybara's Shift+RMB is claimed by opening its storage (above),
            // so it has no other path to the Shift-mount gesture — plain click mounts
            // it instead. Not crouching here, so canRide()'s sneak-gate isn't in play:
            // no force/grace-period hack needed, unlike the Shift-mount branch above.
            if (getContainerType() != CONTAINER_NONE && !isRiddenByPlayer()) {
                this.setOrderedToSit(false);
                ejectMobPassengers();
                player.startRiding(this);
                return InteractionResult.SUCCESS;
            }

            // Normal use — empty hand or any otherwise non-interactive held item —
            // commands sit/stand, vanilla tamed-animal style.
            toggleOrderedSit();
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    private boolean isConflictingInteractionItem(ItemStack stack) {
        Item item = stack.getItem();
        return stack.is(CapybaraTags.CAPYBARA_FOOD)
                || stack.is(CapybaraTags.CAPYBARA_BREEDING_FOOD)
                || item instanceof CapybaraArmorItem
                || item == Items.SHEARS
                || item == Items.SADDLE
                || CapybaraArmorItem.isRepairMaterial(stack)
                || item == Items.NAME_TAG
                || isContainerItem(item);
    }

    private static boolean isContainerItem(Item item) {
        return item == Items.CHEST
                || item == Items.ENDER_CHEST
                || item instanceof BlockItem blockItem && blockItem.getBlock() instanceof ShulkerBoxBlock;
    }

    private void toggleOrderedSit() {
        this.setOrderedToSit(!this.isOrderedToSit());
        this.jumping = false;
        this.navigation.stop();
        this.setTarget(null);
    }

    /**
     * Consumes a held chest/ender chest/shulker box and equips it, or upgrades an
     * equipped single chest to a double chest. Holding a container of a different
     * category than the equipped one (or a different-colored shulker box) first
     * drops the old container + its contents, then equips the new one — a swap.
     * Returns false if the held item or current container state doesn't allow it
     * (caller falls through to other behavior).
     */
    private boolean equipContainer(Player player, ItemStack stack) {
        Item item = stack.getItem();

        if (shouldSwapContainer(item)) {
            dropAndClearContainer(); // container is NONE afterwards; the chain below re-equips
        }

        if (item == Items.CHEST && getContainerType() == CONTAINER_NONE) {
            setContainerType(CONTAINER_CHEST);
            setChestCount(1);
            createInventory();
        } else if (item == Items.CHEST && getContainerType() == CONTAINER_CHEST && getChestCount() == 1) {
            setChestCount(2);
            createInventory();
        } else if (item == Items.ENDER_CHEST && getContainerType() == CONTAINER_NONE) {
            setContainerType(CONTAINER_ENDER_CHEST);
        } else if (getContainerType() == CONTAINER_NONE && item instanceof BlockItem blockItem
                && blockItem.getBlock() instanceof ShulkerBoxBlock) {
            setContainerType(CONTAINER_SHULKER_BOX);
            DyeColor color = ShulkerBoxBlock.getColorFromItem(item);
            setShulkerColor(color == null ? -1 : color.getId());
            createInventory();
            loadShulkerContents(stack);
        } else {
            return false;
        }

        if (!player.getAbilities().instabuild) stack.shrink(1);
        this.playSound(SoundEvents.ARMOR_EQUIP_LEATHER, 1.0f, 1.0f);
        return true;
    }

    /**
     * True when the held container item should replace the equipped one: any
     * cross-category exchange (chest ↔ ender chest ↔ shulker box) or a shulker box
     * of a different color. Same-category chests are NOT a swap — they route to the
     * double-chest upgrade — and an identical container is a no-op.
     */
    private boolean shouldSwapContainer(Item item) {
        int type = getContainerType();
        if (type == CONTAINER_NONE) return false;
        if (item == Items.CHEST) {
            return type == CONTAINER_ENDER_CHEST || type == CONTAINER_SHULKER_BOX;
        }
        if (item == Items.ENDER_CHEST) {
            return type != CONTAINER_ENDER_CHEST;
        }
        if (item instanceof BlockItem blockItem && blockItem.getBlock() instanceof ShulkerBoxBlock) {
            if (type != CONTAINER_SHULKER_BOX) return true;
            DyeColor color = ShulkerBoxBlock.getColorFromItem(item);
            return (color == null ? -1 : color.getId()) != getShulkerColor();
        }
        return false;
    }

    /**
     * Drops the equipped container item(s) + inventory contents and resets all
     * container state. Public so external compat (e.g. Building Bridges' variant
     * chest bridge) can perform swaps through the same path.
     */
    public void dropAndClearContainer() {
        dropContainerItem();
        setContainerType(CONTAINER_NONE);
        setChestCount(0);
        setShulkerColor(-1);
        this.inventory = null;
    }

    private void removeContainer(Player player, ItemStack shears, InteractionHand hand) {
        dropAndClearContainer();
        shears.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        this.playSound(SoundEvents.SHEEP_SHEAR, 1.0f, 1.0f);
    }

    private void equipArmor(Player player, ItemStack stack) {
        setArmorItem(stack.copyWithCount(1));
        if (!player.getAbilities().instabuild) stack.shrink(1);
        this.playSound(SoundEvents.ARMOR_EQUIP_TURTLE, 1.0f, 1.0f);
    }

    private void removeArmor(Player player, ItemStack shears, InteractionHand hand) {
        // Drop a copy first, then clear — durability + colour ride along in the stack NBT
        this.spawnAtLocation(getArmorItem().copy());
        setArmorItem(ItemStack.EMPTY);
        shears.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        this.playSound(SoundEvents.SHEEP_SHEAR, 1.0f, 1.0f);
    }

    private void repairArmor(Player player, ItemStack repairMaterial) {
        ItemStack repaired = getArmorItem().copy();
        repaired.setDamageValue(Math.max(0, repaired.getDamageValue() - CapybaraArmorItem.REPAIR_PER_USE));
        setArmorItem(repaired);
        if (!player.getAbilities().instabuild) repairMaterial.shrink(1);
        this.playSound(SoundEvents.ARMOR_EQUIP_TURTLE, 1.0f, 1.0f);
    }

    private void equipSaddle(Player player, ItemStack stack) {
        equipSaddle(SoundSource.NEUTRAL);
        if (!player.getAbilities().instabuild) stack.shrink(1);
        // Mount gesture differs depending on whether storage is fitted (that always
        // claims Shift+RMB), so the hint reflects whichever gesture actually applies.
        Component hint = getContainerType() != CONTAINER_NONE
                ? Component.translatable("entity.capybara_uam.capybara.mount_hint.laden")
                : Component.translatable("entity.capybara_uam.capybara.mount_hint.unladen");
        player.displayClientMessage(hint, true);
    }

    private void removeSaddle(Player player, ItemStack shears, InteractionHand hand) {
        this.spawnAtLocation(new ItemStack(Items.SADDLE));
        setSaddled(false);
        shears.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        this.playSound(SoundEvents.SHEEP_SHEAR, 1.0f, 1.0f);
    }

    private void dropContainerItem() {
        switch (getContainerType()) {
            case CONTAINER_CHEST -> {
                for (int c = 0; c < getChestCount(); c++) dropShell(Items.CHEST);
                dropInventoryContents();
            }
            case CONTAINER_ENDER_CHEST -> this.spawnAtLocation(Items.ENDER_CHEST);
            case CONTAINER_SHULKER_BOX -> this.spawnAtLocation(buildShulkerItemStack());
            default -> {
            }
        }
    }

    /**
     * Drops a single chest-shell item, marked with {@link #CONTAINER_SHELL_MARKER}
     * for the duration of the drop so external compat can distinguish it from cargo
     * that happens to also be a plain chest. The marker is applied before the entity
     * joins the level (so it's visible to same-tick {@code EntityJoinLevelEvent}
     * listeners) and stripped immediately after {@link #spawnAtLocation} returns —
     * by then any listener has already run synchronously, so this is safe whether or
     * not anything consumed the marker (including when Building Bridges isn't loaded
     * at all).
     */
    private void dropShell(Item item) {
        ItemStack shell = new ItemStack(item);
        shell.getOrCreateTag().putBoolean(CONTAINER_SHELL_MARKER, true);
        ItemEntity dropped = this.spawnAtLocation(shell);
        if (dropped != null) {
            ItemStack stack = dropped.getItem();
            CompoundTag tag = stack.getTag();
            if (tag != null) {
                tag.remove(CONTAINER_SHELL_MARKER);
                if (tag.isEmpty()) stack.setTag(null);
            }
        }
    }

    private void dropInventoryContents() {
        if (this.inventory != null) {
            for (int i = 0; i < this.inventory.getContainerSize(); i++) {
                ItemStack stack = this.inventory.getItem(i);
                if (!stack.isEmpty()) this.spawnAtLocation(stack);
            }
        }
    }

    private void loadShulkerContents(ItemStack shulkerStack) {
        CompoundTag blockEntityTag = BlockItem.getBlockEntityData(shulkerStack);
        if (blockEntityTag != null && this.inventory != null) {
            NonNullList<ItemStack> items = NonNullList.withSize(this.inventory.getContainerSize(), ItemStack.EMPTY);
            ContainerHelper.loadAllItems(blockEntityTag, items);
            for (int i = 0; i < items.size(); i++) this.inventory.setItem(i, items.get(i));
        }
    }

    private ItemStack buildShulkerItemStack() {
        int colorId = getShulkerColor();
        Block block = ShulkerBoxBlock.getBlockByColor(colorId < 0 ? null : DyeColor.byId(colorId));
        ItemStack stack = new ItemStack(block);
        if (this.inventory != null) {
            NonNullList<ItemStack> items = NonNullList.withSize(this.inventory.getContainerSize(), ItemStack.EMPTY);
            boolean hasItems = false;
            for (int i = 0; i < items.size(); i++) {
                ItemStack slot = this.inventory.getItem(i);
                items.set(i, slot);
                if (!slot.isEmpty()) hasItems = true;
            }
            if (hasItems) {
                CompoundTag blockEntityTag = new CompoundTag();
                ContainerHelper.saveAllItems(blockEntityTag, items);
                BlockItem.setBlockEntityData(stack, BlockEntityType.SHULKER_BOX, blockEntityTag);
            }
        }
        return stack;
    }

    @Override
    protected float getSoundVolume() {
        return 0.4f;
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        Capybara baby = EntityRegistry.CAPYBARA.get().create(serverLevel);
        if (baby != null) {
            baby.familyParent = this.getUUID();
        }
        // Albino only breeds true: both parents must be albino
        if (baby != null && this.isAlbino() && ageableMob instanceof Capybara mate && mate.isAlbino()) {
            baby.setAlbino(true);
        }
        return baby;
    }

    // getDimensions (not getDefaultDimensions) is the 1.20.1 method name
    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return isBaby() ? BABY_DIMENSIONS : super.getDimensions(pose);
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        Entity passenger = getBackRider();
        // Unsaddled: still rideable, just not steerable — same as vanilla Pig. This
        // alone gates travel() (falls back to super.travel() when this is null) and
        // canStandOnFluid's water-walk trick, no changes needed in either of those.
        return isSaddled() && passenger instanceof Player player ? player : null;
    }

    @Override
    public boolean canStandOnFluid(FluidState fluidState) {
        // Only walk on the water surface while being steered by a rider — a riderless
        // capybara keeps its normal floatStrider()-driven swimming/wading behavior.
        return fluidState.is(FluidTags.WATER) && getControllingPassenger() != null;
    }

    /** See {@link com.temog.unnamedanimalmod.common.event.CapybaraMountEvents}. */
    public boolean isInMountGracePeriod() {
        return mountGraceTicks > 0;
    }

    /**
     * Vanilla mounts (Pig, Horse, ...) only obey rider input because they override
     * travel() themselves — LivingEntity has no generic "steer for me" behavior, so
     * without this a mounted player just sits on an AI-driven capybara that ignores
     * WASD entirely. The saddle gate lives in getControllingPassenger() (returns null
     * when unsaddled), so an unsaddled ride falls straight through to super.travel().
     */
    @Override
    public void travel(Vec3 travelVector) {
        LivingEntity rider = getControllingPassenger();
        if (!this.isAlive() || !this.isVehicle() || rider == null) {
            super.travel(travelVector);
            return;
        }

        this.setYRot(rider.getYRot());
        this.yRotO = this.getYRot();
        this.setXRot(rider.getXRot() * 0.5f);
        this.setRot(this.getYRot(), this.getXRot());
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.yBodyRot;

        float strafe = rider.xxa * 0.5f;
        float forward = rider.zza;
        if (this.isControlledByLocalInstance()) {
            this.setSpeed((float) this.getAttributeValue(Attributes.MOVEMENT_SPEED));
            super.travel(new Vec3(strafe, travelVector.y, forward));
        } else {
            this.setDeltaMovement(Vec3.ZERO);
        }
        this.calculateEntityAnimation(false);
    }

    @Override
    public void tick() {
        super.tick();
        floatStrider();
        checkInsideBlocks();

        if (mountGraceTicks > 0) {
            mountGraceTicks--;
        }

        tickMobRiding();
        tickSnoutRider();
        tickMud();
    }

    /**
     * Whether {@code mob} may snap onto this capybara's back. The size gate reads the
     * mob's live hitbox (like Nekoma's nautilus shell cap), so baby versions of larger
     * mobs qualify, but is relative to this capybara and scaled by
     * {@link CapybaraConfig#mobRidingSizeRatio}.
     */
    public boolean canCarry(Mob mob) {
        if (!CapybaraConfig.capybaraAttractionGoal || isBaby() || !isAlive() || getBackRider() != null || isInWater() || isWallowing()) {
            return false;
        }
        // Snout perchers (ducklings) go to the snout, never the back
        if (CapybaraConfig.snoutRiding && mob.getType().is(CapybaraTags.RESTS_ON_CAPYBARA_SNOUT)) {
            return false;
        }
        if (mob.getPersistentData().getBoolean(SNOUT_SEAT_TAG)) {
            return false;
        }
        // A capybara that is wallowing, napping or playing keeps to itself
        if (mob instanceof Capybara other && other.isBusy()) {
            return false;
        }
        if (mob == this || !mob.isAlive() || mob.isPassenger() || mob.isVehicle() || mob.isLeashed()
                || mob.getTarget() != null) {
            return false;
        }
        if (mob instanceof TamableAnimal tamed && tamed.isOrderedToSit()) {
            return false;
        }
        MobCategory category = mob.getType().getCategory();
        if (category == MobCategory.WATER_CREATURE || category == MobCategory.WATER_AMBIENT
                || category == MobCategory.UNDERGROUND_WATER_CREATURE) {
            return false;
        }
        if (mob.getType().is(CapybaraTags.CANNOT_RIDE_CAPYBARA) || mob.getType().is(Tags.EntityTypes.BOSSES)) {
            return false;
        }
        if (mob.level().getGameTime() < mob.getPersistentData().getLong(REBOARD_TAG)) {
            return false;
        }
        AABB box = mob.getBoundingBox();
        double ratio = CapybaraConfig.mobRidingSizeRatio;
        return box.getXsize() <= getBbWidth() * ratio && box.getYsize() <= getBbHeight() * ratio;
    }

    /** A flyer that is in the air right now; one that has landed seats like any other mob. */
    public static boolean isFlyingNow(Mob mob) {
        if (!isFlyer(mob)) return false;
        if (mob instanceof FlyingAnimal flyingAnimal) return flyingAnimal.isFlying();
        if (mob instanceof Bat bat) return !bat.isResting();
        return !mob.onGround();
    }

    private static boolean isFlyer(Mob mob) {
        return mob.getType().is(CapybaraTags.RESTS_ON_CAPYBARA_BACK)
                || mob instanceof FlyingAnimal || mob instanceof FlyingMob || mob instanceof Bat
                || mob.getMoveControl() instanceof FlyingMoveControl
                || mob.getNavigation() instanceof FlyingPathNavigation;
    }

    public boolean isRiddenByPlayer() {
        return getBackRider() instanceof Player;
    }

    // ---- Seats: one back rider (player or mob) plus one small mob perched on the snout -----------------

    /** The passenger on the snout seat, or null. Works on both sides (synced id). */
    @Nullable
    public Entity getSnoutRider() {
        int id = entityData.get(SNOUT_RIDER);
        if (id < 0) return null;
        for (Entity passenger : getPassengers()) {
            if (passenger.getId() == id) return passenger;
        }
        return null;
    }

    /** The passenger on the back (the only one that can steer), or null. */
    @Nullable
    public Entity getBackRider() {
        int snout = entityData.get(SNOUT_RIDER);
        for (Entity passenger : getPassengers()) {
            if (passenger.getId() != snout) return passenger;
        }
        return null;
    }

    private static boolean wantsSnoutSeat(Entity passenger) {
        return !(passenger instanceof Player) && passenger.getPersistentData().getBoolean(SNOUT_SEAT_TAG);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        if (wantsSnoutSeat(passenger)) {
            return getSnoutRider() == null && entityData.get(SNOUT_RIDER) < 0;
        }
        return getBackRider() == null;
    }

    @Override
    protected void addPassenger(Entity passenger) {
        super.addPassenger(passenger);
        if (!this.level().isClientSide && wantsSnoutSeat(passenger) && getSnoutRider() == null) {
            entityData.set(SNOUT_RIDER, passenger.getId());
            if (this.snoutRideUntil <= this.level().getGameTime()) {
                // A reload re-seats the rider with its saved timer; a fresh board without one gets a short default
                this.snoutRideUntil = this.level().getGameTime() + SNOUT_RIDE_MIN;
            }
        }
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!this.level().isClientSide && passenger.getId() == entityData.get(SNOUT_RIDER)) {
            entityData.set(SNOUT_RIDER, -1);
            passenger.getPersistentData().remove(SNOUT_SEAT_TAG);
            this.snoutRideUntil = 0L;
        }
    }

    /**
     * Whether {@code mob} may perch on this capybara's snout: an own pup or a type in
     * {@link CapybaraTags#RESTS_ON_CAPYBARA_SNOUT} (Building Bridges adds Naturalist's duck), small enough by its live
     * hitbox ({@link #SNOUT_MAX_WIDTH} x {@link #SNOUT_MAX_HEIGHT}, so only ducklings of a tagged duck fit). A napping
     * capybara takes perchers too; a bathing, swimming or playing one does not.
     */
    public boolean canSnoutCarry(Mob mob) {
        if (!CapybaraConfig.snoutRiding || isBaby() || !isAlive() || getSnoutRider() != null
                || isInWaterOrBubble() || isTailChasing()) {
            return false;
        }
        if (mob == this || !mob.isAlive() || mob.isPassenger() || mob.isVehicle() || mob.isLeashed()
                || mob.getTarget() != null) {
            return false;
        }
        if (mob instanceof Capybara pup) {
            if (!pup.isBaby() || pup.isBusy()) return false;
        } else if (!mob.getType().is(CapybaraTags.RESTS_ON_CAPYBARA_SNOUT)) {
            return false;
        }
        if (mob.getType().is(CapybaraTags.CANNOT_RIDE_CAPYBARA)) {
            return false;
        }
        if (mob.level().getGameTime() < mob.getPersistentData().getLong(REBOARD_TAG)) {
            return false;
        }
        AABB box = mob.getBoundingBox();
        return box.getXsize() <= SNOUT_MAX_WIDTH && box.getYsize() <= SNOUT_MAX_HEIGHT;
    }

    /** Server-side: seats {@code mob} on the snout for a while (the capybara owns the timer). True if it boarded. */
    public boolean boardSnout(Mob mob) {
        if (this.level().isClientSide || !canSnoutCarry(mob)) return false;
        mob.getPersistentData().putBoolean(SNOUT_SEAT_TAG, true);
        this.snoutRideUntil = this.level().getGameTime() + SNOUT_RIDE_MIN + this.random.nextInt(SNOUT_RIDE_SPREAD);
        mob.getNavigation().stop();
        if (mob.startRiding(this)) {
            return true;
        }
        mob.getPersistentData().remove(SNOUT_SEAT_TAG);
        this.snoutRideUntil = 0L;
        return false;
    }

    /** World position of the snout seat surface (top of the head), following the head pose. Runs on both sides. */
    public Vec3 getSnoutSeat() {
        double pivotY;
        double pitch = 0.0d;
        double headYaw = snoutHeadYaw();
        double drop = 0.0d;
        if (isWallowing()) {
            pivotY = HEAD_Y_WALLOW;
            pitch = HEAD_PITCH_WALLOW;
            drop = wallowDrop();
        } else if (isSnoozing()) {
            pivotY = HEAD_Y_SNOOZE;
            pitch = HEAD_PITCH_SNOOZE;
        } else if (isInSittingPose()) {
            pivotY = HEAD_Y_SIT;
        } else {
            pivotY = HEAD_Y_STAND;
        }
        double px = MODEL_SCALE / 16.0d;
        double up = (1.501d - pivotY / 16.0d) * MODEL_SCALE
                + (SNOUT_UP_PX * Math.cos(pitch) - SNOUT_FORWARD_PX * Math.sin(pitch)) * px;
        double headForward = (SNOUT_FORWARD_PX * Math.cos(pitch) + SNOUT_UP_PX * Math.sin(pitch)) * px;
        double bodyYaw = Math.toRadians(this.yBodyRot);
        double headYawWorld = bodyYaw + headYaw;
        double pivotForward = HEAD_PIVOT_FORWARD_PX * px;
        double x = getX() - Math.sin(bodyYaw) * pivotForward - Math.sin(headYawWorld) * headForward;
        double z = getZ() + Math.cos(bodyYaw) * pivotForward + Math.cos(headYawWorld) * headForward;
        double sink = isInWater() ? 0.625d * px : 0.0d;
        return new Vec3(x, getY() + up - sink - drop, z);
    }

    /** The renderer's mud sink while wallowing, in blocks (eased in over the first 12 ticks, like CapybaraRenderer). */
    private double wallowDrop() {
        float t = (int) this.level().getGameTime() - getActivityStart();
        double ease = Mth.clamp(t / 12.0f, 0.0f, 1.0f);
        ease = ease * ease * (3.0d - 2.0d * ease);
        return (WALLOW_DROP_BASE + (isBaby() ? 0.15d : WALLOW_DROP) * ease) * MODEL_SCALE;
    }

    /** The pose's own head turn in radians: the nap's fixed tilt, the bath's slow side-to-side sway (CapybaraModel). */
    private double snoutHeadYaw() {
        if (isSnoozing()) return HEAD_YAW_SNOOZE;
        if (isWallowing()) {
            float t = (int) this.level().getGameTime() - getActivityStart();
            return Mth.sin(t * 0.16f) * 0.25f;
        }
        return 0.0d;
    }

    /** Facing of the snout (body yaw plus the pose's head turn), in degrees. */
    private float snoutYaw() {
        return this.yBodyRot + (float) Math.toDegrees(snoutHeadYaw());
    }

    /** Ejects the snout rider with a little hop clear of the face. */
    public void ejectSnoutRider() {
        Entity rider = getSnoutRider();
        if (rider == null) return;
        rider.stopRiding();
        double yaw = Math.toRadians(snoutYaw());
        rider.setDeltaMovement(-Math.sin(yaw) * 0.18d, 0.25d, Math.cos(yaw) * 0.18d);
        rider.hasImpulse = true;
    }

    /** Both sides: keeps the head still while something sits on it. Server: water, baths, hurts and the timer end the perch. */
    private void tickSnoutRider() {
        Entity rider = getSnoutRider();
        if (rider == null) return;
        // A steady head: no looking around with a duckling on the nose
        this.yHeadRot = this.yBodyRot;
        this.yHeadRotO = this.yBodyRotO;
        this.setXRot(0.0f);
        this.xRotO = 0.0f;
        if (this.level().isClientSide) return;
        long now = this.level().getGameTime();
        if (isSnoozing() && this.snoutRideUntil < now + 40) {
            this.snoutRideUntil = now + 40; // a napping capybara keeps its percher until it wakes
        }
        if (isWallowing() && this.snoutRideUntil < now + 40) {
            this.snoutRideUntil = now + 40; // and through its mud bath (the seat sinks and sways with the head)
        }
        if (!CapybaraConfig.snoutRiding || isBaby() || isTailChasing() || this.hurtTime > 0
                || rider.isEyeInFluid(FluidTags.WATER) || now >= this.snoutRideUntil) {
            ejectSnoutRider();
        }
    }

    public void ejectMobPassengers() {
        for (Entity passenger : new ArrayList<>(getPassengers())) {
            if (!(passenger instanceof Player)) {
                passenger.stopRiding();
            }
        }
    }

    /** Server-side: snaps eligible mobs on, drops them in deep water, and rolls the rare hop-off. */
    private void tickMobRiding() {
        if (this.level().isClientSide) return;

        if (getBackRider() == null) {
            if (entityData.get(RIDER_FLYING)) entityData.set(RIDER_FLYING, false);
            if (tickCount % 5 != 0) return;
            // Reach is wide sideways and tall upwards so hovering flyers get picked up too
            AABB reach = getBoundingBox().inflate(0.5, 0, 0.5).expandTowards(0, 1.0, 0);
            for (Mob mob : level().getEntitiesOfClass(Mob.class, reach, this::canCarry)) {
                boolean flying = isFlyingNow(mob);
                mob.getNavigation().stop();
                if (mob.startRiding(this)) {
                    entityData.set(RIDER_FLYING, flying);
                    break;
                }
            }
            return;
        }

        if (!(getBackRider() instanceof Mob rider)) return;

        if (!CapybaraConfig.capybaraAttractionGoal || rider.isEyeInFluid(FluidTags.WATER)) {
            // Held through swimming, but never long enough to drown the rider
            rider.stopRiding();
            return;
        }

        if (tickCount % DISMOUNT_CHECK_INTERVAL == 0 && CapybaraConfig.mobDismountChance > 0
                && !(rider instanceof Capybara pup && pup.isPiggybacking())
                && isFreeToLetGo()
                && this.random.nextInt(DISMOUNT_CAPY_ROLL) == 0
                && rider.getRandom().nextInt(CapybaraConfig.mobDismountChance) == 0) {
            rider.stopRiding();
        }
    }

    /** True only while the capybara isn't busy with another task. */
    private boolean isFreeToLetGo() {
        return !isInLove() && !isInWater() && !isBusy() && this.goalSelector.getRunningGoals().noneMatch(wrapped -> {
            Goal goal = wrapped.getGoal();
            return goal instanceof PanicGoal || goal instanceof BreedGoal || goal instanceof TemptGoal
                    || goal instanceof FollowParentGoal || goal instanceof CapybaraFollowOwnerGoal;
        });
    }

    /**
     * Seats a mob rider on the back, lower for flyers, and pins it as "landed". Runs on
     * both sides after the rider's own tick, so its onGround flag (which flap/hover
     * animations read) can't be reset by the rider's AI/travel.
     */
    @Override
    protected void positionRider(Entity passenger, MoveFunction moveFunction) {
        if (!(passenger instanceof Mob mob) || !hasPassenger(passenger)) {
            super.positionRider(passenger, moveFunction);
            return;
        }
        if (passenger.getId() == entityData.get(SNOUT_RIDER)) {
            Vec3 seat = getSnoutSeat();
            // Sat down into the fur: legs hidden inside the head. No getMyRidingOffset(): Animal's is +0.14, which
            // would stand every duckling and pup up on the nose
            double y = seat.y - mob.getBbHeight() * SNOUT_SIT_FRACTION;
            moveFunction.accept(mob, seat.x, y, seat.z);
            float yaw = snoutYaw();
            mob.setYRot(yaw);
            mob.setYBodyRot(yaw);
            mob.setYHeadRot(yaw);
            mob.setOnGround(true);
            mob.fallDistance = 0.0f;
            return;
        }
        double y = getY() + BACK_HEIGHT + mob.getMyRidingOffset() - (entityData.get(RIDER_FLYING) ? FLYER_SINK : 0.0d)
                - (isSnoozing() ? LYING_SINK : 0.0d) - (isWallowing() ? WALLOW_BACK_SINK + wallowDrop() : 0.0d);
        moveFunction.accept(mob, getX(), y, getZ());
        mob.setYRot(this.yBodyRot);
        mob.setOnGround(true);
        mob.fallDistance = 0.0f;
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WaterPathNavigator(this, level);
    }

    private void floatStrider() {
        if (this.isUnderWater()) {
            CollisionContext shapeContext = CollisionContext.of(this);
            if (shapeContext.isAbove(LiquidBlock.STABLE_SHAPE, this.blockPosition(), true)
                    && !this.level().getFluidState(this.blockPosition().above()).is(FluidTags.WATER)) {
                this.setOnGround(true);
            } else {
                this.setDeltaMovement(this.getDeltaMovement().scale(0.5d).add(0.0d, 0.05d, 0.0d));
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("ContainerType", getContainerType());
        compound.putInt("Chests", getChestCount());
        compound.putInt("ShulkerColor", getShulkerColor());
        if (hasArmor()) {
            compound.put("ArmorItem", getArmorItem().save(new CompoundTag()));
        }
        compound.putBoolean("Saddled", isSaddled());
        compound.putBoolean("Albino", isAlbino());
        compound.putByte("MudStage", (byte) getMudStage());
        compound.putInt("MudTicks", this.mudTicks);
        compound.putByte("MudTint", (byte) getMudTint());
        compound.putInt("BathComfort", this.bathComfort);
        compound.putBoolean("LoveWon", this.loveWon);
        compound.putLong("NextLoveRoll", this.nextLoveRoll);
        if (getSnoutRider() != null) {
            compound.putLong("SnoutRideUntil", this.snoutRideUntil);
        }
        if (this.familyParent != null) {
            compound.putUUID("FamilyParent", this.familyParent);
        }
        if (this.inventory != null) {
            ListTag listTag = new ListTag();
            for (int i = 0; i < this.inventory.getContainerSize(); i++) {
                ItemStack stack = this.inventory.getItem(i);
                if (!stack.isEmpty()) {
                    CompoundTag slotTag = new CompoundTag();
                    slotTag.putByte("Slot", (byte) i);
                    // 1.20.1: save(CompoundTag) — no registryAccess parameter
                    stack.save(slotTag);
                    listTag.add(slotTag);
                }
            }
            compound.put("Items", listTag);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        setContainerType(compound.getInt("ContainerType"));
        setChestCount(compound.getInt("Chests"));
        setShulkerColor(compound.contains("ShulkerColor") ? compound.getInt("ShulkerColor") : -1);
        if (compound.contains("ArmorItem", 10)) {
            ItemStack armor = ItemStack.of(compound.getCompound("ArmorItem"));
            if (armor.getItem() instanceof CapybaraArmorItem) {
                setArmorItem(armor);
            } else {
                // Unknown/removed item id (e.g. a mod downgrade): drop the data quietly
                // instead of crashing the load or rendering garbage.
                CapybaraUAM.LOGGER.warn("Discarding invalid capybara armour data: {}", compound.get("ArmorItem"));
                setArmorItem(ItemStack.EMPTY);
            }
        }
        setSaddled(compound.getBoolean("Saddled"));
        setAlbino(compound.getBoolean("Albino"));
        setMudTint(compound.getByte("MudTint")); // before the stage: a clean coat resets the tint
        setMudStage(compound.getByte("MudStage"));
        this.bathComfort = compound.getInt("BathComfort");
        this.loveWon = compound.getBoolean("LoveWon");
        this.nextLoveRoll = compound.getLong("NextLoveRoll");
        if (compound.contains("MudTicks")) {
            this.mudTicks = compound.getInt("MudTicks");
        }
        this.familyParent = compound.hasUUID("FamilyParent") ? compound.getUUID("FamilyParent") : null;
        this.snoutRideUntil = compound.getLong("SnoutRideUntil");
        this.createInventory();
        if (this.inventory != null) {
            ListTag listTag = compound.getList("Items", 10);
            for (int i = 0; i < listTag.size(); i++) {
                CompoundTag slotTag = listTag.getCompound(i);
                int slot = slotTag.getByte("Slot") & 255;
                if (slot < this.inventory.getContainerSize()) {
                    // 1.20.1: ItemStack.of(CompoundTag) — no registryAccess / Optional
                    this.inventory.setItem(slot, ItemStack.of(slotTag));
                }
            }
        }
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        if (getContainerType() == CONTAINER_ENDER_CHEST) {
            return ChestMenu.threeRows(id, inv, player.getEnderChestInventory());
        }
        if (inventory == null) return null;
        return inventory.getContainerSize() < 54
                ? ChestMenu.threeRows(id, inv, inventory)
                : ChestMenu.sixRows(id, inv, inventory);
    }

    public int getContainerType() {
        return entityData.get(CONTAINER_TYPE);
    }

    public void setContainerType(int type) {
        entityData.set(CONTAINER_TYPE, type);
    }

    public int getChestCount() {
        return entityData.get(CHEST_COUNT);
    }

    public void setChestCount(int chests) {
        entityData.set(CHEST_COUNT, chests);
    }

    public int getShulkerColor() {
        return entityData.get(SHULKER_COLOR);
    }

    public void setShulkerColor(int color) {
        entityData.set(SHULKER_COLOR, color);
    }

    protected void createInventory() {
        if (getContainerType() != CONTAINER_CHEST && getContainerType() != CONTAINER_SHULKER_BOX) {
            this.inventory = null;
            return;
        }
        SimpleContainer old = this.inventory;
        int size = getContainerType() == CONTAINER_CHEST && getChestCount() == 2 ? 54 : 27;
        this.inventory = new SimpleContainer(size);
        if (old != null) {
            int copySize = Math.min(old.getContainerSize(), this.inventory.getContainerSize());
            for (int i = 0; i < copySize; i++) {
                ItemStack stack = old.getItem(i);
                if (!stack.isEmpty()) this.inventory.setItem(i, stack.copy());
            }
        }
    }

    @Override
    protected void dropEquipment() {
        super.dropEquipment();
        if (getContainerType() != CONTAINER_NONE && !this.level().isClientSide()) {
            dropContainerItem();
        }
        // Wolf parity: armour always drops on death, whatever the cause
        if (hasArmor() && !this.level().isClientSide()) {
            this.spawnAtLocation(getArmorItem().copy());
            setArmorItem(ItemStack.EMPTY);
        }
        if (isSaddled() && !this.level().isClientSide()) {
            this.spawnAtLocation(new ItemStack(Items.SADDLE));
            setSaddled(false);
        }
    }

    static class WaterPathNavigator extends GroundPathNavigation {
        public WaterPathNavigator(Mob mob, Level level) {
            super(mob, level);
        }

        @Override
        protected PathFinder createPathFinder(int maxVisitedNodes) {
            this.nodeEvaluator = new WalkNodeEvaluator();
            return new PathFinder(this.nodeEvaluator, maxVisitedNodes);
        }

        // BlockPathTypes in 1.20.1 — renamed to PathType in 1.21
        @Override
        protected boolean hasValidPathType(BlockPathTypes pathType) {
            return pathType == BlockPathTypes.WATER || super.hasValidPathType(pathType);
        }

        @Override
        public boolean isStableDestination(BlockPos pos) {
            return this.level.getBlockState(pos).is(Blocks.WATER) || super.isStableDestination(pos);
        }
    }
}
