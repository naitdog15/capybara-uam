package com.temog.unnamedanimalmod.client.renderer.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.temog.unnamedanimalmod.UAMCapybaras;
import com.temog.unnamedanimalmod.client.ClientEvents;
import com.temog.unnamedanimalmod.client.model.CapybaraModel;
import com.temog.unnamedanimalmod.common.entity.Capybara;
import com.temog.unnamedanimalmod.common.item.ArmorCrackiness;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.ItemStack;

/**
 * Vanilla wolf-armor rendering model: an untinted base texture (scute plates,
 * straps) plus an optional padding overlay that is tinted with the
 * armour's custom dye colour, then translucent crack overlays. As with vanilla
 * wolf armour, the tint overlay is absent when the armour has not been dyed.
 */
public class CapybaraArmorLayer extends RenderLayer<Capybara, CapybaraModel> {
    private static final ResourceLocation BASE =
            UAMCapybaras.rl("textures/entity/armor/capybara_armor.png");
    private static final ResourceLocation OVERLAY =
            UAMCapybaras.rl("textures/entity/armor/capybara_armor_overlay.png");
    private static final ResourceLocation CRACK_LOW =
            UAMCapybaras.rl("textures/entity/armor/capybara_armor_crackiness_low.png");
    private static final ResourceLocation CRACK_MEDIUM =
            UAMCapybaras.rl("textures/entity/armor/capybara_armor_crackiness_medium.png");
    private static final ResourceLocation CRACK_HIGH =
            UAMCapybaras.rl("textures/entity/armor/capybara_armor_crackiness_high.png");

    // Own bake of the inflated armour mesh — NOT the parent model instance, so the
    // overlay sits proud of the fur; posed each frame from the parent's state.
    private final CapybaraModel armorModel;

    public CapybaraArmorLayer(RenderLayerParent<Capybara, CapybaraModel> parent, EntityModelSet modelSet) {
        super(parent);
        this.armorModel = new CapybaraModel(modelSet.bakeLayer(ClientEvents.CAPYBARA_ARMOR));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int light, Capybara entity,
                       float limbSwing, float limbSwingAmount, float partialTicks,
                       float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity.isBaby() || !entity.hasArmor() || entity.isInvisible()) {
            return;
        }
        ItemStack armor = entity.getArmorItem();
        this.getParentModel().copyPropertiesTo(this.armorModel); // young/riding flags
        this.armorModel.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
        this.armorModel.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        // 1.20.1 renderToBuffer requires explicit RGBA floats (removed in 1.21)
        VertexConsumer buf = buffer.getBuffer(RenderType.entityCutoutNoCull(BASE));
        this.armorModel.renderToBuffer(poseStack, buf, light, OverlayTexture.NO_OVERLAY, 1.0f, 1.0f, 1.0f, 1.0f);

        // Vanilla wolf-armour parity: undyed armour is just the base texture. The
        // overlay only exists once a custom dye colour has been applied.
        if (armor.getItem() instanceof DyeableLeatherItem dyeable && dyeable.hasCustomColor(armor)) {
            int color = dyeable.getColor(armor);
            float r = (color >> 16 & 255) / 255.0f;
            float g = (color >> 8 & 255) / 255.0f;
            float b = (color & 255) / 255.0f;
            VertexConsumer overlayBuf = buffer.getBuffer(RenderType.entityCutoutNoCull(OVERLAY));
            this.armorModel.renderToBuffer(poseStack, overlayBuf, light, OverlayTexture.NO_OVERLAY, r, g, b, 1.0f);
        }

        ResourceLocation crack = switch (ArmorCrackiness.of(armor)) {
            case LOW -> CRACK_LOW;
            case MEDIUM -> CRACK_MEDIUM;
            case HIGH -> CRACK_HIGH;
            case NONE -> null;
        };
        if (crack != null) {
            // Same model instance = identical depth values, so the translucent crack
            // pass layers cleanly over the armour with no z-fighting.
            VertexConsumer crackBuf = buffer.getBuffer(RenderType.entityTranslucent(crack));
            this.armorModel.renderToBuffer(poseStack, crackBuf, light, OverlayTexture.NO_OVERLAY, 1.0f, 1.0f, 1.0f, 1.0f);
        }
    }
}
