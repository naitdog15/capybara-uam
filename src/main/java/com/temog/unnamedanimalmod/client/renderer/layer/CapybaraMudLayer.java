package com.temog.unnamedanimalmod.client.renderer.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.temog.unnamedanimalmod.CapybaraUAM;
import com.temog.unnamedanimalmod.client.CapybaraUAMClient;
import com.temog.unnamedanimalmod.client.model.CapybaraModel;
import com.temog.unnamedanimalmod.common.entity.Capybara;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

/**
 * The mud coat after a bath: splash (during it), wet, then dry, each its own overlay texture on a copy of the model
 * inflated 0.1 px (so it sits under the armour and saddle meshes). Posed like the parent each frame, so it follows
 * every activity pose. Adult and pup have their own mesh and so their own overlay sheets.
 */
public class CapybaraMudLayer extends RenderLayer<Capybara, CapybaraModel> {
    // Indexed by Capybara.MUD_* stage; stage 0 (clean) never renders
    private static final ResourceLocation[] ADULT = {
            null,
            CapybaraUAM.rl("textures/entity/mud/adult_splash.png"),
            CapybaraUAM.rl("textures/entity/mud/adult_wet.png"),
            CapybaraUAM.rl("textures/entity/mud/adult_dry.png")};
    private static final ResourceLocation[] PUP = {
            null,
            CapybaraUAM.rl("textures/entity/mud/pup_splash.png"),
            CapybaraUAM.rl("textures/entity/mud/pup_wet.png"),
            CapybaraUAM.rl("textures/entity/mud/pup_dry.png")};

    // Multiplied into the overlay by Capybara.MUD_TINT_*: as painted, warm brown (silt, peat), cool blue-grey (Aether mud)
    private static final float[][] TINTS = {
            {1.0f, 1.0f, 1.0f},
            {1.0f, 0.86f, 0.66f},
            {0.74f, 0.86f, 1.0f}};

    private final CapybaraModel adultMud;
    private final CapybaraModel pupMud;

    public CapybaraMudLayer(RenderLayerParent<Capybara, CapybaraModel> parent, EntityModelSet modelSet) {
        super(parent);
        this.adultMud = new CapybaraModel(modelSet.bakeLayer(CapybaraUAMClient.CAPYBARA_MUD));
        this.pupMud = new CapybaraModel(modelSet.bakeLayer(CapybaraUAMClient.CAPYBARA_PUP_MUD), CapybaraModel.PUP);
    }

    @Override
    public void render(PoseStack matrices, MultiBufferSource vertexConsumers, int light, Capybara entity,
                       float limbAngle, float limbDistance, float tickDelta,
                       float animationProgress, float headYaw, float headPitch) {
        int stage = entity.getMudStage();
        if (stage <= 0 || stage >= ADULT.length || entity.isInvisible()) {
            return;
        }
        CapybaraModel model = entity.isBaby() ? this.pupMud : this.adultMud;
        this.getParentModel().copyPropertiesTo(model); // young/riding flags
        model.prepareMobModel(entity, limbAngle, limbDistance, tickDelta);
        model.setupAnim(entity, limbAngle, limbDistance, animationProgress, headYaw, headPitch);
        VertexConsumer buf = vertexConsumers.getBuffer(RenderType.entityCutoutNoCull((entity.isBaby() ? PUP : ADULT)[stage]));
        // Same overlay as the body, so the red hurt flash and the death tint cover the mud too
        float[] tint = TINTS[Math.max(0, Math.min(entity.getMudTint(), TINTS.length - 1))];
        model.renderToBuffer(matrices, buf, light, LivingEntityRenderer.getOverlayCoords(entity, 0.0f), tint[0], tint[1], tint[2], 1.0f);
    }
}
