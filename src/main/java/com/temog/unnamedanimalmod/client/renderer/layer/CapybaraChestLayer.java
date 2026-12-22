package com.temog.unnamedanimalmod.client.renderer.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.temog.unnamedanimalmod.UAMCapybaras;
import com.temog.unnamedanimalmod.client.model.CapybaraModel;
import com.temog.unnamedanimalmod.common.entity.Capybara;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class CapybaraChestLayer extends RenderLayer<Capybara, CapybaraModel> {
    private static final ResourceLocation SINGLE_CHEST = UAMCapybaras.rl("textures/entity/single_chest.png");
    private static final ResourceLocation DOUBLE_CHEST = UAMCapybaras.rl("textures/entity/double_chest.png");
    private static final ResourceLocation ENDER_CHEST = UAMCapybaras.rl("textures/entity/ender_chest.png");
    private static final ResourceLocation SHULKER_BOX = UAMCapybaras.rl("textures/entity/shulker_box.png");

    public CapybaraChestLayer(RenderLayerParent<Capybara, CapybaraModel> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int light, Capybara entity,
                       float limbSwing, float limbSwingAmount, float partialTicks,
                       float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity.isBaby()) {
            return; // pups can't carry chests; the pup mesh has no chest UVs
        }
        final int containerType = entity.getContainerType();
        if (containerType != Capybara.CONTAINER_NONE) {
            CapybaraModel model = this.getParentModel();
            model.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
            model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            ResourceLocation texture = switch (containerType) {
                case Capybara.CONTAINER_ENDER_CHEST -> ENDER_CHEST;
                case Capybara.CONTAINER_SHULKER_BOX -> SHULKER_BOX;
                default -> entity.getChestCount() > 1 ? DOUBLE_CHEST : SINGLE_CHEST;
            };
            VertexConsumer buf = buffer.getBuffer(RenderType.entityCutoutNoCull(texture));
            // 1.20.1 renderToBuffer requires explicit RGBA floats (removed in 1.21)
            model.renderToBuffer(poseStack, buf, light, OverlayTexture.NO_OVERLAY, 1.0f, 1.0f, 1.0f, 1.0f);
        }
    }
}
