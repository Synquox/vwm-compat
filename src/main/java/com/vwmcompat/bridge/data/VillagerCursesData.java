package com.vwmcompat.bridge.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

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

    public static final StreamCodec<RegistryFriendlyByteBuf, VillagerCursesData> STREAM_CODEC =
            new StreamCodec<>() {
                @Override
                public VillagerCursesData decode(RegistryFriendlyByteBuf buf) {
                    int size = ByteBufCodecs.VAR_INT.decode(buf);
                    if (size <= 0) {
                        return EMPTY;
                    }
                    Map<String, Integer> map = new LinkedHashMap<>(size);
                    for (int i = 0; i < size; i++) {
                        String key = ByteBufCodecs.STRING_UTF8.decode(buf);
                        int value = ByteBufCodecs.VAR_INT.decode(buf);
                        map.put(key, value);
                    }
                    return new VillagerCursesData(Collections.unmodifiableMap(map));
                }

                @Override
                public void encode(RegistryFriendlyByteBuf buf, VillagerCursesData value) {
                    Map<String, Integer> map = value.activeCurses();
                    ByteBufCodecs.VAR_INT.encode(buf, map.size());
                    for (Map.Entry<String, Integer> entry : map.entrySet()) {
                        ByteBufCodecs.STRING_UTF8.encode(buf, entry.getKey());
                        ByteBufCodecs.VAR_INT.encode(buf, entry.getValue());
                    }
                }
            };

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
