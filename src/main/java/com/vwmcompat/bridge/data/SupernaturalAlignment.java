package com.vwmcompat.bridge.data;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

import java.util.function.IntFunction;

public enum SupernaturalAlignment implements StringRepresentable {
    NONE(0, "none"),
    VAMPIRE(1, "vampire"),
    HUNTER(2, "hunter"),
    WEREWOLF(3, "werewolf");

    public static final Codec<SupernaturalAlignment> CODEC =
            StringRepresentable.fromEnum(SupernaturalAlignment::values);

    private static final IntFunction<SupernaturalAlignment> BY_ID =
            ByIdMap.continuous(SupernaturalAlignment::id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);

    public static final StreamCodec<ByteBuf, SupernaturalAlignment> STREAM_CODEC =
            ByteBufCodecs.idMapper(BY_ID, SupernaturalAlignment::id);

    private final int id;
    private final String serializedName;

    SupernaturalAlignment(int id, String serializedName) {
        this.id = id;
        this.serializedName = serializedName;
    }

    public int id() {
        return this.id;
    }

    @Override
    public String getSerializedName() {
        return this.serializedName;
    }
}
