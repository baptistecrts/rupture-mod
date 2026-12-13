package fr.baptistecrts.rupture.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import fr.baptistecrts.rupture.blockentity.ConveyorBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class ConveyorRenderer implements BlockEntityRenderer<ConveyorBlockEntity> {
    public ConveyorRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public void render(ConveyorBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        ItemStack stack = be.getItem();
        if (stack.isEmpty()) return;
        Direction dir = be.facing();
        float t = Math.min(1.0F, (be.progress + partialTick) / ConveyorBlockEntity.TRAVEL);
        float offset = (t - 0.5F) * 0.9F;
        pose.pushPose();
        pose.translate(0.5 + dir.getStepX() * offset, 0.32, 0.5 + dir.getStepZ() * offset);
        pose.mulPose(Axis.YP.rotationDegrees(-dir.toYRot()));
        pose.mulPose(Axis.XP.rotationDegrees(90));
        pose.scale(0.45F, 0.45F, 0.45F);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, light, overlay, pose, buffers, be.getLevel(), (int) be.getBlockPos().asLong());
        pose.popPose();
    }
}
