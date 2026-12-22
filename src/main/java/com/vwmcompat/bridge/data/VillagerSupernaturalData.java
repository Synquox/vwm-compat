package com.vwmcompat.bridge.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record VillagerSupernaturalData(
        SupernaturalAlignment alignment,
        int factionLevel,
        int sanguinareTicks,
        int werewolfInfectionTicks,
        boolean transformed,
        boolean curedBefore
) {
    public static final VillagerSupernaturalData EMPTY =
            new VillagerSupernaturalData(SupernaturalAlignment.NONE, 0, 0, 0, false, false);

    public static final MapCodec<VillagerSupernaturalData> MAP_CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    SupernaturalAlignment.CODEC.optionalFieldOf("alignment", SupernaturalAlignment.NONE)
                            .forGetter(VillagerSupernaturalData::alignment),
                    Codec.INT.optionalFieldOf("faction_level", 0)
                            .forGetter(VillagerSupernaturalData::factionLevel),
                    Codec.INT.optionalFieldOf("sanguinare_ticks", 0)
                            .forGetter(VillagerSupernaturalData::sanguinareTicks),
                    Codec.INT.optionalFieldOf("werewolf_infection_ticks", 0)
                            .forGetter(VillagerSupernaturalData::werewolfInfectionTicks),
                    Codec.BOOL.optionalFieldOf("transformed", false)
                            .forGetter(VillagerSupernaturalData::transformed),
                    Codec.BOOL.optionalFieldOf("cured_before", false)
                            .forGetter(VillagerSupernaturalData::curedBefore)
            ).apply(instance, VillagerSupernaturalData::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, VillagerSupernaturalData> STREAM_CODEC =
            StreamCodec.composite(
                    SupernaturalAlignment.STREAM_CODEC, VillagerSupernaturalData::alignment,
                    ByteBufCodecs.VAR_INT, VillagerSupernaturalData::factionLevel,
                    ByteBufCodecs.VAR_INT, VillagerSupernaturalData::sanguinareTicks,
                    ByteBufCodecs.VAR_INT, VillagerSupernaturalData::werewolfInfectionTicks,
                    ByteBufCodecs.BOOL, VillagerSupernaturalData::transformed,
                    ByteBufCodecs.BOOL, VillagerSupernaturalData::curedBefore,
                    VillagerSupernaturalData::new
            );

    public boolean isSupernatural() {
        return alignment != SupernaturalAlignment.NONE;
    }

    public boolean isVampire() {
        return alignment == SupernaturalAlignment.VAMPIRE;
    }

    public boolean isWerewolf() {
        return alignment == SupernaturalAlignment.WEREWOLF;
    }

    public boolean isHunter() {
        return alignment == SupernaturalAlignment.HUNTER;
    }

    public VillagerSupernaturalData withAlignment(SupernaturalAlignment next, int level) {
        return new VillagerSupernaturalData(next, level, 0, 0, next == SupernaturalAlignment.WEREWOLF && this.transformed, this.curedBefore);
    }

    public VillagerSupernaturalData clearedToHuman() {
        return new VillagerSupernaturalData(SupernaturalAlignment.NONE, 0, 0, 0, false, true);
    }
}
