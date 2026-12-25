package com.vwmcompat.bridge.compat.mca.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.vwmcompat.bridge.VwmCompatMod;
import com.vwmcompat.bridge.data.SupernaturalAlignment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;

import java.util.function.BooleanSupplier;

public final class VampireCollarLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(VwmCompatMod.MOD_ID, "textures/entity/villager/vampire_collar.png");

    private final ModelPart collarRoot;
    private final ContextKey<SupernaturalAlignment> alignmentKey;
    private final BooleanSupplier enabled;

    public VampireCollarLayer(
            RenderLayerParent<AvatarRenderState, PlayerModel> parent,
            ContextKey<SupernaturalAlignment> alignmentKey,
            BooleanSupplier enabled
    ) {
        super(parent);
        this.alignmentKey = alignmentKey;
        this.enabled = enabled;
        this.collarRoot = createCollarPart();
    }

    private static ModelPart createCollarPart() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(
                "back_collar",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -2.8F, 1.6F, 9.0F, 3.2F, 1.2F),
                PartPose.rotation(-0.18F, 0.0F, 0.0F)
        );
        root.addOrReplaceChild(
                "left_lapel",
                CubeListBuilder.create().texOffs(0, 4).addBox(-4.6F, -2.2F, -1.4F, 1.1F, 2.6F, 3.4F),
                PartPose.ZERO
        );
        root.addOrReplaceChild(
                "right_lapel",
                CubeListBuilder.create().texOffs(0, 4).addBox(3.5F, -2.2F, -1.4F, 1.1F, 2.6F, 3.4F),
                PartPose.ZERO
        );
        root.addOrReplaceChild(
                "brooch",
                CubeListBuilder.create().texOffs(10, 4).addBox(-1.0F, 0.8F, -2.5F, 2.0F, 2.0F, 0.6F),
                PartPose.ZERO
        );
        return LayerDefinition.create(mesh, 32, 32).bakeRoot();
    }

    @Override
    public void submit(
            PoseStack poseStack,
            SubmitNodeCollector collector,
            int packedLight,
            AvatarRenderState state,
            float yRot,
            float xRot
    ) {
        if (!enabled.getAsBoolean()
                || state.isInvisible
                || state.getRenderData(alignmentKey) != SupernaturalAlignment.VAMPIRE) {
            return;
        }
        poseStack.pushPose();
        getParentModel().body.translateAndRotate(poseStack);
        int overlay = LivingEntityRenderer.getOverlayCoords(state, 0.0F);
        collector.submitModelPart(
                collarRoot,
                poseStack,
                RenderTypes.entityCutout(TEXTURE),
                packedLight,
                overlay,
                null
        );
        poseStack.popPose();
    }
}
