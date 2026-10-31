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
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class CapybaraSaddleLayer extends RenderLayer<Capybara, CapybaraModel> {
    private static final ResourceLocation SADDLE = CapybaraUAM.rl("textures/entity/capybara_saddle.png");
    private final CapybaraModel saddleModel;

    public CapybaraSaddleLayer(RenderLayerParent<Capybara, CapybaraModel> parent, EntityModelSet modelSet) {
        super(parent);
        this.saddleModel = new CapybaraModel(modelSet.bakeLayer(CapybaraUAMClient.CAPYBARA_SADDLE));
    }

    @Override
    public void render(PoseStack matrices, MultiBufferSource vertexConsumers, int light, Capybara entity,
                       float limbAngle, float limbDistance, float tickDelta,
                       float animationProgress, float headYaw, float headPitch) {
        if (entity.isBaby() || !entity.isSaddled() || entity.isInvisible()) {
            return;
        }
        this.getParentModel().copyPropertiesTo(this.saddleModel);
        this.saddleModel.prepareMobModel(entity, limbAngle, limbDistance, tickDelta);
        this.saddleModel.setupAnim(entity, limbAngle, limbDistance, animationProgress, headYaw, headPitch);
        VertexConsumer buf = vertexConsumers.getBuffer(RenderType.entityCutoutNoCull(SADDLE));
        // 1.20.1 renderToBuffer requires explicit RGBA floats (removed in 1.21)
        this.saddleModel.renderToBuffer(matrices, buf, light, OverlayTexture.NO_OVERLAY, 1.0f, 1.0f, 1.0f, 1.0f);
    }
}
