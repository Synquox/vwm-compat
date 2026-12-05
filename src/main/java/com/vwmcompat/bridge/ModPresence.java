package com.vwmcompat.bridge;

import net.neoforged.fml.ModList;

public final class ModPresence {
    public static final String FACTIONAPI_ID = "factionapi";
    public static final String VAMPIRISM_ID = "vampirism";
    public static final String JAWR_ID = "witchery";
    public static final String MCA_ID = "mca";

    // Older 1.21.1 companions, checked so they don't get handled twice
    public static final String COMPANION_MCA_VAMP_ID = "mca_vamp_compat";
    public static final String COMPANION_VAMP_INTEGRATIONS_ID = "vampirism_integrations";

    private ModPresence() {
    }

    public static boolean isLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    public static boolean hasFactionApi() {
        return isLoaded(FACTIONAPI_ID);
    }

    public static boolean hasVampirism() {
        return hasFactionApi() && isLoaded(VAMPIRISM_ID);
    }

    public static boolean hasJawr() {
        return isLoaded(JAWR_ID);
    }

    public static boolean hasMca() {
        return isLoaded(MCA_ID);
    }

    public static boolean hasVampirismAndJawr() {
        return hasVampirism() && hasJawr();
    }

    public static boolean hasVampirismAndMca() {
        return hasVampirism() && hasMca();
    }

    public static boolean hasJawrAndMca() {
        return hasJawr() && hasMca();
    }

    public static boolean hasAllThree() {
        return hasVampirism() && hasJawr() && hasMca();
    }

    public static boolean hasCompanionMcaVamp() {
        return isLoaded(COMPANION_MCA_VAMP_ID);
    }

    public static boolean hasCompanionVampIntegrations() {
        return isLoaded(COMPANION_VAMP_INTEGRATIONS_ID);
    }

    public static String summary() {
        return "vampirism=" + hasVampirism()
                + ", factionapi=" + hasFactionApi()
                + ", witchery=" + hasJawr()
                + ", mca=" + hasMca();
    }
}
