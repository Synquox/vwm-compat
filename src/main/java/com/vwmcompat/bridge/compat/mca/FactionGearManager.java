package com.vwmcompat.bridge.compat.mca;

import com.vwmcompat.bridge.config.VwmCompatConfig;
import com.vwmcompat.bridge.data.VillagerSupernaturalData;
import com.vwmcompat.bridge.data.VillagerWitchData;
import com.vwmcompat.bridge.data.VwmCompatAttachments;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

import java.util.Optional;

public final class FactionGearManager {
    public static final String FACTION_GEAR_TAG = "vwm_compat_faction_gear";

    private FactionGearManager() {
    }

    public static void syncGear(VillagerEntityMCA mca) {
        if (!VwmCompatConfig.ENABLE_FACTION_VISUAL_GEAR.get() || mca.level().isClientSide()) {
            return;
        }
        VillagerSupernaturalData sup = mca.getData(VwmCompatAttachments.VILLAGER_SUPERNATURAL.get());
        VillagerWitchData witch = mca.getData(VwmCompatAttachments.VILLAGER_WITCH.get());
        ItemStack current = mca.getItemBySlot(EquipmentSlot.MAINHAND);
        boolean holdingTagged = isTaggedGear(current);

        if (!current.isEmpty() && !holdingTagged) {
            return;
        }

        String desiredItemId = null;
        if (sup.isHunter() && mca.isGuard()) {
            String profPath = mca.getVillagerData().profession().unwrapKey()
                    .map(k -> k.identifier().getPath())
                    .orElse("");
            if ("archer".equals(profPath)) {
                desiredItemId = sup.factionLevel() >= 3 ? "vampirism:enhanced_crossbow" : "vampirism:basic_crossbow";
            } else {
                desiredItemId = sup.factionLevel() >= 3 ? "vampirism:hunter_axe_normal" : "vampirism:stake";
            }
        } else if (witch.isWitch() && mca.getLastHurtByMob() != null
                && mca.tickCount - mca.getLastHurtByMobTimestamp() < 160) {
            desiredItemId = "witchery:arthana";
        }

        if (desiredItemId == null) {
            if (holdingTagged) {
                mca.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            }
            return;
        }

        String currentId = current.typeHolder().unwrapKey()
                .map(k -> k.identifier().toString())
                .orElse("");
        if (desiredItemId.equals(currentId)) {
            return;
        }

        Optional<Item> itemOpt = BuiltInRegistries.ITEM.getOptional(Identifier.tryParse(desiredItemId));
        if (itemOpt.isEmpty() || itemOpt.get() == Items.AIR) {
            return;
        }

        ItemStack stack = new ItemStack(itemOpt.get());
        CompoundTag tag = new CompoundTag();
        tag.putBoolean(FACTION_GEAR_TAG, true);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        mca.setItemSlot(EquipmentSlot.MAINHAND, stack);
        mca.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    public static void clearTaggedGear(VillagerEntityMCA mca) {
        ItemStack current = mca.getItemBySlot(EquipmentSlot.MAINHAND);
        if (isTaggedGear(current)) {
            mca.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        }
    }

    public static boolean isTaggedGear(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && data.copyTag().getBooleanOr(FACTION_GEAR_TAG, false);
    }
}
