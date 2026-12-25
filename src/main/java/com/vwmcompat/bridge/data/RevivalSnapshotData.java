package com.vwmcompat.bridge.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public record RevivalSnapshotData(
        VillagerSupernaturalData supernatural,
        VillagerCursesData curses,
        VillagerWitchData witch,
        long snapshotGameTime
) {
    public static final RevivalSnapshotData EMPTY =
            new RevivalSnapshotData(VillagerSupernaturalData.EMPTY, VillagerCursesData.EMPTY, VillagerWitchData.EMPTY, 0L);

    public RevivalSnapshotData(
            VillagerSupernaturalData supernatural,
            VillagerCursesData curses,
            long snapshotGameTime
    ) {
        this(supernatural, curses, VillagerWitchData.EMPTY, snapshotGameTime);
    }

    public static final Codec<RevivalSnapshotData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    VillagerSupernaturalData.MAP_CODEC.forGetter(RevivalSnapshotData::supernatural),
                    VillagerCursesData.MAP_CODEC.forGetter(RevivalSnapshotData::curses),
                    VillagerWitchData.MAP_CODEC.codec().optionalFieldOf("witch", VillagerWitchData.EMPTY)
                            .forGetter(RevivalSnapshotData::witch),
                    Codec.LONG.optionalFieldOf("snapshot_game_time", 0L)
                            .forGetter(RevivalSnapshotData::snapshotGameTime)
            ).apply(instance, RevivalSnapshotData::new)
    );

    public static final MapCodec<RevivalSnapshotData> MAP_CODEC = CODEC.fieldOf("snapshot");

    public record WorldIndex(Map<String, RevivalSnapshotData> entries) {
        public static final WorldIndex EMPTY = new WorldIndex(Map.of());

        public static final MapCodec<WorldIndex> MAP_CODEC = RecordCodecBuilder.mapCodec(instance ->
                instance.group(
                        Codec.unboundedMap(Codec.STRING, RevivalSnapshotData.CODEC)
                                .optionalFieldOf("entries", Map.of())
                                .forGetter(WorldIndex::entries)
                ).apply(instance, m -> new WorldIndex(Collections.unmodifiableMap(new LinkedHashMap<>(m))))
        );

        public WorldIndex put(String villagerUuid, RevivalSnapshotData snapshot) {
            Map<String, RevivalSnapshotData> copy = new LinkedHashMap<>(entries);
            copy.put(villagerUuid, snapshot);
            return new WorldIndex(Collections.unmodifiableMap(copy));
        }

        public WorldIndex remove(String villagerUuid) {
            if (!entries.containsKey(villagerUuid)) {
                return this;
            }
            Map<String, RevivalSnapshotData> copy = new LinkedHashMap<>(entries);
            copy.remove(villagerUuid);
            return copy.isEmpty() ? EMPTY : new WorldIndex(Collections.unmodifiableMap(copy));
        }
    }
}
