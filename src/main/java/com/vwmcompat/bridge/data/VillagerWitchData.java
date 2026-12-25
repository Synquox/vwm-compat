package com.vwmcompat.bridge.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Optional;
import java.util.UUID;

public record VillagerWitchData(
        boolean isWitch,
        int witchLevel,
        String infusionId,
        boolean covenMember,
        String covenLeaderUuid,
        long lastCastGameTime,
        long lastBrewGameTime,
        boolean initialized
) {
    public static final VillagerWitchData EMPTY =
            new VillagerWitchData(false, 0, "none", false, "", 0L, 0L, false);

    public static final MapCodec<VillagerWitchData> MAP_CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.BOOL.optionalFieldOf("is_witch", false)
                            .forGetter(VillagerWitchData::isWitch),
                    Codec.INT.optionalFieldOf("witch_level", 0)
                            .forGetter(VillagerWitchData::witchLevel),
                    Codec.STRING.optionalFieldOf("infusion_id", "none")
                            .forGetter(VillagerWitchData::infusionId),
                    Codec.BOOL.optionalFieldOf("coven_member", false)
                            .forGetter(VillagerWitchData::covenMember),
                    Codec.STRING.optionalFieldOf("coven_leader_uuid", "")
                            .forGetter(VillagerWitchData::covenLeaderUuid),
                    Codec.LONG.optionalFieldOf("last_cast_game_time", 0L)
                            .forGetter(VillagerWitchData::lastCastGameTime),
                    Codec.LONG.optionalFieldOf("last_brew_game_time", 0L)
                            .forGetter(VillagerWitchData::lastBrewGameTime),
                    Codec.BOOL.optionalFieldOf("initialized", false)
                            .forGetter(VillagerWitchData::initialized)
            ).apply(instance, VillagerWitchData::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, VillagerWitchData> STREAM_CODEC =
            new StreamCodec<>() {
                @Override
                public VillagerWitchData decode(RegistryFriendlyByteBuf buf) {
                    boolean isWitch = ByteBufCodecs.BOOL.decode(buf);
                    int witchLevel = ByteBufCodecs.VAR_INT.decode(buf);
                    String infusionId = ByteBufCodecs.STRING_UTF8.decode(buf);
                    boolean covenMember = ByteBufCodecs.BOOL.decode(buf);
                    String covenLeaderUuid = ByteBufCodecs.STRING_UTF8.decode(buf);
                    long lastCastGameTime = ByteBufCodecs.VAR_LONG.decode(buf);
                    long lastBrewGameTime = ByteBufCodecs.VAR_LONG.decode(buf);
                    boolean initialized = ByteBufCodecs.BOOL.decode(buf);
                    return new VillagerWitchData(
                            isWitch,
                            witchLevel,
                            infusionId,
                            covenMember,
                            covenLeaderUuid,
                            lastCastGameTime,
                            lastBrewGameTime,
                            initialized
                    );
                }

                @Override
                public void encode(RegistryFriendlyByteBuf buf, VillagerWitchData value) {
                    ByteBufCodecs.BOOL.encode(buf, value.isWitch());
                    ByteBufCodecs.VAR_INT.encode(buf, value.witchLevel());
                    ByteBufCodecs.STRING_UTF8.encode(buf, value.infusionId());
                    ByteBufCodecs.BOOL.encode(buf, value.covenMember());
                    ByteBufCodecs.STRING_UTF8.encode(buf, value.covenLeaderUuid());
                    ByteBufCodecs.VAR_LONG.encode(buf, value.lastCastGameTime());
                    ByteBufCodecs.VAR_LONG.encode(buf, value.lastBrewGameTime());
                    ByteBufCodecs.BOOL.encode(buf, value.initialized());
                }
            };

    public boolean hasCovenLeader() {
        return covenLeaderUuid != null && !covenLeaderUuid.isEmpty();
    }

    public Optional<UUID> covenLeader() {
        if (!hasCovenLeader()) {
            return Optional.empty();
        }
        try {
            return Optional.of(UUID.fromString(covenLeaderUuid));
        } catch (IllegalArgumentException ignored) {
            return Optional.empty();
        }
    }

    public boolean isCovenLeader(UUID uuid) {
        return uuid != null && uuid.toString().equals(covenLeaderUuid);
    }

    public VillagerWitchData awakened(int level, String infusion) {
        return new VillagerWitchData(
                true,
                Math.max(1, level),
                infusion == null || infusion.isEmpty() ? "none" : infusion,
                this.covenMember,
                this.covenLeaderUuid,
                this.lastCastGameTime,
                this.lastBrewGameTime,
                true
        );
    }

    public VillagerWitchData withCovenLeader(UUID leaderUuid, int minLevel) {
        return new VillagerWitchData(
                true,
                Math.max(minLevel, this.witchLevel),
                this.infusionId,
                true,
                leaderUuid == null ? "" : leaderUuid.toString(),
                this.lastCastGameTime,
                this.lastBrewGameTime,
                true
        );
    }

    public VillagerWitchData withLastCastGameTime(long gameTime) {
        return new VillagerWitchData(
                this.isWitch,
                this.witchLevel,
                this.infusionId,
                this.covenMember,
                this.covenLeaderUuid,
                gameTime,
                this.lastBrewGameTime,
                this.initialized
        );
    }

    public VillagerWitchData withLastBrewGameTime(long gameTime) {
        return new VillagerWitchData(
                this.isWitch,
                this.witchLevel,
                this.infusionId,
                this.covenMember,
                this.covenLeaderUuid,
                this.lastCastGameTime,
                gameTime,
                this.initialized
        );
    }

    public VillagerWitchData markInitialized() {
        return new VillagerWitchData(
                this.isWitch,
                this.witchLevel,
                this.infusionId,
                this.covenMember,
                this.covenLeaderUuid,
                this.lastCastGameTime,
                this.lastBrewGameTime,
                true
        );
    }

    public VillagerWitchData clearedToMortal() {
        return new VillagerWitchData(false, 0, "none", false, "", 0L, 0L, true);
    }
}
