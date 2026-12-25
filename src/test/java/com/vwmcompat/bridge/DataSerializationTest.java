package com.vwmcompat.bridge;

import com.mojang.serialization.JsonOps;
import com.vwmcompat.bridge.data.RevivalSnapshotData;
import com.vwmcompat.bridge.data.SupernaturalAlignment;
import com.vwmcompat.bridge.data.VillagerCursesData;
import com.vwmcompat.bridge.data.VillagerSupernaturalData;
import com.vwmcompat.bridge.data.VillagerWitchData;
import io.netty.buffer.Unpooled;
import net.minecraft.network.RegistryFriendlyByteBuf;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

final class DataSerializationTest {
    @Test
    void villagerSupernaturalCodecRoundTrip() {
        VillagerSupernaturalData original = new VillagerSupernaturalData(
                SupernaturalAlignment.VAMPIRE, 3, 120, 0, false, true, 14, 200, 9999L
        );
        var encoded = VillagerSupernaturalData.MAP_CODEC.codec().encodeStart(JsonOps.INSTANCE, original);
        assertTrue(encoded.result().isPresent(), "Encoding should succeed");

        var decoded = VillagerSupernaturalData.MAP_CODEC.codec().parse(JsonOps.INSTANCE, encoded.result().get());
        assertEquals(original, decoded.result().orElseThrow());
    }

    @Test
    void villagerSupernaturalStreamCodecRoundTrip() {
        VillagerSupernaturalData original = new VillagerSupernaturalData(
                SupernaturalAlignment.WEREWOLF, 2, 0, 400, true, false, 0, 0, 1234L
        );
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), null);
        try {
            VillagerSupernaturalData.STREAM_CODEC.encode(buf, original);
            VillagerSupernaturalData decoded = VillagerSupernaturalData.STREAM_CODEC.decode(buf);
            assertEquals(original, decoded);
        } finally {
            buf.release();
        }
    }

    @Test
    void villagerWitchCodecAndStreamRoundTrip() {
        UUID leader = UUID.fromString("00000000-0000-0000-0000-000000000042");
        VillagerWitchData original = VillagerWitchData.EMPTY
                .awakened(2, "overworld")
                .withCovenLeader(leader, 2)
                .withLastCastGameTime(500L)
                .withLastBrewGameTime(900L);

        assertTrue(original.isWitch());
        assertTrue(original.covenMember());
        assertTrue(original.isCovenLeader(leader));
        assertEquals(leader, original.covenLeader().orElseThrow());

        var encoded = VillagerWitchData.MAP_CODEC.codec().encodeStart(JsonOps.INSTANCE, original).result().orElseThrow();
        var decoded = VillagerWitchData.MAP_CODEC.codec().parse(JsonOps.INSTANCE, encoded).result().orElseThrow();
        assertEquals(original, decoded);

        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), null);
        try {
            VillagerWitchData.STREAM_CODEC.encode(buf, original);
            VillagerWitchData streamDecoded = VillagerWitchData.STREAM_CODEC.decode(buf);
            assertEquals(original, streamDecoded);
        } finally {
            buf.release();
        }

        assertFalse(original.clearedToMortal().isWitch());
        assertTrue(original.clearedToMortal().initialized());
    }

    @Test
    void villagerCursesCodecAndTransitions() {
        VillagerCursesData curses = VillagerCursesData.EMPTY
                .withCurse("witchery:misfortune", 1200)
                .withCurse("witchery:overheating", -1);
        assertEquals(2, curses.activeCurses().size());
        assertTrue(curses.hasCurse("witchery:misfortune"));

        var encoded = VillagerCursesData.MAP_CODEC.codec().encodeStart(JsonOps.INSTANCE, curses).result().orElseThrow();
        VillagerCursesData decoded = VillagerCursesData.MAP_CODEC.codec().parse(JsonOps.INSTANCE, encoded).result().orElseThrow();
        assertEquals(curses, decoded);

        VillagerCursesData cleared = decoded.withoutCurse("witchery:misfortune").withoutCurse("witchery:overheating");
        assertTrue(cleared.isEmpty());

        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), null);
        try {
            VillagerCursesData.STREAM_CODEC.encode(buf, curses);
            VillagerCursesData streamDecoded = VillagerCursesData.STREAM_CODEC.decode(buf);
            assertEquals(curses, streamDecoded);
        } finally {
            buf.release();
        }
    }

    @Test
    void revivalSnapshotWorldIndexPreservesWitchData() {
        VillagerSupernaturalData sup = new VillagerSupernaturalData(SupernaturalAlignment.VAMPIRE, 1, 0, 0, false, false);
        VillagerCursesData curses = new VillagerCursesData(Map.of("witchery:sinking", 600));
        VillagerWitchData witch = VillagerWitchData.EMPTY.awakened(2, "nether");
        RevivalSnapshotData snapshot = new RevivalSnapshotData(sup, curses, witch, 4242L);
        RevivalSnapshotData.WorldIndex index = RevivalSnapshotData.WorldIndex.EMPTY
                .put("00000000-0000-0000-0000-000000000001", snapshot);

        var encoded = RevivalSnapshotData.WorldIndex.MAP_CODEC.codec().encodeStart(JsonOps.INSTANCE, index).result().orElseThrow();
        var decoded = RevivalSnapshotData.WorldIndex.MAP_CODEC.codec().parse(JsonOps.INSTANCE, encoded).result().orElseThrow();
        assertEquals(index, decoded);
        assertEquals(witch, decoded.entries().get("00000000-0000-0000-0000-000000000001").witch());
        assertTrue(decoded.remove("00000000-0000-0000-0000-000000000001").entries().isEmpty());
    }
}
