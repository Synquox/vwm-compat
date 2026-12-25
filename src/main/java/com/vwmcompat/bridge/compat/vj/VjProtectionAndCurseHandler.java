package com.vwmcompat.bridge.compat.vj;

import com.vwmcompat.bridge.adapter.BridgeAdapters;
import com.vwmcompat.bridge.config.VwmCompatConfig;
import de.teamlapen.faction.api.event.ActionEvent;
import de.teamlapen.faction.common.core.FactionAttachments;
import de.teamlapen.vampirism.api.VampirismFactions;
import de.teamlapen.vampirism.common.world.entity.player.vampire.actions.VampireActions;
import dev.sterner.witchery.content.entity.BroomEntity;
import dev.sterner.witchery.content.item.SunstonePendantItem;
import dev.sterner.witchery.core.api.event.CurseEvent;
import dev.sterner.witchery.core.api.event.PoppetEvent;
import dev.sterner.witchery.core.registry.WitcheryItems;
import dev.sterner.witchery.feature.infusion.LightInfusionPlayerAttachment;
import dev.sterner.witchery.feature.poppet.RedirectedDamageSource;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Set;
import java.util.UUID;

public final class VjProtectionAndCurseHandler {
    public static final Set<String> PROTECTED_DAMAGE_IDS = Set.of(
            "vampirism:dbno",
            "vampirism:blood_loss",
            "vampirism:stake",
            "factionapi:leave_faction"
    );

    private static final String LIGHT_FLIGHT_TAG = "vwm_compat_light_flight";

    private record ActiveDamage(UUID entityId, DamageSource source) {
    }

    private static final ThreadLocal<Deque<ActiveDamage>> ACTIVE_INCOMING_SOURCES =
            ThreadLocal.withInitial(ArrayDeque::new);
    private static final ThreadLocal<Deque<ActiveDamage>> ACTIVE_DEATH_SOURCES =
            ThreadLocal.withInitial(ArrayDeque::new);

    private static boolean isProtectedSource(DamageSource source) {
        if (source == null) {
            return false;
        }
        if (source instanceof RedirectedDamageSource) {
            return true;
        }
        String key = source.typeHolder().unwrapKey()
                .map(k -> k.identifier().toString())
                .orElse("");
        return PROTECTED_DAMAGE_IDS.contains(key);
    }

    private static boolean isInBatForm(Player player) {
        return player.getData(FactionAttachments.FACTION_PLAYER_HANDLER)
                .factionPlayer(VampirismFactions.VAMPIRE)
                .map(vp -> vp.getActionHandler().isActionActive(VampireActions.BAT_FORM))
                .orElse(false);
    }

    @SubscribeEvent
    public void onCurseAdded(CurseEvent.Added event) {
        if ("witchery:undead".equals(event.getCurse().toString())
                && !VwmCompatConfig.CURSE_OF_UNDEAD_AFFECTS_VAMPIRES.get()
                && BridgeAdapters.vampirism().isVampirePlayer(event.getPlayer())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onLivingIncomingDamageStart(LivingIncomingDamageEvent event) {
        ACTIVE_INCOMING_SOURCES.get().push(new ActiveDamage(event.getEntity().getUUID(), event.getSource()));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public void onLivingIncomingDamageEnd(LivingIncomingDamageEvent event) {
        Deque<ActiveDamage> stack = ACTIVE_INCOMING_SOURCES.get();
        if (!stack.isEmpty()) {
            stack.pop();
        }
        if (stack.isEmpty()) {
            ACTIVE_INCOMING_SOURCES.remove();
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onLivingDeathStart(LivingDeathEvent event) {
        ACTIVE_DEATH_SOURCES.get().push(new ActiveDamage(event.getEntity().getUUID(), event.getSource()));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public void onLivingDeathEnd(LivingDeathEvent event) {
        Deque<ActiveDamage> stack = ACTIVE_DEATH_SOURCES.get();
        if (!stack.isEmpty()) {
            stack.pop();
        }
        if (stack.isEmpty()) {
            ACTIVE_DEATH_SOURCES.remove();
        }
    }

    @SubscribeEvent
    public void onPoppetDamage(PoppetEvent.Damage event) {
        if (!VwmCompatConfig.GUARD_POPPET_DAMAGE_LOOPS.get()) {
            return;
        }
        ActiveDamage active = ACTIVE_INCOMING_SOURCES.get().peek();
        if (active != null && active.entityId().equals(event.getOwner().getUUID()) && isProtectedSource(active.source())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onPoppetDeathProtection(PoppetEvent.DeathProtection event) {
        if (!VwmCompatConfig.GUARD_POPPET_DAMAGE_LOOPS.get()) {
            return;
        }
        ActiveDamage active = ACTIVE_DEATH_SOURCES.get().peek();
        if (active != null && active.entityId().equals(event.getOwner().getUUID()) && isProtectedSource(active.source())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onIncomingSunDamageWithPendant(LivingIncomingDamageEvent event) {
        if (!VwmCompatConfig.SUNSTONE_PENDANT_MITIGATES_SUN.get()) {
            return;
        }
        if (!(event.getEntity() instanceof Player player)
                || !BridgeAdapters.vampirism().isVampirePlayer(player)) {
            return;
        }
        String dmgId = event.getSource().typeHolder().unwrapKey()
                .map(k -> k.identifier().toString())
                .orElse("");
        if (!"vampirism:sun_damage".equals(dmgId)) {
            return;
        }
        boolean hasEmpoweredPendant = CuriosApi.getCuriosInventory(player)
                .flatMap(inv -> inv.findFirstCurio(WitcheryItems.INSTANCE.getSUNSTONE_PENDANT().get()))
                .map(slot -> SunstonePendantItem.Companion.isEmpowered(slot.stack()))
                .orElse(false);
        if (hasEmpoweredPendant) {
            event.setAmount(event.getAmount() * 0.5F);
        }
    }

    @SubscribeEvent
    public void onEntityMount(EntityMountEvent event) {
        if (!VwmCompatConfig.PREVENT_BROOM_IN_BAT_FORM.get() || !event.isMounting()) {
            return;
        }
        if (event.getEntity() instanceof Player player
                && event.getEntityBeingMounted() instanceof BroomEntity
                && isInBatForm(player)) {
            event.setCanceled(true);
            player.sendOverlayMessage(
                    Component.translatable("vwm_compat.message.broom_blocked_bat_form")
                            .withStyle(ChatFormatting.RED)
            );
        }
    }

    @SubscribeEvent
    public void onActionDeactivated(ActionEvent.ActionDeactivatedEvent<?> event) {
        if (!VwmCompatConfig.PREVENT_BROOM_IN_BAT_FORM.get()) {
            return;
        }
        if (!VampireActions.BAT_FORM.getId().equals(event.action().unwrapKey().map(k -> k.identifier()).orElse(null))) {
            return;
        }
        Player player = event.getFactionPlayer().asEntity();
        if (player.level().isClientSide()) {
            return;
        }
        var lightData = LightInfusionPlayerAttachment.isInvisible(player);
        if (lightData.isInvisible() && !player.getAbilities().mayfly) {
            player.getAbilities().mayfly = true;
            player.getPersistentData().putBoolean(LIGHT_FLIGHT_TAG, true);
            player.onUpdateAbilities();
        }
    }

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()
                || !player.getPersistentData().getBooleanOr(LIGHT_FLIGHT_TAG, false)) {
            return;
        }
        if (player.isCreative() || player.isSpectator()) {
            player.getPersistentData().putBoolean(LIGHT_FLIGHT_TAG, false);
            return;
        }
        if (LightInfusionPlayerAttachment.isInvisible(player).isInvisible()
                || isInBatForm(player)
                || player.getVehicle() instanceof BroomEntity) {
            return;
        }
        player.getAbilities().mayfly = false;
        player.getAbilities().flying = false;
        player.onUpdateAbilities();
        player.getPersistentData().putBoolean(LIGHT_FLIGHT_TAG, false);
    }

    @SubscribeEvent
    public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!VwmCompatConfig.SYNC_VAMPIRISM_IN_SPIRIT_WORLD.get()) {
            return;
        }
        Identifier toDim = event.getTo().identifier();
        if ("witchery".equals(toDim.getNamespace())) {
            Player player = event.getEntity();
            if (isInBatForm(player)) {
                player.getData(FactionAttachments.FACTION_PLAYER_HANDLER)
                        .factionPlayer(VampirismFactions.VAMPIRE)
                        .ifPresent(vp -> vp.getActionHandler().deactivateAction(VampireActions.BAT_FORM));
            }
        }
    }
}
