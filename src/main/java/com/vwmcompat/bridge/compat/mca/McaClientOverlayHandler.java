package com.vwmcompat.bridge.compat.mca;

import com.mojang.blaze3d.vertex.PoseStack;
import com.vwmcompat.bridge.VwmCompatMod;
import com.vwmcompat.bridge.compat.mca.client.VampireCollarLayer;
import com.vwmcompat.bridge.compat.mca.client.WitchHatLayer;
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
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

public final class McaClientOverlayHandler {
    private static final ContextKey<SupernaturalAlignment> ALIGNMENT_KEY =
            new ContextKey<>(Identifier.fromNamespaceAndPath(VwmCompatMod.MOD_ID, "villager_alignment"));
    private static final ContextKey<Boolean> TRANSFORMED_KEY =
            new ContextKey<>(Identifier.fromNamespaceAndPath(VwmCompatMod.MOD_ID, "villager_transformed"));
    private static final ContextKey<Boolean> WITCH_KEY =
            new ContextKey<>(Identifier.fromNamespaceAndPath(VwmCompatMod.MOD_ID, "villager_is_witch"));
    private static final ContextKey<Boolean> CURING_KEY =
            new ContextKey<>(Identifier.fromNamespaceAndPath(VwmCompatMod.MOD_ID, "villager_is_curing"));
    private static final ContextKey<Boolean> CURSED_KEY =
            new ContextKey<>(Identifier.fromNamespaceAndPath(VwmCompatMod.MOD_ID, "villager_is_cursed"));
    private static final ContextKey<Boolean> HELMET_KEY =
            new ContextKey<>(Identifier.fromNamespaceAndPath(VwmCompatMod.MOD_ID, "villager_has_helmet"));

    private static final Identifier VAMPIRE_OVERLAY =
            Identifier.fromNamespaceAndPath(VwmCompatMod.MOD_ID, "textures/entity/villager/vampire_overlay.png");
    private static final Identifier VAMPIRE_BLINK_OVERLAY =
            Identifier.fromNamespaceAndPath(VwmCompatMod.MOD_ID, "textures/entity/villager/vampire_blink_overlay.png");
    private static final Identifier WEREWOLF_OVERLAY =
            Identifier.fromNamespaceAndPath(VwmCompatMod.MOD_ID, "textures/entity/villager/werewolf_overlay.png");
    private static final Identifier HUNTER_OVERLAY =
            Identifier.fromNamespaceAndPath(VwmCompatMod.MOD_ID, "textures/entity/villager/hunter_overlay.png");
    private static final Identifier WITCH_OVERLAY =
            Identifier.fromNamespaceAndPath(VwmCompatMod.MOD_ID, "textures/entity/villager/witch_overlay.png");
    private static final Identifier CURING_OVERLAY =
            Identifier.fromNamespaceAndPath(VwmCompatMod.MOD_ID, "textures/entity/villager/curing_overlay.png");
    private static final Identifier CURSED_OVERLAY =
            Identifier.fromNamespaceAndPath(VwmCompatMod.MOD_ID, "textures/entity/villager/cursed_overlay.png");

    private McaClientOverlayHandler() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(McaClientOverlayHandler::onRegisterRenderStateModifiers);
        modEventBus.addListener(McaClientOverlayHandler::onAddLayers);
    }

    private static void onRegisterRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(VillagerEntityMCARenderer.class, (VillagerEntityMCA villager, AvatarRenderState state) -> {
            var data = villager.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
            var witch = villager.getData(VwmCompatAttachments.VILLAGER_WITCH.get());
            var curses = villager.getData(VwmCompatAttachments.VILLAGER_CURSES.get());
            state.setRenderData(ALIGNMENT_KEY, data.alignment());
            state.setRenderData(TRANSFORMED_KEY, data.transformed());
            state.setRenderData(WITCH_KEY, witch.isWitch());
            state.setRenderData(CURING_KEY, data.isCuring());
            state.setRenderData(CURSED_KEY, !curses.isEmpty());
            state.setRenderData(HELMET_KEY, !villager.getItemBySlot(EquipmentSlot.HEAD).isEmpty());
        });
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        var male = event.getRenderer(EntitiesMCA.MALE_VILLAGER);
        if (male instanceof LivingEntityRenderer livingMale) {
            attachLayers(livingMale);
        }
        var female = event.getRenderer(EntitiesMCA.FEMALE_VILLAGER);
        if (female instanceof LivingEntityRenderer livingFemale) {
            attachLayers(livingFemale);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void attachLayers(LivingEntityRenderer renderer) {
        renderer.addLayer(new SupernaturalOverlayLayer(renderer));
        renderer.addLayer(new WitchHatLayer(renderer, WITCH_KEY, HELMET_KEY, () -> VwmCompatConfig.RENDER_WITCH_HAT.get()));
        renderer.addLayer(new VampireCollarLayer(renderer, ALIGNMENT_KEY, () -> VwmCompatConfig.RENDER_VAMPIRE_COLLAR.get()));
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
            if (state.isInvisible) {
                return;
            }
            SupernaturalAlignment alignment = state.getRenderData(ALIGNMENT_KEY);
            if (VwmCompatConfig.RENDER_VILLAGER_VAMPIRE_OVERLAY.get()
                    && alignment == SupernaturalAlignment.VAMPIRE) {
                Identifier overlay = VillagerVisuals.require(state).isBlinking()
                        ? VAMPIRE_BLINK_OVERLAY
                        : VAMPIRE_OVERLAY;
                renderColoredCutoutModel(getParentModel(), overlay, poseStack, collector, packedLight, state, -1, 0);
            }
            if (alignment == SupernaturalAlignment.WEREWOLF
                    && Boolean.TRUE.equals(state.getRenderData(TRANSFORMED_KEY))) {
                renderColoredCutoutModel(getParentModel(), WEREWOLF_OVERLAY, poseStack, collector, packedLight, state, -1, 0);
            }
            if (VwmCompatConfig.RENDER_VILLAGER_HUNTER_OVERLAY.get()
                    && alignment == SupernaturalAlignment.HUNTER) {
                renderColoredCutoutModel(getParentModel(), HUNTER_OVERLAY, poseStack, collector, packedLight, state, -1, 0);
            }
            if (VwmCompatConfig.RENDER_VILLAGER_WITCH_OVERLAY.get()
                    && Boolean.TRUE.equals(state.getRenderData(WITCH_KEY))) {
                renderColoredCutoutModel(getParentModel(), WITCH_OVERLAY, poseStack, collector, packedLight, state, -1, 0);
            }
            if (Boolean.TRUE.equals(state.getRenderData(CURING_KEY))) {
                float pulse = 0.45F + 0.45F * Mth.sin(state.ageInTicks * 0.14F);
                int tint = ARGB.color(Math.round(pulse * 255.0F), 255, 255, 255);
                renderPulsingOverlay(CURING_OVERLAY, poseStack, collector, packedLight, state, tint);
            }
            if (Boolean.TRUE.equals(state.getRenderData(CURSED_KEY))) {
                float pulse = 0.35F + 0.45F * Mth.sin(state.ageInTicks * 0.10F + 1.5F);
                int tint = ARGB.color(Math.round(pulse * 255.0F), 255, 255, 255);
                renderPulsingOverlay(CURSED_OVERLAY, poseStack, collector, packedLight, state, tint);
            }
        }

        private void renderPulsingOverlay(
                Identifier texture,
                PoseStack poseStack,
                SubmitNodeCollector collector,
                int packedLight,
                AvatarRenderState state,
                int color
        ) {
            collector.order(1).submitModel(
                    getParentModel(),
                    state,
                    poseStack,
                    RenderTypes.entityTranslucent(texture),
                    packedLight,
                    LivingEntityRenderer.getOverlayCoords(state, 0.0F),
                    color,
                    null,
                    state.outlineColor,
                    null
            );
        }
    }
}
