package fr.baptistecrts.rupture.client;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.baptistecrts.rupture.RuptureMod;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** Rendu des créatures du mod, avec une couche lumineuse (yeux, poches d'acide, plaques). */
public class ModMobRenderer<T extends Mob, M extends EntityModel<T>> extends MobRenderer<T, M> {
    private final ResourceLocation texture;
    private final float scale;

    public ModMobRenderer(EntityRendererProvider.Context ctx, M model, String name, float scale, float shadow) {
        super(ctx, model, shadow);
        this.texture = new ResourceLocation(RuptureMod.MODID, "textures/entity/" + name + ".png");
        this.scale = scale;
        final RenderType glow = RenderType.eyes(new ResourceLocation(RuptureMod.MODID, "textures/entity/" + name + "_glow.png"));
        this.addLayer(new EyesLayer<T, M>(this) {
            @Override
            public RenderType renderType() {
                return glow;
            }
        });
    }

    @Override
    protected void scale(T entity, PoseStack pose, float partialTick) {
        float s = entity.isBaby() ? scale * 0.5F : scale;
        pose.scale(s, s, s);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return texture;
    }
}
