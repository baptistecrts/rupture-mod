package fr.baptistecrts.rupture.client;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.baptistecrts.rupture.RuptureMod;
import fr.baptistecrts.rupture.entity.VerminEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.resources.ResourceLocation;

public class VerminRenderer extends SpiderRenderer<VerminEntity> {
    private final ResourceLocation texture;
    private final float scale;

    public VerminRenderer(EntityRendererProvider.Context ctx, String name, float scale) {
        super(ctx);
        this.texture = new ResourceLocation(RuptureMod.MODID, "textures/entity/" + name + ".png");
        this.scale = scale;
        this.shadowRadius = 0.8F * scale;
    }

    @Override
    protected void scale(VerminEntity entity, PoseStack pose, float partialTick) {
        pose.scale(scale, scale, scale);
    }

    @Override
    public ResourceLocation getTextureLocation(VerminEntity entity) {
        return texture;
    }
}
