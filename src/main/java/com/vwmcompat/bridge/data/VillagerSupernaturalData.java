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
        boolean curedBefore,
        int bloodLevel,
        int curingTicks,
        long lastBiteGameTime
) {
    public static final int DEFAULT_MAX_BLOOD = 20;

    public static final VillagerSupernaturalData EMPTY =
            new VillagerSupernaturalData(SupernaturalAlignment.NONE, 0, 0, 0, false, false, 0, 0, 0L);

    public VillagerSupernaturalData(
            SupernaturalAlignment alignment,
            int factionLevel,
            int sanguinareTicks,
            int werewolfInfectionTicks,
            boolean transformed,
            boolean curedBefore
    ) {
        this(
                alignment,
                factionLevel,
                sanguinareTicks,
                werewolfInfectionTicks,
                transformed,
                curedBefore,
                alignment == SupernaturalAlignment.VAMPIRE ? DEFAULT_MAX_BLOOD : 0,
                0,
                0L
        );
    }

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
                            .forGetter(VillagerSupernaturalData::curedBefore),
                    Codec.INT.optionalFieldOf("blood_level", 0)
                            .forGetter(VillagerSupernaturalData::bloodLevel),
                    Codec.INT.optionalFieldOf("curing_ticks", 0)
                            .forGetter(VillagerSupernaturalData::curingTicks),
                    Codec.LONG.optionalFieldOf("last_bite_game_time", 0L)
                            .forGetter(VillagerSupernaturalData::lastBiteGameTime)
            ).apply(instance, VillagerSupernaturalData::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, VillagerSupernaturalData> STREAM_CODEC =
            new StreamCodec<>() {
                @Override
                public VillagerSupernaturalData decode(RegistryFriendlyByteBuf buf) {
                    SupernaturalAlignment alignment = SupernaturalAlignment.STREAM_CODEC.decode(buf);
                    int factionLevel = ByteBufCodecs.VAR_INT.decode(buf);
                    int sanguinareTicks = ByteBufCodecs.VAR_INT.decode(buf);
                    int werewolfInfectionTicks = ByteBufCodecs.VAR_INT.decode(buf);
                    boolean transformed = ByteBufCodecs.BOOL.decode(buf);
                    boolean curedBefore = ByteBufCodecs.BOOL.decode(buf);
                    int bloodLevel = ByteBufCodecs.VAR_INT.decode(buf);
                    int curingTicks = ByteBufCodecs.VAR_INT.decode(buf);
                    long lastBiteGameTime = ByteBufCodecs.VAR_LONG.decode(buf);
                    return new VillagerSupernaturalData(
                            alignment,
                            factionLevel,
                            sanguinareTicks,
                            werewolfInfectionTicks,
                            transformed,
                            curedBefore,
                            bloodLevel,
                            curingTicks,
                            lastBiteGameTime
                    );
                }

                @Override
                public void encode(RegistryFriendlyByteBuf buf, VillagerSupernaturalData value) {
                    SupernaturalAlignment.STREAM_CODEC.encode(buf, value.alignment());
                    ByteBufCodecs.VAR_INT.encode(buf, value.factionLevel());
                    ByteBufCodecs.VAR_INT.encode(buf, value.sanguinareTicks());
                    ByteBufCodecs.VAR_INT.encode(buf, value.werewolfInfectionTicks());
                    ByteBufCodecs.BOOL.encode(buf, value.transformed());
                    ByteBufCodecs.BOOL.encode(buf, value.curedBefore());
                    ByteBufCodecs.VAR_INT.encode(buf, value.bloodLevel());
                    ByteBufCodecs.VAR_INT.encode(buf, value.curingTicks());
                    ByteBufCodecs.VAR_LONG.encode(buf, value.lastBiteGameTime());
                }
            };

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

    public boolean isCuring() {
        return curingTicks > 0;
    }

    public VillagerSupernaturalData withAlignment(SupernaturalAlignment next, int level) {
        int nextBlood = next == SupernaturalAlignment.VAMPIRE ? DEFAULT_MAX_BLOOD : 0;
        return new VillagerSupernaturalData(
                next,
                Math.max(0, level),
                0,
                0,
                next == SupernaturalAlignment.WEREWOLF && this.transformed,
                this.curedBefore,
                nextBlood,
                0,
                this.lastBiteGameTime
        );
    }

    public VillagerSupernaturalData withFactionLevel(int level) {
        return new VillagerSupernaturalData(
                this.alignment,
                Math.max(0, level),
                this.sanguinareTicks,
                this.werewolfInfectionTicks,
                this.transformed,
                this.curedBefore,
                this.bloodLevel,
                this.curingTicks,
                this.lastBiteGameTime
        );
    }

    public VillagerSupernaturalData withSanguinareTicks(int nextTicks) {
        return new VillagerSupernaturalData(
                this.alignment,
                this.factionLevel,
                Math.max(0, nextTicks),
                this.werewolfInfectionTicks,
                this.transformed,
                this.curedBefore,
                this.bloodLevel,
                this.curingTicks,
                this.lastBiteGameTime
        );
    }

    public VillagerSupernaturalData withTransformed(boolean nextTransformed) {
        return new VillagerSupernaturalData(
                this.alignment,
                this.factionLevel,
                this.sanguinareTicks,
                this.werewolfInfectionTicks,
                nextTransformed,
                this.curedBefore,
                this.bloodLevel,
                this.curingTicks,
                this.lastBiteGameTime
        );
    }

    public VillagerSupernaturalData withBloodLevel(int nextBlood) {
        int clamped = Math.max(0, Math.min(DEFAULT_MAX_BLOOD, nextBlood));
        return new VillagerSupernaturalData(
                this.alignment,
                this.factionLevel,
                this.sanguinareTicks,
                this.werewolfInfectionTicks,
                this.transformed,
                this.curedBefore,
                clamped,
                this.curingTicks,
                this.lastBiteGameTime
        );
    }

    public VillagerSupernaturalData withCuringTicks(int nextTicks) {
        return new VillagerSupernaturalData(
                this.alignment,
                this.factionLevel,
                this.sanguinareTicks,
                this.werewolfInfectionTicks,
                this.transformed,
                this.curedBefore,
                this.bloodLevel,
                Math.max(0, nextTicks),
                this.lastBiteGameTime
        );
    }

    public VillagerSupernaturalData withLastBiteGameTime(long gameTime) {
        return new VillagerSupernaturalData(
                this.alignment,
                this.factionLevel,
                this.sanguinareTicks,
                this.werewolfInfectionTicks,
                this.transformed,
                this.curedBefore,
                this.bloodLevel,
                this.curingTicks,
                gameTime
        );
    }

    public VillagerSupernaturalData clearedToHuman() {
        return new VillagerSupernaturalData(SupernaturalAlignment.NONE, 0, 0, 0, false, true, 0, 0, 0L);
    }
}
