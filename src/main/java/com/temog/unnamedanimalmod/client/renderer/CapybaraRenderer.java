package com.temog.unnamedanimalmod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.temog.unnamedanimalmod.CapybaraUAM;
import com.temog.unnamedanimalmod.client.CapybaraUAMClient;
import com.temog.unnamedanimalmod.client.model.CapybaraModel;
import com.temog.unnamedanimalmod.client.renderer.layer.CapybaraArmorLayer;
import com.temog.unnamedanimalmod.client.renderer.layer.CapybaraChestLayer;
import com.temog.unnamedanimalmod.client.renderer.layer.CapybaraMudLayer;
import com.temog.unnamedanimalmod.client.renderer.layer.CapybaraSaddleLayer;
import com.temog.unnamedanimalmod.common.entity.Capybara;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.Locale;

public class CapybaraRenderer extends MobRenderer<Capybara, CapybaraModel> {
    /** How far a wallowing body drops below its standing height (scaled units, applied after the 0.77 scale). */
    private static final float WALLOW_SINK = 0.23f;
    private static final float WALLOW_SINK_PUP = 0.15f;
    private static final ResourceLocation TEXTURE = CapybaraUAM.rl("textures/entity/capybara.png");
    private static final ResourceLocation ALBINO = CapybaraUAM.rl("textures/entity/capybara_albino.png");
    private static final ResourceLocation MARIO  = CapybaraUAM.rl("textures/entity/mario.png");
    private static final ResourceLocation PUP = CapybaraUAM.rl("textures/entity/capybara_pup.png");
    private static final ResourceLocation ALBINO_PUP = CapybaraUAM.rl("textures/entity/capybara_pup_albino.png");
    private static final ResourceLocation MARIO_PUP  = CapybaraUAM.rl("textures/entity/capybara_pup_mario.png");

    // Pups use their own bespoke mesh; the active model is swapped per entity in render().
    private final CapybaraModel adultModel;
    private final CapybaraModel pupModel;

    public CapybaraRenderer(EntityRendererProvider.Context context) {
        super(context, new CapybaraModel(context.bakeLayer(CapybaraUAMClient.CAPYBARA)), 0.5f);
        this.adultModel = this.getModel();
        this.pupModel = new CapybaraModel(context.bakeLayer(CapybaraUAMClient.CAPYBARA_PUP), CapybaraModel.PUP);
        // Mud first: its 0.1 px mesh sits under the 0.25 px armour and 0.5 px saddle meshes
        this.addLayer(new CapybaraMudLayer(this, context.getModelSet()));
        this.addLayer(new CapybaraArmorLayer(this, context.getModelSet()));
        this.addLayer(new CapybaraChestLayer(this));
        // Added last and baked 0.25 model pixels beyond the armour mesh, ensuring
        // the saddle remains the outermost visible equipment layer.
        this.addLayer(new CapybaraSaddleLayer(this, context.getModelSet()));
    }

    @Override
    public void render(Capybara entity, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        // Swap before super.render: it writes young/riding to the model and the layers read it back
        // through getParentModel(). Restored afterwards so nothing else sees the pup model.
        this.model = entity.isBaby() ? this.pupModel : this.adultModel;
        try {
            super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        } finally {
            this.model = this.adultModel;
        }
    }

    @Override
    public ResourceLocation getTextureLocation(Capybara entity) {
        boolean baby = entity.isBaby();
        if (entity.getName().getString().toLowerCase(Locale.ROOT).equals("mario")) {
            return baby ? MARIO_PUP : MARIO;
        }
        if (entity.isAlbino()) {
            return baby ? ALBINO_PUP : ALBINO;
        }
        return baby ? PUP : TEXTURE;
    }

    @Override
    protected void setupRotations(Capybara entity, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTick) {
        super.setupRotations(entity, poseStack, ageInTicks, rotationYaw, partialTick);
        if (entity.isTailChasing()) {
            // A pup chasing its tail: the whole body spins (hitbox and heading stay put); 26 degrees a tick
            float ticks = (int) entity.level().getGameTime() - entity.getActivityStart() + partialTick;
            poseStack.mulPose(Axis.YP.rotationDegrees(ticks * 26.0f));
        }
        poseStack.scale(0.77f, 0.77f, 0.77f);
        if (entity.isWallowing()) {
            // Settles into the mud over the first ~0.6 s: the body drops below the block's top face, which hides the
            // submerged part (vanilla mud only dips 2 px; nothing pulls entities in, so this is our own render sink)
            float t = (int) entity.level().getGameTime() - entity.getActivityStart() + partialTick;
            float ease = Mth.clamp(t / 12.0f, 0.0f, 1.0f);
            ease = ease * ease * (3.0f - 2.0f * ease);
            poseStack.translate(0, -0.04 - (entity.isBaby() ? WALLOW_SINK_PUP : WALLOW_SINK) * ease, 0);
        }
        if (entity.isInWater()) {
            // Body sink comes from the active model's profile (adult 0.625, pup own value)
            poseStack.translate(0, -this.getModel().swimSink(), 0);
        }
    }
}
