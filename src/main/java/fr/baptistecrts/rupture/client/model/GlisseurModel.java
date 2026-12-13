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
public class GlisseurModel<T extends Entity> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(RuptureMod.MODID, "glisseur"), "main");
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart plates;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart antennaL;
    private final ModelPart antennaR;
    private final ModelPart tail;
    private final ModelPart legFl;
    private final ModelPart legFr;
    private final ModelPart legBl;
    private final ModelPart legBr;

    public GlisseurModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.plates = root.getChild("body").getChild("plates");
        this.neck = root.getChild("neck");
        this.head = root.getChild("neck").getChild("head");
        this.antennaL = root.getChild("neck").getChild("head").getChild("antenna_l");
        this.antennaR = root.getChild("neck").getChild("head").getChild("antenna_r");
        this.tail = root.getChild("tail");
        this.legFl = root.getChild("leg_fl");
        this.legFr = root.getChild("leg_fr");
        this.legBl = root.getChild("leg_bl");
        this.legBr = root.getChild("leg_br");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition partRoot = mesh.getRoot();
        PartDefinition pd_body = partRoot.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -3F, -7F, 8F, 6F, 14F), PartPose.offsetAndRotation(0F, 13F, 0F, 0F, 0F, 0F));
        PartDefinition pd_plates = pd_body.addOrReplaceChild("plates", CubeListBuilder.create().texOffs(0, 20).addBox(-1F, -5F, -6F, 2F, 2F, 12F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition pd_neck = partRoot.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(28, 20).addBox(-2F, -10F, -2F, 4F, 10F, 4F), PartPose.offsetAndRotation(0F, 12F, -6F, 0.35F, 0F, 0F));
        PartDefinition pd_head = pd_neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 34).addBox(-2F, -3F, -6F, 4F, 4F, 7F), PartPose.offsetAndRotation(0F, -10F, 0F, -0.35F, 0F, 0F));
        PartDefinition pd_antenna_l = pd_head.addOrReplaceChild("antenna_l", CubeListBuilder.create().texOffs(16, 45).addBox(1F, -6F, -1F, 1F, 3F, 1F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.3F));
        PartDefinition pd_antenna_r = pd_head.addOrReplaceChild("antenna_r", CubeListBuilder.create().texOffs(20, 45).addBox(-2F, -6F, -1F, 1F, 3F, 1F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.3F));
        PartDefinition pd_tail = partRoot.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(22, 34).addBox(-1F, -1F, 0F, 2F, 2F, 9F), PartPose.offsetAndRotation(0F, 11F, 7F, -0.4F, 0F, 0F));
        PartDefinition pd_leg_fl = partRoot.addOrReplaceChild("leg_fl", CubeListBuilder.create().texOffs(44, 34).addBox(-1F, 0F, -1F, 2F, 8F, 2F), PartPose.offsetAndRotation(3F, 16F, -5F, 0F, 0F, 0F));
        PartDefinition pd_leg_fr = partRoot.addOrReplaceChild("leg_fr", CubeListBuilder.create().texOffs(52, 34).addBox(-1F, 0F, -1F, 2F, 8F, 2F), PartPose.offsetAndRotation(-3F, 16F, -5F, 0F, 0F, 0F));
        PartDefinition pd_leg_bl = partRoot.addOrReplaceChild("leg_bl", CubeListBuilder.create().texOffs(0, 45).addBox(-1F, 0F, -1F, 2F, 8F, 2F), PartPose.offsetAndRotation(3F, 16F, 5F, 0F, 0F, 0F));
        PartDefinition pd_leg_br = partRoot.addOrReplaceChild("leg_br", CubeListBuilder.create().texOffs(8, 45).addBox(-1F, 0F, -1F, 2F, 8F, 2F), PartPose.offsetAndRotation(-3F, 16F, 5F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);

        float sp = limbSwing * 0.6662F;
        legFl.xRot = Mth.cos(sp) * 1.2F * limbSwingAmount;
        legBr.xRot = Mth.cos(sp) * 1.2F * limbSwingAmount;
        legFr.xRot = Mth.cos(sp + (float) Math.PI) * 1.2F * limbSwingAmount;
        legBl.xRot = Mth.cos(sp + (float) Math.PI) * 1.2F * limbSwingAmount;
        neck.xRot = 0.35F + headPitch * ((float) Math.PI / 180F) * 0.5F + Mth.sin(ageInTicks * 0.05F) * 0.05F;
        neck.yRot = netHeadYaw * ((float) Math.PI / 180F) * 0.6F;
        tail.yRot = Mth.sin(ageInTicks * 0.15F) * 0.3F;
        antennaL.zRot = 0.3F + Mth.sin(ageInTicks * 0.2F) * 0.15F;
        antennaR.zRot = -0.3F - Mth.sin(ageInTicks * 0.2F) * 0.15F;

    }
}
