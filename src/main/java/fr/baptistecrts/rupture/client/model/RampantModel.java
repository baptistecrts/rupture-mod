package fr.baptistecrts.rupture.client.model;

// Fichier généré par scripts/gen_mobs.py : modifier le script plutôt que ce fichier.
import fr.baptistecrts.rupture.RuptureMod;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

@SuppressWarnings("unused")
public class RampantModel<T extends Entity> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(RuptureMod.MODID, "rampant"), "main");
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart abdomen;
    private final ModelPart spike1;
    private final ModelPart spike2;
    private final ModelPart spike3;
    private final ModelPart head;
    private final ModelPart mandibleL;
    private final ModelPart mandibleR;
    private final ModelPart legR1;
    private final ModelPart legL1;
    private final ModelPart legR2;
    private final ModelPart legL2;
    private final ModelPart legR3;
    private final ModelPart legL3;

    public RampantModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.abdomen = root.getChild("abdomen");
        this.spike1 = root.getChild("abdomen").getChild("spike1");
        this.spike2 = root.getChild("abdomen").getChild("spike2");
        this.spike3 = root.getChild("abdomen").getChild("spike3");
        this.head = root.getChild("head");
        this.mandibleL = root.getChild("head").getChild("mandible_l");
        this.mandibleR = root.getChild("head").getChild("mandible_r");
        this.legR1 = root.getChild("leg_r1");
        this.legL1 = root.getChild("leg_l1");
        this.legR2 = root.getChild("leg_r2");
        this.legL2 = root.getChild("leg_l2");
        this.legR3 = root.getChild("leg_r3");
        this.legL3 = root.getChild("leg_l3");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition partRoot = mesh.getRoot();
        PartDefinition pd_body = partRoot.addOrReplaceChild("body", CubeListBuilder.create().texOffs(36, 0).addBox(-3F, -2F, -4F, 6F, 4F, 8F), PartPose.offsetAndRotation(0F, 17F, 0F, 0F, 0F, 0F));
        PartDefinition pd_abdomen = partRoot.addOrReplaceChild("abdomen", CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -3F, 0F, 8F, 6F, 10F), PartPose.offsetAndRotation(0F, 16F, 3F, -0.25F, 0F, 0F));
        PartDefinition pd_spike1 = pd_abdomen.addOrReplaceChild("spike1", CubeListBuilder.create().texOffs(42, 16).addBox(-1F, -3F, 1F, 2F, 2F, 2F), PartPose.offsetAndRotation(0F, -3F, 0F, 0F, 0F, 0F));
        PartDefinition pd_spike2 = pd_abdomen.addOrReplaceChild("spike2", CubeListBuilder.create().texOffs(50, 16).addBox(-1F, -3F, 4F, 2F, 2F, 2F), PartPose.offsetAndRotation(0F, -3F, 0F, 0F, 0F, 0F));
        PartDefinition pd_spike3 = pd_abdomen.addOrReplaceChild("spike3", CubeListBuilder.create().texOffs(0, 26).addBox(-1F, -3F, 7F, 2F, 2F, 2F), PartPose.offsetAndRotation(0F, -2F, 0F, 0F, 0F, 0F));
        PartDefinition pd_head = partRoot.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 16).addBox(-3F, -3F, -5F, 6F, 5F, 5F), PartPose.offsetAndRotation(0F, 17F, -4F, 0F, 0F, 0F));
        PartDefinition pd_mandible_l = pd_head.addOrReplaceChild("mandible_l", CubeListBuilder.create().texOffs(22, 16).addBox(0F, 0F, -4F, 1F, 1F, 4F), PartPose.offsetAndRotation(1F, 1F, -5F, 0F, -0.3F, 0F));
        PartDefinition pd_mandible_r = pd_head.addOrReplaceChild("mandible_r", CubeListBuilder.create().texOffs(32, 16).addBox(-1F, 0F, -4F, 1F, 1F, 4F), PartPose.offsetAndRotation(-1F, 1F, -5F, 0F, 0.3F, 0F));
        PartDefinition pd_leg_r1 = partRoot.addOrReplaceChild("leg_r1", CubeListBuilder.create().texOffs(8, 26).addBox(-12F, -1F, -1F, 12F, 2F, 2F), PartPose.offsetAndRotation(-3F, 18F, -3F, 0F, 0F, 0F));
        PartDefinition pd_leg_l1 = partRoot.addOrReplaceChild("leg_l1", CubeListBuilder.create().texOffs(36, 26).addBox(0F, -1F, -1F, 12F, 2F, 2F), PartPose.offsetAndRotation(3F, 18F, -3F, 0F, 0F, 0F));
        PartDefinition pd_leg_r2 = partRoot.addOrReplaceChild("leg_r2", CubeListBuilder.create().texOffs(0, 30).addBox(-12F, -1F, -1F, 12F, 2F, 2F), PartPose.offsetAndRotation(-3F, 18F, 0F, 0F, 0F, 0F));
        PartDefinition pd_leg_l2 = partRoot.addOrReplaceChild("leg_l2", CubeListBuilder.create().texOffs(28, 30).addBox(0F, -1F, -1F, 12F, 2F, 2F), PartPose.offsetAndRotation(3F, 18F, 0F, 0F, 0F, 0F));
        PartDefinition pd_leg_r3 = partRoot.addOrReplaceChild("leg_r3", CubeListBuilder.create().texOffs(0, 34).addBox(-12F, -1F, -1F, 12F, 2F, 2F), PartPose.offsetAndRotation(-3F, 18F, 3F, 0F, 0F, 0F));
        PartDefinition pd_leg_l3 = partRoot.addOrReplaceChild("leg_l3", CubeListBuilder.create().texOffs(28, 34).addBox(0F, -1F, -1F, 12F, 2F, 2F), PartPose.offsetAndRotation(3F, 18F, 3F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);

        float q = (float) Math.PI / 4F;
        legR1.zRot = -q * 0.8F; legL1.zRot = q * 0.8F;
        legR2.zRot = -q * 0.65F; legL2.zRot = q * 0.65F;
        legR3.zRot = -q * 0.8F; legL3.zRot = q * 0.8F;
        legR1.yRot = -q * 0.9F; legL1.yRot = q * 0.9F;
        legR3.yRot = q * 0.9F; legL3.yRot = -q * 0.9F;
        float sp = limbSwing * 0.6662F * 1.0F;
        float a1 = -(Mth.cos(sp * 2F) * 0.4F) * limbSwingAmount;
        float a2 = -(Mth.cos(sp * 2F + (float) Math.PI) * 0.4F) * limbSwingAmount;
        float a3 = -(Mth.cos(sp * 2F + (float) Math.PI / 2F) * 0.4F) * limbSwingAmount;
        float b1 = Math.abs(Mth.sin(sp) * 0.4F) * limbSwingAmount;
        float b2 = Math.abs(Mth.sin(sp + (float) Math.PI) * 0.4F) * limbSwingAmount;
        float b3 = Math.abs(Mth.sin(sp + (float) Math.PI / 2F) * 0.4F) * limbSwingAmount;
        legR1.yRot += a1; legL1.yRot -= a1; legR2.yRot += a2; legL2.yRot -= a2; legR3.yRot += a3; legL3.yRot -= a3;
        legR1.zRot += b1; legL1.zRot -= b1; legR2.zRot += b2; legL2.zRot -= b2; legR3.zRot += b3; legL3.zRot -= b3;
        head.yRot = netHeadYaw * ((float) Math.PI / 180F) * 0.7F;
        head.xRot = headPitch * ((float) Math.PI / 180F) * 0.7F;

        float m = 0.25F + Mth.sin(ageInTicks * 0.35F) * 0.15F;
        mandibleL.yRot = -m; mandibleR.yRot = m;
        abdomen.xRot = -0.25F + Mth.sin(ageInTicks * 0.1F) * 0.05F;

    }
}
