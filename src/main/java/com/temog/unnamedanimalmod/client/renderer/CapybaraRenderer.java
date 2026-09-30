package com.temog.unnamedanimalmod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.temog.unnamedanimalmod.CapybaraUAM;
import com.temog.unnamedanimalmod.client.CapybaraUAMClient;
import com.temog.unnamedanimalmod.client.model.CapybaraModel;
import com.temog.unnamedanimalmod.client.renderer.layer.CapybaraArmorLayer;
import com.temog.unnamedanimalmod.client.renderer.layer.CapybaraChestLayer;
import com.temog.unnamedanimalmod.client.renderer.layer.CapybaraSaddleLayer;
import com.temog.unnamedanimalmod.common.entity.Capybara;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

import java.util.Locale;

public class CapybaraRenderer extends MobRenderer<Capybara, CapybaraModel> {
    private static final ResourceLocation TEXTURE = CapybaraUAM.rl("textures/entity/capybara.png");
    private static final ResourceLocation ALBINO = CapybaraUAM.rl("textures/entity/capybara_albino.png");
    private static final ResourceLocation MARIO  = CapybaraUAM.rl("textures/entity/mario.png");

    public CapybaraRenderer(EntityRendererProvider.Context context) {
        super(context, new CapybaraModel(context.bakeLayer(CapybaraUAMClient.CAPYBARA)), 0.5f);
        this.addLayer(new CapybaraArmorLayer(this, context.getModelSet()));
        this.addLayer(new CapybaraChestLayer(this));
        // Added last and baked 0.25 model pixels beyond the armour mesh, ensuring
        // the saddle remains the outermost visible equipment layer.
        this.addLayer(new CapybaraSaddleLayer(this, context.getModelSet()));
    }

    @Override
    public ResourceLocation getTextureLocation(Capybara entity) {
        if (entity.getName().getString().toLowerCase(Locale.ROOT).equals("mario")) {
            return MARIO;
        }
        return entity.isAlbino() ? ALBINO : TEXTURE;
    }

    @Override
    protected void setupRotations(Capybara entity, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTick) {
        super.setupRotations(entity, poseStack, ageInTicks, rotationYaw, partialTick);
        poseStack.scale(0.77f, 0.77f, 0.77f);
        if (entity.isInWater() && !entity.isBaby()) {
            poseStack.translate(0, -0.625, 0);
        }
    }
}
