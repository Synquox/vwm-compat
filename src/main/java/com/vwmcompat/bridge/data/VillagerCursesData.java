package com.vwmcompat.bridge.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public record VillagerCursesData(Map<String, Integer> activeCurses) {
    public static final VillagerCursesData EMPTY = new VillagerCursesData(Map.of());

    public static final MapCodec<VillagerCursesData> MAP_CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.unboundedMap(Codec.STRING, Codec.INT)
                            .optionalFieldOf("active_curses", Map.of())
                            .forGetter(VillagerCursesData::activeCurses)
            ).apply(instance, m -> new VillagerCursesData(Collections.unmodifiableMap(new LinkedHashMap<>(m))))
    );

    public boolean isEmpty() {
        return activeCurses.isEmpty();
    }

    public boolean hasCurse(String curseId) {
        return activeCurses.containsKey(curseId);
    }

    public VillagerCursesData withCurse(String curseId, int ticks) {
        Map<String, Integer> copy = new LinkedHashMap<>(activeCurses);
        copy.put(curseId, ticks);
        return new VillagerCursesData(Collections.unmodifiableMap(copy));
    }

    public VillagerCursesData withoutCurse(String curseId) {
        if (!activeCurses.containsKey(curseId)) {
            return this;
        }
        Map<String, Integer> copy = new LinkedHashMap<>(activeCurses);
        copy.remove(curseId);
        return copy.isEmpty() ? EMPTY : new VillagerCursesData(Collections.unmodifiableMap(copy));
    }
}
