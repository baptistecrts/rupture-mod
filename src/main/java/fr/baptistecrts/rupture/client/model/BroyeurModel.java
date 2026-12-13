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
public class BroyeurModel<T extends Entity> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(RuptureMod.MODID, "broyeur"), "main");
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart carapace;
    private final ModelPart ridge;
    private final ModelPart head;
    private final ModelPart hornL;
    private final ModelPart hornR;
    private final ModelPart clawR;
    private final ModelPart tipR;
    private final ModelPart clawL;
    private final ModelPart tipL;
    private final ModelPart legR1;
    private final ModelPart legL1;
    private final ModelPart legR2;
    private final ModelPart legL2;
    private final ModelPart legR3;
    private final ModelPart legL3;

    public BroyeurModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.carapace = root.getChild("body").getChild("carapace");
        this.ridge = root.getChild("body").getChild("ridge");
        this.head = root.getChild("head");
        this.hornL = root.getChild("head").getChild("horn_l");
        this.hornR = root.getChild("head").getChild("horn_r");
        this.clawR = root.getChild("claw_r");
        this.tipR = root.getChild("claw_r").getChild("tip_r");
        this.clawL = root.getChild("claw_l");
        this.tipL = root.getChild("claw_l").getChild("tip_l");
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
        PartDefinition pd_body = partRoot.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-7F, -4F, -9F, 14F, 8F, 18F), PartPose.offsetAndRotation(0F, 13F, 0F, 0F, 0F, 0F));
        PartDefinition pd_carapace = pd_body.addOrReplaceChild("carapace", CubeListBuilder.create().texOffs(64, 0).addBox(-8F, -7F, -8F, 16F, 3F, 16F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition pd_ridge = pd_body.addOrReplaceChild("ridge", CubeListBuilder.create().texOffs(0, 26).addBox(-1F, -9F, -7F, 2F, 2F, 14F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition pd_head = partRoot.addOrReplaceChild("head", CubeListBuilder.create().texOffs(32, 26).addBox(-5F, -4F, -6F, 10F, 7F, 6F), PartPose.offsetAndRotation(0F, 14F, -9F, 0F, 0F, 0F));
        PartDefinition pd_horn_l = pd_head.addOrReplaceChild("horn_l", CubeListBuilder.create().texOffs(112, 26).addBox(2F, -8F, -4F, 2F, 5F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, -0.3F, 0F, 0.25F));
        PartDefinition pd_horn_r = pd_head.addOrReplaceChild("horn_r", CubeListBuilder.create().texOffs(120, 26).addBox(-4F, -8F, -4F, 2F, 5F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, -0.3F, 0F, -0.25F));
        PartDefinition pd_claw_r = partRoot.addOrReplaceChild("claw_r", CubeListBuilder.create().texOffs(64, 26).addBox(-2F, -1F, -9F, 3F, 3F, 9F), PartPose.offsetAndRotation(-6F, 17F, -10F, 0F, 0.3F, 0F));
        PartDefinition pd_tip_r = pd_claw_r.addOrReplaceChild("tip_r", CubeListBuilder.create().texOffs(60, 48).addBox(-2F, 1F, -12F, 3F, 1F, 4F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition pd_claw_l = partRoot.addOrReplaceChild("claw_l", CubeListBuilder.create().texOffs(88, 26).addBox(-1F, -1F, -9F, 3F, 3F, 9F), PartPose.offsetAndRotation(6F, 17F, -10F, 0F, -0.3F, 0F));
        PartDefinition pd_tip_l = pd_claw_l.addOrReplaceChild("tip_l", CubeListBuilder.create().texOffs(74, 48).addBox(-1F, 1F, -12F, 3F, 1F, 4F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition pd_leg_r1 = partRoot.addOrReplaceChild("leg_r1", CubeListBuilder.create().texOffs(0, 42).addBox(-12F, -1F, -1F, 12F, 3F, 3F), PartPose.offsetAndRotation(-7F, 17F, -5F, 0F, 0F, 0F));
        PartDefinition pd_leg_l1 = partRoot.addOrReplaceChild("leg_l1", CubeListBuilder.create().texOffs(30, 42).addBox(0F, -1F, -1F, 12F, 3F, 3F), PartPose.offsetAndRotation(7F, 17F, -5F, 0F, 0F, 0F));
        PartDefinition pd_leg_r2 = partRoot.addOrReplaceChild("leg_r2", CubeListBuilder.create().texOffs(60, 42).addBox(-12F, -1F, -1F, 12F, 3F, 3F), PartPose.offsetAndRotation(-7F, 17F, 0F, 0F, 0F, 0F));
        PartDefinition pd_leg_l2 = partRoot.addOrReplaceChild("leg_l2", CubeListBuilder.create().texOffs(90, 42).addBox(0F, -1F, -1F, 12F, 3F, 3F), PartPose.offsetAndRotation(7F, 17F, 0F, 0F, 0F, 0F));
        PartDefinition pd_leg_r3 = partRoot.addOrReplaceChild("leg_r3", CubeListBuilder.create().texOffs(0, 48).addBox(-12F, -1F, -1F, 12F, 3F, 3F), PartPose.offsetAndRotation(-7F, 17F, 5F, 0F, 0F, 0F));
        PartDefinition pd_leg_l3 = partRoot.addOrReplaceChild("leg_l3", CubeListBuilder.create().texOffs(30, 48).addBox(0F, -1F, -1F, 12F, 3F, 3F), PartPose.offsetAndRotation(7F, 17F, 5F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);

        float q = (float) Math.PI / 4F;
        legR1.zRot = -q * 0.78F; legL1.zRot = q * 0.78F;
        legR2.zRot = -q * 0.7F; legL2.zRot = q * 0.7F;
        legR3.zRot = -q * 0.78F; legL3.zRot = q * 0.78F;
        legR1.yRot = -q * 0.9F; legL1.yRot = q * 0.9F;
        legR3.yRot = q * 0.9F; legL3.yRot = -q * 0.9F;
        float sp = limbSwing * 0.6662F * 0.7F;
        float a1 = -(Mth.cos(sp * 2F) * 0.3F) * limbSwingAmount;
        float a2 = -(Mth.cos(sp * 2F + (float) Math.PI) * 0.3F) * limbSwingAmount;
        float a3 = -(Mth.cos(sp * 2F + (float) Math.PI / 2F) * 0.3F) * limbSwingAmount;
        float b1 = Math.abs(Mth.sin(sp) * 0.3F) * limbSwingAmount;
        float b2 = Math.abs(Mth.sin(sp + (float) Math.PI) * 0.3F) * limbSwingAmount;
        float b3 = Math.abs(Mth.sin(sp + (float) Math.PI / 2F) * 0.3F) * limbSwingAmount;
        legR1.yRot += a1; legL1.yRot -= a1; legR2.yRot += a2; legL2.yRot -= a2; legR3.yRot += a3; legL3.yRot -= a3;
        legR1.zRot += b1; legL1.zRot -= b1; legR2.zRot += b2; legL2.zRot -= b2; legR3.zRot += b3; legL3.zRot -= b3;
        head.yRot = netHeadYaw * ((float) Math.PI / 180F) * 0.7F;
        head.xRot = headPitch * ((float) Math.PI / 180F) * 0.7F;

        float atk = this.attackTime;
        clawR.xRot = -atk * 1.4F + Mth.sin(ageInTicks * 0.08F) * 0.05F;
        clawL.xRot = -atk * 1.4F - Mth.sin(ageInTicks * 0.08F) * 0.05F;

    }
}
