package com.vwmcompat.bridge.data;

import com.vwmcompat.bridge.VwmCompatMod;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class VwmCompatAttachments {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, VwmCompatMod.MOD_ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<VillagerSupernaturalData>> VILLAGER_SUPERNATURAL =
            ATTACHMENT_TYPES.register("villager_supernatural", () ->
                    AttachmentType.builder(() -> VillagerSupernaturalData.EMPTY)
                            .serialize(VillagerSupernaturalData.MAP_CODEC)
                            .sync(VillagerSupernaturalData.STREAM_CODEC)
                            .build()
            );

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<VillagerCursesData>> VILLAGER_CURSES =
            ATTACHMENT_TYPES.register("villager_curses", () ->
                    AttachmentType.builder(() -> VillagerCursesData.EMPTY)
                            .serialize(VillagerCursesData.MAP_CODEC)
                            .sync(VillagerCursesData.STREAM_CODEC)
                            .build()
            );

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<VillagerWitchData>> VILLAGER_WITCH =
            ATTACHMENT_TYPES.register("villager_witch", () ->
                    AttachmentType.builder(() -> VillagerWitchData.EMPTY)
                            .serialize(VillagerWitchData.MAP_CODEC)
                            .sync(VillagerWitchData.STREAM_CODEC)
                            .build()
            );

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<RevivalSnapshotData.WorldIndex>> REVIVAL_SNAPSHOTS =
            ATTACHMENT_TYPES.register("revival_snapshots", () ->
                    AttachmentType.builder(() -> RevivalSnapshotData.WorldIndex.EMPTY)
                            .serialize(RevivalSnapshotData.WorldIndex.MAP_CODEC)
                            .build()
            );

    private VwmCompatAttachments() {
    }

    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }
}
