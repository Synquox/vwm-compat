package com.vwmcompat.bridge;

import com.vwmcompat.bridge.compat.vj.VjProtectionAndCurseHandler;
import com.vwmcompat.bridge.data.SupernaturalAlignment;
import com.vwmcompat.bridge.data.VillagerSupernaturalData;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

final class BugFixRegressionTest {
    @Test
    void werewolvesDependencyRangeMatchesMcPrefixedVersion() throws Exception {
        try (InputStream is = BugFixRegressionTest.class.getResourceAsStream("/META-INF/neoforge.mods.toml")) {
            assertNotNull(is, "neoforge.mods.toml must exist");
            String toml = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            int idx = toml.indexOf("modId = \"werewolves\"");
            assertTrue(idx >= 0, "werewolves dependency section must exist");
            String section = toml.substring(idx, Math.min(toml.length(), idx + 200));
            assertTrue(section.contains("versionRange = \"[26.1.2-2.0.0-beta.1,26.1.2-3.0)\""),
                    "werewolves range must match 26.1.2-2.0.0-beta.1, found:\n" + section);
        }
    }

    @Test
    void poppetGuardUsesActualVampirismBloodLossId() {
        assertTrue(VjProtectionAndCurseHandler.PROTECTED_DAMAGE_IDS.contains("vampirism:blood_loss"),
                "Poppet guard must include vampirism:blood_loss");
        assertFalse(VjProtectionAndCurseHandler.PROTECTED_DAMAGE_IDS.contains("vampirism:no_blood"),
                "Poppet guard must not use the Java field name vampirism:no_blood");
        assertTrue(VjProtectionAndCurseHandler.PROTECTED_DAMAGE_IDS.contains("vampirism:dbno"));
        assertTrue(VjProtectionAndCurseHandler.PROTECTED_DAMAGE_IDS.contains("vampirism:stake"));
        assertTrue(VjProtectionAndCurseHandler.PROTECTED_DAMAGE_IDS.contains("factionapi:leave_faction"));
    }

    @Test
    void forbiddenMagicModuleRegistersHandler() throws Exception {
        String path = "/com/vwmcompat/bridge/compat/forbiddenmagic/ForbiddenMagicCompatModule.class";
        try (InputStream is = BugFixRegressionTest.class.getResourceAsStream(path)) {
            assertNotNull(is, "ForbiddenMagicCompatModule.class must exist");
            String bytes = new String(is.readAllBytes(), StandardCharsets.ISO_8859_1);
            assertTrue(bytes.contains("ForbiddenMagicHandler"),
                    "ForbiddenMagicCompatModule must instantiate and register ForbiddenMagicHandler");
            assertTrue(bytes.contains("EVENT_BUS"),
                    "ForbiddenMagicCompatModule must register on NeoForge.EVENT_BUS");
        }
    }

    @Test
    void withTransformedPreservesInfectionTimersAndLevel() {
        VillagerSupernaturalData initial = new VillagerSupernaturalData(
                SupernaturalAlignment.WEREWOLF, 3, 45, 120, false, true
        );
        VillagerSupernaturalData transformed = initial.withTransformed(true);
        assertEquals(SupernaturalAlignment.WEREWOLF, transformed.alignment());
        assertEquals(3, transformed.factionLevel());
        assertEquals(45, transformed.sanguinareTicks());
        assertEquals(120, transformed.werewolfInfectionTicks());
        assertTrue(transformed.transformed());
        assertTrue(transformed.curedBefore());

        VillagerSupernaturalData reverted = transformed.withTransformed(false);
        assertEquals(initial, reverted);
    }

    @Test
    void withFactionLevelPreservesBloodCuringAndBiteTime() {
        VillagerSupernaturalData initial = new VillagerSupernaturalData(
                SupernaturalAlignment.VAMPIRE, 0, 12, 34, true, true, 7, 180, 9999L
        );
        VillagerSupernaturalData promoted = initial.withFactionLevel(1);
        assertEquals(SupernaturalAlignment.VAMPIRE, promoted.alignment());
        assertEquals(1, promoted.factionLevel());
        assertEquals(12, promoted.sanguinareTicks());
        assertEquals(34, promoted.werewolfInfectionTicks());
        assertTrue(promoted.transformed());
        assertTrue(promoted.curedBefore());
        assertEquals(7, promoted.bloodLevel());
        assertEquals(180, promoted.curingTicks());
        assertEquals(9999L, promoted.lastBiteGameTime());
    }
}
