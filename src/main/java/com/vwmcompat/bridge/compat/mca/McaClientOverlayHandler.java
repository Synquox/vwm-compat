package com.vwmcompat.bridge.compat.mca;

import com.mojang.blaze3d.vertex.PoseStack;
import com.vwmcompat.bridge.VwmCompatMod;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import com.vwmcompat.bridge.data.SupernaturalAlignment;
import com.vwmcompat.bridge.data.VwmCompatAttachments;
import net.conczin.mca.client.render.VillagerEntityMCARenderer;
import net.conczin.mca.client.render.VillagerVisuals;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.conczin.mca.registry.EntitiesMCA;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

public final class McaClientOverlayHandler {
    private static final ContextKey<SupernaturalAlignment> ALIGNMENT_KEY =
            new ContextKey<>(Identifier.fromNamespaceAndPath(VwmCompatMod.MOD_ID, "villager_alignment"));
    private static final ContextKey<Boolean> TRANSFORMED_KEY =
            new ContextKey<>(Identifier.fromNamespaceAndPath(VwmCompatMod.MOD_ID, "villager_transformed"));

    private static final Identifier VAMPIRE_OVERLAY =
            Identifier.fromNamespaceAndPath(VwmCompatMod.MOD_ID, "textures/entity/villager/vampire_overlay.png");
    private static final Identifier VAMPIRE_BLINK_OVERLAY =
            Identifier.fromNamespaceAndPath(VwmCompatMod.MOD_ID, "textures/entity/villager/vampire_blink_overlay.png");
    private static final Identifier WEREWOLF_OVERLAY =
            Identifier.fromNamespaceAndPath(VwmCompatMod.MOD_ID, "textures/entity/villager/werewolf_overlay.png");

    private McaClientOverlayHandler() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(McaClientOverlayHandler::onRegisterRenderStateModifiers);
        modEventBus.addListener(McaClientOverlayHandler::onAddLayers);
    }

    private static void onRegisterRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(VillagerEntityMCARenderer.class, (VillagerEntityMCA villager, AvatarRenderState state) -> {
            var data = villager.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
            state.setRenderData(ALIGNMENT_KEY, data.alignment());
            state.setRenderData(TRANSFORMED_KEY, data.transformed());
        });
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        var male = event.getRenderer(EntitiesMCA.MALE_VILLAGER);
        if (male instanceof LivingEntityRenderer livingMale) {
            livingMale.addLayer(new SupernaturalOverlayLayer(livingMale));
        }
        var female = event.getRenderer(EntitiesMCA.FEMALE_VILLAGER);
        if (female instanceof LivingEntityRenderer livingFemale) {
            livingFemale.addLayer(new SupernaturalOverlayLayer(livingFemale));
        }
    }

    private static final class SupernaturalOverlayLayer
            extends RenderLayer<AvatarRenderState, PlayerModel> {
        SupernaturalOverlayLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
            super(parent);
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
            if (!VwmCompatConfig.RENDER_VILLAGER_VAMPIRE_OVERLAY.get() || state.isInvisible) {
                return;
            }
            SupernaturalAlignment alignment = state.getRenderData(ALIGNMENT_KEY);
            if (alignment == SupernaturalAlignment.VAMPIRE) {
                Identifier overlay = VillagerVisuals.require(state).isBlinking()
                        ? VAMPIRE_BLINK_OVERLAY
                        : VAMPIRE_OVERLAY;
                renderColoredCutoutModel(getParentModel(), overlay, poseStack, collector, packedLight, state, -1, 0);
            } else if (alignment == SupernaturalAlignment.WEREWOLF
                    && Boolean.TRUE.equals(state.getRenderData(TRANSFORMED_KEY))) {
                renderColoredCutoutModel(getParentModel(), WEREWOLF_OVERLAY, poseStack, collector, packedLight, state, -1, 0);
            }
        }
    }
}
