package com.vwmcompat.bridge;

import com.mojang.serialization.JsonOps;
import com.vwmcompat.bridge.data.RevivalSnapshotData;
import com.vwmcompat.bridge.data.SupernaturalAlignment;
import com.vwmcompat.bridge.data.VillagerCursesData;
import com.vwmcompat.bridge.data.VillagerSupernaturalData;
import io.netty.buffer.Unpooled;
import net.minecraft.network.RegistryFriendlyByteBuf;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

final class DataSerializationTest {
    @Test
    void villagerSupernaturalCodecRoundTrip() {
        VillagerSupernaturalData original = new VillagerSupernaturalData(
                SupernaturalAlignment.VAMPIRE, 3, 120, 0, false, true
        );
        var encoded = VillagerSupernaturalData.MAP_CODEC.codec().encodeStart(JsonOps.INSTANCE, original);
        assertTrue(encoded.result().isPresent(), "Encoding should succeed");

        var decoded = VillagerSupernaturalData.MAP_CODEC.codec().parse(JsonOps.INSTANCE, encoded.result().get());
        assertEquals(original, decoded.result().orElseThrow());
    }

    @Test
    void villagerSupernaturalStreamCodecRoundTrip() {
        VillagerSupernaturalData original = new VillagerSupernaturalData(
                SupernaturalAlignment.WEREWOLF, 2, 0, 400, true, false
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
    }

    @Test
    void revivalSnapshotWorldIndexRoundTrip() {
        VillagerSupernaturalData sup = new VillagerSupernaturalData(SupernaturalAlignment.VAMPIRE, 1, 0, 0, false, false);
        VillagerCursesData curses = new VillagerCursesData(Map.of("witchery:sinking", 600));
        RevivalSnapshotData snapshot = new RevivalSnapshotData(sup, curses, 4242L);
        RevivalSnapshotData.WorldIndex index = RevivalSnapshotData.WorldIndex.EMPTY
                .put("00000000-0000-0000-0000-000000000001", snapshot);

        var encoded = RevivalSnapshotData.WorldIndex.MAP_CODEC.codec().encodeStart(JsonOps.INSTANCE, index).result().orElseThrow();
        var decoded = RevivalSnapshotData.WorldIndex.MAP_CODEC.codec().parse(JsonOps.INSTANCE, encoded).result().orElseThrow();
        assertEquals(index, decoded);
        assertTrue(decoded.remove("00000000-0000-0000-0000-000000000001").entries().isEmpty());
    }
}
