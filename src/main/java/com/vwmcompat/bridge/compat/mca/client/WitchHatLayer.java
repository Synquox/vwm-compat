package com.vwmcompat.bridge.compat.mca.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.vwmcompat.bridge.VwmCompatMod;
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

public final class WitchHatLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(VwmCompatMod.MOD_ID, "textures/entity/villager/witch_hat.png");

    private final ModelPart hatRoot;
    private final ContextKey<Boolean> witchKey;
    private final ContextKey<Boolean> helmetKey;
    private final BooleanSupplier enabled;

    public WitchHatLayer(
            RenderLayerParent<AvatarRenderState, PlayerModel> parent,
            ContextKey<Boolean> witchKey,
            ContextKey<Boolean> helmetKey,
            BooleanSupplier enabled
    ) {
        super(parent);
        this.witchKey = witchKey;
        this.helmetKey = helmetKey;
        this.enabled = enabled;
        this.hatRoot = createHatPart();
    }

    private static ModelPart createHatPart() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition brim = root.addOrReplaceChild(
                "brim",
                CubeListBuilder.create().texOffs(0, 16).addBox(-6.0F, -9.2F, -6.0F, 12.0F, 1.2F, 12.0F),
                PartPose.ZERO
        );
        PartDefinition crown = brim.addOrReplaceChild(
                "crown",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -13.2F, -3.5F, 7.0F, 4.2F, 7.0F),
                PartPose.rotation(-0.08F, 0.0F, 0.03F)
        );
        crown.addOrReplaceChild(
                "tip",
                CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -16.8F, -1.6F, 4.0F, 4.0F, 4.0F),
                PartPose.rotation(-0.18F, 0.0F, 0.06F)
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
                || !Boolean.TRUE.equals(state.getRenderData(witchKey))
                || Boolean.TRUE.equals(state.getRenderData(helmetKey))) {
            return;
        }
        poseStack.pushPose();
        getParentModel().head.translateAndRotate(poseStack);
        int overlay = LivingEntityRenderer.getOverlayCoords(state, 0.0F);
        collector.submitModelPart(
                hatRoot,
                poseStack,
                RenderTypes.entityCutout(TEXTURE),
                packedLight,
                overlay,
                null
        );
        poseStack.popPose();
    }
}
