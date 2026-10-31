package com.temog.unnamedanimalmod.client.model;

import com.google.common.collect.ImmutableList;
import com.temog.unnamedanimalmod.common.entity.Capybara;
import com.temog.unnamedanimalmod.common.entity.CapybaraActivity;
import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;

import java.util.Collections;

@SuppressWarnings("unchecked")
public class CapybaraModel extends AgeableListModel<Capybara> {
    /**
     * Per-age numbers for the one universal model. Adult and pup share every formula and differ only in
     * these values and in the mesh they are baked from. Stand positions are NOT here: they are read from
     * the baked parts' initial poses so they cannot drift from the mesh.
     * <p>
     * There is deliberately no limb-swing multiplier: 1.20.1's LivingEntityRenderer already multiplies a
     * baby's limbSwing by 3, so a factor in the model would make the pup walk at 9x.
     */
    /** A lying pose in absolute model pixels / radians (poses designed in _reference/capybara-uam/mud-snooze-play-2026-10-29). */
    public record ActivityPose(
            float bodyY, float bodyPitch, float headY, float headPitch, float headYaw,
            float backLegY, float backLegPitch, float backLegYaw,
            float frontLegY, float frontLegPitch, float frontLegYaw,
            float earPitch, float earYaw) {}

    private static final ActivityPose ADULT_SNOOZE = new ActivityPose(
            17.4F, -0.03F, 13.4F, 0.52F, 0.30F,
            21.3F, 1.38F, 0.50F,
            22.3F, -1.42F, 0.22F,
            0.10F, 0.65F);
    private static final ActivityPose ADULT_WALLOW = new ActivityPose(
            17.9F, -0.0873F, 11.2F, -0.12F, 0.0F,
            21.3F, 1.30F, 0.95F,
            22.3F, -1.25F, 0.80F,
            -0.15F, 0.75F);
    private static final ActivityPose PUP_SNOOZE = new ActivityPose(
            20.4F, -0.03F, 19.6F, 0.42F, 0.28F,
            21.7F, 1.38F, 0.55F,
            22.7F, -1.42F, 0.25F,
            0.10F, 0.65F);
    private static final ActivityPose PUP_WALLOW = new ActivityPose(
            20.7F, -0.0873F, 19.0F, -0.10F, 0.0F,
            21.7F, 1.30F, 0.95F,
            22.7F, -1.25F, 0.80F,
            -0.15F, 0.75F);

    public record Profile(
            // AgeableListModel young-scaling (headY, headZ, headScale, bodyScale, bodyYOffset)
            float youngHeadY, float youngHeadZ, float youngHeadScale, float youngBodyScale, float youngBodyY,
            // rest pose
            float bodyPitch, float earPitch, float earYaw, float hatPitch,
            // locomotion
            float waddle, float swing, float walkPhase,
            // sitting (absolute model-pixel Ys, leg splay)
            float sitBodyY, float sitHeadY, float sitBackLegY, float sitFrontLegY, float sitLegPitch, float sitLegYaw,
            // swimming
            float swimBodyYaw, float swimBackAmp, float swimFrontAmp, float swimLegBias,
            float swimHeadBob, float swimHeadPitch,
            // renderer: model pixels the body sinks when in water (positive, applied after the 0.77 scale)
            float swimSink,
            // activities: lying poses, wallow roll amplitude, tail-chase head turn, breathing swell
            ActivityPose snooze, ActivityPose wallow, float wallowRoll, float chaseHeadPitch, float chaseHeadYaw,
            float breathScale) {}

    /** Reproduces the pre-pup behaviour. Young args = what AgeableListModel's no-arg ctor passed. */
    public static final Profile ADULT = new Profile(
            5.0F, 2.0F, 2.0F, 2.0F, 24.0F,
            -0.08726646259971647F, -0.39269908169872414F, 0.39269908169872414F, -0.3127630032889644F,
            0.15F, 0.8F, 1.0F,
            17.0F, 10.5F, 21.3F, 22.3F, 1.5708F, 0.3490658503988659F,
            0.05F, 1.2F * 0.2F, 0.8F * 0.2F, 0.45F,
            0.2F * 0.2F, -0.25F,
            0.625F,
            ADULT_SNOOZE, ADULT_WALLOW, 0.30F, 0.35F, 1.05F, 0.03F);

    /**
     * The pup mesh is already baby-sized, so the young args are neutral (renderToBuffer with young == true
     * becomes a no-op transform). Sit Ys are the derived values lifted 0.3 px, the hat tilt is flatter and
     * swimSink is provisional (0.625 * pupBodyTop / adultBodyTop) - check it in game.
     */
    public static final Profile PUP = new Profile(
            0.0F, 0.0F, 1.0F, 1.0F, 0.0F,
            -0.08726646259971647F, -0.39269908169872414F, 0.39269908169872414F, -0.18F,
            0.15F, 0.8F, 1.0F,
            20.2F, 18.7F, 21.7F, 22.7F, 1.5708F, 0.3490658503988659F,
            0.05F, 1.2F * 0.2F, 0.8F * 0.2F, 0.45F,
            0.2F * 0.2F, -0.25F,
            0.3114F,
            PUP_SNOOZE, PUP_WALLOW, 0.30F, 0.30F, 1.05F, 0.03F);

    private final Profile profile;
    private final ModelPart body;
    private final ModelPart rightBackLeg;
    private final ModelPart leftBackLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;
    private final ModelPart head;
    private final ModelPart chestLeft;
    private final ModelPart chestRight;
    private final ModelPart earRight;
    private final ModelPart earLeft;
    private final ModelPart hat;
    private final ModelPart hatBrim;

    // Standing Ys, captured from the baked mesh so adult and pup stay in sync with their own mesh.
    private final float standBodyY;
    private final float standHeadY;
    private final float standBackLegY;
    private final float standFrontLegY;
    // Partial tick of the current frame, so activity animation can run on the synced game-time clock
    private float partialTick;

    public CapybaraModel(ModelPart root) {
        this(root, ADULT);
    }

    public CapybaraModel(ModelPart root, Profile profile) {
        super(RenderType::entityCutoutNoCull, false, profile.youngHeadY(), profile.youngHeadZ(),
                profile.youngHeadScale(), profile.youngBodyScale(), profile.youngBodyY());
        this.profile = profile;
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.chestRight = this.body.getChild("chestRight");
        this.chestLeft = this.body.getChild("chestLeft");
        this.earRight = this.head.getChild("earRight");
        this.earLeft = this.head.getChild("earLeft");
        this.hat = this.head.getChild("hat");
        this.hatBrim = this.hat.getChild("hatBrim");
        this.rightBackLeg = root.getChild("rightBackLeg");
        this.leftBackLeg = root.getChild("leftBackLeg");
        this.rightFrontLeg = root.getChild("rightFrontLeg");
        this.leftFrontLeg = root.getChild("leftFrontLeg");
        this.standBodyY = this.body.getInitialPose().y;
        this.standHeadY = this.head.getInitialPose().y;
        this.standBackLegY = this.rightBackLeg.getInitialPose().y;
        this.standFrontLegY = this.rightFrontLeg.getInitialPose().y;
    }

    /** Model pixels the renderer sinks the body by while swimming (positive; the renderer negates it). */
    public float swimSink() {
        return this.profile.swimSink();
    }

    public static LayerDefinition getLayerDefinition() {
        return LayerDefinition.create(createMesh(CubeDeformation.NONE), 80, 74);
    }

    // Armour render layer: identical geometry inflated so the overlay texture sits
    // proud of the fur instead of sharing coplanar faces with the base model.
    public static LayerDefinition getArmorLayerDefinition() {
        return LayerDefinition.create(createMesh(new CubeDeformation(0.25f)), 80, 74);
    }

    // Saddle render layer: sits outside both the base fur mesh and the 0.25-pixel
    // armour mesh, so the saddle remains visible when both are equipped.
    public static LayerDefinition getSaddleLayerDefinition() {
        return LayerDefinition.create(createMesh(new CubeDeformation(0.5f)), 80, 74);
    }

    // Pup mesh: bespoke baby geometry on a 64x64 sheet (not the adult scaled down). The block between
    // the markers is generated from the approved pup spec; do not hand-edit it.
    public static LayerDefinition getPupLayerDefinition() {
        return createPupLayer(CubeDeformation.NONE);
    }

    // Mud overlay layers: the same two meshes inflated 0.1 px, so the coat sits just proud of the fur (under
    // the 0.25 armour and 0.5 saddle meshes)
    public static LayerDefinition getMudLayerDefinition() {
        return LayerDefinition.create(createMesh(new CubeDeformation(0.1f)), 80, 74);
    }

    public static LayerDefinition getPupMudLayerDefinition() {
        return createPupLayer(new CubeDeformation(0.1f));
    }

    private static LayerDefinition createPupLayer(CubeDeformation deformation) {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        /* BEGIN GENERATED (boxmodel.py java final/capybara_pup.json; deformation -> deformation, 0.05F -> deformation.extend(0.05F)) */
        PartDefinition rightBackLeg = partdefinition.addOrReplaceChild("rightBackLeg", CubeListBuilder.create().texOffs(0, 34).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 4.0F, 3.0F, deformation), PartPose.offset(-2.0F, 21.0F, 3.5F));
        PartDefinition leftBackLeg = partdefinition.addOrReplaceChild("leftBackLeg", CubeListBuilder.create().texOffs(0, 34).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 4.0F, 3.0F, deformation), PartPose.offset(2.0F, 21.0F, 3.5F));
        PartDefinition rightFrontLeg = partdefinition.addOrReplaceChild("rightFrontLeg", CubeListBuilder.create().texOffs(14, 34).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 4.0F, 2.0F, deformation), PartPose.offset(-2.0F, 21.0F, -3.0F));
        PartDefinition leftFrontLeg = partdefinition.addOrReplaceChild("leftFrontLeg", CubeListBuilder.create().texOffs(14, 34).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 4.0F, 2.0F, deformation), PartPose.offset(2.0F, 21.0F, -3.0F));
        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -3.5F, -5.0F, 7.0F, 7.0F, 10.0F, deformation), PartPose.offset(0.0F, 17.5F, 0.0F));
        PartDefinition chestRight = body.addOrReplaceChild("chestRight", CubeListBuilder.create(), PartPose.offset(-3.5F, -1.0F, 2.0F));
        PartDefinition chestLeft = body.addOrReplaceChild("chestLeft", CubeListBuilder.create(), PartPose.offset(3.5F, -1.0F, 2.0F));
        PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 18).addBox(-2.5F, -3.0F, -8.0F, 5.0F, 6.0F, 8.0F, deformation), PartPose.offset(0.0F, 16.0F, -3.0F));
        PartDefinition earRight = head.addOrReplaceChild("earRight", CubeListBuilder.create().texOffs(28, 18).addBox(-1.0F, -2.0F, -1.0F, 1.0F, 3.0F, 3.0F, deformation), PartPose.offset(-2.0F, -2.2F, -1.5F));
        PartDefinition earLeft = head.addOrReplaceChild("earLeft", CubeListBuilder.create().texOffs(28, 18).mirror().addBox(0.0F, -2.0F, -1.0F, 1.0F, 3.0F, 3.0F, deformation), PartPose.offset(2.0F, -2.2F, -1.5F));
        PartDefinition hat = head.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(38, 18).addBox(-2.5F, -3.0F, -2.5F, 5.0F, 3.0F, 5.0F, deformation.extend(0.05F)), PartPose.offset(0.0F, -3.0F, -3.5F));
        PartDefinition hatBrim = hat.addOrReplaceChild("hatBrim", CubeListBuilder.create().texOffs(38, 27).addBox(-2.5F, 0.0F, -2.0F, 5.0F, 0.0F, 3.0F, deformation), PartPose.offset(0.0F, 0.0F, -2.5F));
        /* END GENERATED */
        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    private static MeshDefinition createMesh(CubeDeformation dilation) {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition modelPartData = modelData.getRoot();
        modelPartData.addOrReplaceChild("rightBackLeg", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 11.0F, 5.0F, dilation), PartPose.offset(-3.5F, 13.3F, 10.0F));
        modelPartData.addOrReplaceChild("leftBackLeg", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 11.0F, 5.0F, dilation), PartPose.offset(3.5F, 13.3F, 10.0F));
        modelPartData.addOrReplaceChild("rightFrontLeg", CubeListBuilder.create().texOffs(50, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F, dilation), PartPose.offset(-4.0F, 13.3F, -8.0F));
        modelPartData.addOrReplaceChild("leftFrontLeg", CubeListBuilder.create().texOffs(50, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F, dilation), PartPose.offset(4.0F, 13.3F, -8.0F));
        PartDefinition modelPartData1 = modelPartData.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, -7.0F, -11.0F, 14.0F, 14.0F, 22.0F, dilation), PartPose.offset(0.0F, 11.0F, 0.0F));
        modelPartData1.addOrReplaceChild("chestRight", CubeListBuilder.create().texOffs(40, 58).addBox(-2.0F, -4.0F, -4.0F, 2.0F, 8.0F, 8.0F, dilation), PartPose.offset(-7.0F, -3.0F, 4.0F));
        modelPartData1.addOrReplaceChild("chestLeft", CubeListBuilder.create().texOffs(60, 58).mirror().addBox(0.0F, -4.0F, -4.0F, 2.0F, 8.0F, 8.0F, dilation), PartPose.offset(7.0F, -3.0F, 4.0F));
        PartDefinition modelPartData2 = modelPartData.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 36).addBox(-4.0F, -5.5F, -11.0F, 8.0F, 10.0F, 14.0F, dilation), PartPose.offset(0.0F, 4.5F, -10.0F));
        modelPartData2.addOrReplaceChild("earRight", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, -2.0F, -1.0F, 1.0F, 3.0F, 3.0F, dilation), PartPose.offset(-3.5F, -5.0F, 1.5F));
        modelPartData2.addOrReplaceChild("earLeft", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(0.0F, -2.0F, -1.0F, 1.0F, 3.0F, 3.0F, dilation), PartPose.offset(3.5F, -5.0F, 1.5F));
        PartDefinition modelPartData3 = modelPartData2.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(30, 36).addBox(-3.5F, -4.0F, -1.5F, 7.0F, 4.0F, 7.0F, dilation), PartPose.offset(0.0F, -5.1F, -1.5F));
        modelPartData3.addOrReplaceChild("hatBrim", CubeListBuilder.create().texOffs(45, 17).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 0.0F, 5.0F, dilation), PartPose.offset(0.0F, 0.0F, -3.5F));
        return modelData;
    }

    @Override
    protected Iterable<ModelPart> headParts() {
        return Collections.EMPTY_LIST;
    }

    @Override
    protected Iterable<ModelPart> bodyParts() {
        return ImmutableList.of(body, leftBackLeg, leftFrontLeg, rightBackLeg, rightFrontLeg, head);
    }

    @Override
    public void prepareMobModel(Capybara entity, float limbSwing, float limbSwingAmount, float partialTick) {
        super.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
        this.partialTick = partialTick;
    }

    /** Ticks since the current activity began, on the game-time clock the server also uses for snores. */
    private float activityTime(Capybara entity) {
        return (int) entity.level().getGameTime() - entity.getActivityStart() + this.partialTick;
    }

    /** Shared lying pose; the activities add their own motion on top. */
    private void applyLying(ActivityPose pose) {
        this.body.y = pose.bodyY();
        this.body.xRot = pose.bodyPitch();
        this.body.yRot = 0.0F;
        this.body.zRot = 0.0F;
        this.head.y = pose.headY();
        this.head.xRot = pose.headPitch();
        this.head.yRot = pose.headYaw();
        this.rightBackLeg.y = pose.backLegY();
        this.leftBackLeg.y = pose.backLegY();
        this.rightBackLeg.xRot = pose.backLegPitch();
        this.leftBackLeg.xRot = pose.backLegPitch();
        this.rightBackLeg.yRot = -pose.backLegYaw();
        this.leftBackLeg.yRot = pose.backLegYaw();
        this.rightFrontLeg.y = pose.frontLegY();
        this.leftFrontLeg.y = pose.frontLegY();
        this.rightFrontLeg.xRot = pose.frontLegPitch();
        this.leftFrontLeg.xRot = pose.frontLegPitch();
        this.rightFrontLeg.yRot = pose.frontLegYaw();
        this.leftFrontLeg.yRot = -pose.frontLegYaw();
        this.earRight.xRot = pose.earPitch();
        this.earRight.yRot = -pose.earYaw();
        this.earLeft.xRot = pose.earPitch();
        this.earLeft.yRot = pose.earYaw();
    }

    /** Head on the paws, slow breathing (body swell, head rise) and a rare dreaming paddle. */
    private void poseSnooze(Capybara entity) {
        Profile p = this.profile;
        applyLying(p.snooze());
        float t = activityTime(entity);
        float breath = Mth.sin(t * (Mth.TWO_PI / CapybaraActivity.BREATH_PERIOD));
        float swell = breath * p.breathScale();
        this.body.xScale = 1.0F + swell * 0.5F;
        this.body.yScale = 1.0F + swell;
        this.body.zScale = 1.0F + swell * 0.3F;
        this.head.y += breath * 0.2F;
        this.head.xRot += breath * 0.015F;
        float dream = Math.max(0.0F, Mth.sin(t * 0.045F) - 0.8F) * 5.0F;
        this.leftBackLeg.xRot += Mth.sin(t * 1.4F) * 0.12F * dream;
        this.rightFrontLeg.xRot += Mth.sin(t * 1.4F + 1.5F) * 0.08F * dream;
    }

    /** Splayed and rolling from side to side in the mud, legs waving. */
    private void poseWallow(Capybara entity) {
        Profile p = this.profile;
        applyLying(p.wallow());
        float t = activityTime(entity);
        float roll = Mth.sin(t * 0.32F);
        float wave = Mth.sin(t * 0.32F + 0.8F);
        this.body.zRot = roll * p.wallowRoll();
        this.head.yRot = Mth.sin(t * 0.16F) * 0.25F;
        this.head.zRot = -roll * 0.12F;
        this.rightBackLeg.zRot = wave * 0.25F;
        this.leftBackLeg.zRot = -wave * 0.25F;
        this.rightFrontLeg.zRot = -wave * 0.2F;
        this.leftFrontLeg.zRot = wave * 0.2F;
        this.leftBackLeg.xRot += wave * 0.18F;
        this.rightBackLeg.xRot -= wave * 0.18F;
    }

    /** Standing, head turned back over the shoulder, legs scurrying; the renderer does the spinning. */
    private void poseTailChase(Capybara entity) {
        Profile p = this.profile;
        float t = activityTime(entity);
        this.body.y = this.standBodyY - Math.abs(Mth.sin(t * 0.5F)) * 0.6F;
        this.body.xRot = p.bodyPitch();
        this.body.yRot = 0.0F;
        this.body.zRot = Mth.sin(t * 0.9F) * 0.06F;
        this.head.y = this.standHeadY;
        this.head.xRot = p.chaseHeadPitch();
        this.head.yRot = p.chaseHeadYaw();
        this.rightBackLeg.y = this.standBackLegY;
        this.leftBackLeg.y = this.standBackLegY;
        this.rightFrontLeg.y = this.standFrontLegY;
        this.leftFrontLeg.y = this.standFrontLegY;
        this.rightBackLeg.yRot = 0.0F;
        this.leftBackLeg.yRot = 0.0F;
        this.rightFrontLeg.yRot = 0.0F;
        this.leftFrontLeg.yRot = 0.0F;
        float stride = Mth.cos(t * 1.1F) * 0.75F;
        this.leftBackLeg.xRot = stride;
        this.rightBackLeg.xRot = -stride;
        this.rightFrontLeg.xRot = stride;
        this.leftFrontLeg.xRot = -stride;
    }

    @Override
    public void setupAnim(Capybara entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        Profile p = this.profile;
        // One model instance serves every capybara of its age: undo whatever an activity pose last wrote
        this.body.xScale = 1.0F;
        this.body.yScale = 1.0F;
        this.body.zScale = 1.0F;
        this.head.zRot = 0.0F;
        this.rightBackLeg.zRot = 0.0F;
        this.leftBackLeg.zRot = 0.0F;
        this.rightFrontLeg.zRot = 0.0F;
        this.leftFrontLeg.zRot = 0.0F;

        this.earRight.xRot = p.earPitch();
        this.earRight.yRot = -p.earYaw();
        this.body.xRot = p.bodyPitch();
        this.hat.xRot = p.hatPitch();
        this.earLeft.xRot = p.earPitch();
        this.earLeft.yRot = p.earYaw();

        this.head.xRot = headPitch * (Mth.PI / 180f);
        this.head.yRot = headYaw * (Mth.PI / 180f);
        this.body.yRot = 0;
        this.body.zRot = Mth.cos(limbAngle * 0.4f) * p.waddle() * limbDistance;

        if (entity.isInWater()) {
            // One model instance renders every capybara of its age, so every absolute value the other
            // branches write is reset here; otherwise a sit -> swim switch keeps the sat Ys and leg yaw.
            this.body.y = this.standBodyY;
            this.head.y = this.standHeadY;
            this.rightBackLeg.y = this.standBackLegY;
            this.leftBackLeg.y = this.standBackLegY;
            this.rightFrontLeg.y = this.standFrontLegY;
            this.leftFrontLeg.y = this.standFrontLegY;
            this.rightBackLeg.yRot = 0.0F;
            this.leftBackLeg.yRot = 0.0F;
            this.rightFrontLeg.yRot = 0.0F;
            this.leftFrontLeg.yRot = 0.0F;

            float paddle = Mth.cos(p.walkPhase() + animationProgress * 0.4f);
            this.body.yRot = Mth.cos(animationProgress * 0.4f) * p.swimBodyYaw();
            this.body.zRot = 0;
            this.leftBackLeg.xRot  = paddle * p.swimBackAmp() + p.swimLegBias();
            this.rightBackLeg.xRot = paddle * -p.swimBackAmp() + p.swimLegBias();
            this.rightFrontLeg.xRot = paddle * p.swimFrontAmp() + p.swimLegBias();
            this.leftFrontLeg.xRot  = paddle * -p.swimFrontAmp() + p.swimLegBias();
            this.head.xRot += Mth.cos(animationProgress * 0.4f) * p.swimHeadBob() + p.swimHeadPitch();
        } else {
            CapybaraActivity activity = entity.getActivity();
            if (activity == CapybaraActivity.SNOOZE) {
                poseSnooze(entity);
            } else if (activity == CapybaraActivity.WALLOW) {
                poseWallow(entity);
            } else if (activity == CapybaraActivity.TAIL_CHASE) {
                poseTailChase(entity);
            } else if (entity.isInSittingPose()) {
                this.body.y = p.sitBodyY();
                this.body.yRot = 0.0F;
                this.rightBackLeg.y = p.sitBackLegY();
                this.rightBackLeg.yRot = -p.sitLegYaw();
                this.rightBackLeg.xRot = p.sitLegPitch();
                this.leftBackLeg.y = p.sitBackLegY();
                this.leftBackLeg.yRot = p.sitLegYaw();
                this.leftBackLeg.xRot = p.sitLegPitch();
                this.rightFrontLeg.y = p.sitFrontLegY();
                this.rightFrontLeg.yRot = p.sitLegYaw();
                this.rightFrontLeg.xRot = -p.sitLegPitch();
                this.leftFrontLeg.y = p.sitFrontLegY();
                this.leftFrontLeg.yRot = -p.sitLegYaw();
                this.leftFrontLeg.xRot = -p.sitLegPitch();
                this.head.y = p.sitHeadY();
            } else {
                this.body.y = this.standBodyY;
                this.body.yRot = 0.0F;
                this.rightBackLeg.y = this.standBackLegY;
                this.rightBackLeg.yRot = 0.0F;
                this.leftBackLeg.y = this.standBackLegY;
                this.leftBackLeg.yRot = 0.0F;
                this.rightFrontLeg.y = this.standFrontLegY;
                this.rightFrontLeg.yRot = 0.0F;
                this.leftFrontLeg.y = this.standFrontLegY;
                this.leftFrontLeg.yRot = 0.0F;
                this.head.y = this.standHeadY;

                float stride = Mth.cos(p.walkPhase() + limbAngle * 0.4f) * p.swing() * limbDistance;
                this.leftBackLeg.xRot  = stride;
                this.rightBackLeg.xRot = -stride;
                this.rightFrontLeg.xRot = stride;
                this.leftFrontLeg.xRot  = -stride;
            }
        }
    }
}
