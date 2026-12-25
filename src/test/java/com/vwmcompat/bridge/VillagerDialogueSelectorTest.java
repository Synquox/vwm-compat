package com.vwmcompat.bridge;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.vwmcompat.bridge.compat.mca.VillagerRelationPolicy.Context;
import com.vwmcompat.bridge.compat.mca.dialogue.DialogueCategory;
import com.vwmcompat.bridge.data.SupernaturalAlignment;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

final class VillagerDialogueSelectorTest {
    private static Context ctx(
            SupernaturalAlignment align,
            boolean villagerWitch,
            boolean covenMember,
            boolean covenLeader,
            boolean sterile,
            boolean playerVamp,
            boolean playerHunter,
            boolean disguised,
            boolean playerWitch,
            boolean grotesque,
            boolean huntersHuntWitches
    ) {
        return new Context(
                align, villagerWitch, covenMember, covenLeader, false, 0,
                false, false, false, sterile,
                playerVamp, playerHunter, disguised, playerWitch, grotesque,
                true, huntersHuntWitches, true, true
        );
    }

    private static JsonObject loadLang(String path) throws Exception {
        try (InputStream is = VillagerDialogueSelectorTest.class.getResourceAsStream(path)) {
            assertNotNull(is, "Missing lang file: " + path);
            return JsonParser.parseReader(new InputStreamReader(is, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    @Test
    void selectsDistinctDialogueKeysAcrossAllThreeWayCombinations() {
        assertEquals("vwm_compat.dialogue.vampire_witch.greet.1",
                DialogueCategory.selectKey(ctx(SupernaturalAlignment.VAMPIRE, true, true, false, false, false, false, false, false, false, false), "greet", 0));
        assertEquals("vwm_compat.dialogue.vampire.ally.2",
                DialogueCategory.selectKey(ctx(SupernaturalAlignment.VAMPIRE, false, false, false, false, true, false, false, false, false, false), "greet", 1));
        assertEquals("vwm_compat.dialogue.vampire.hunter.3",
                DialogueCategory.selectKey(ctx(SupernaturalAlignment.VAMPIRE, false, false, false, false, false, true, false, false, false, false), "chat", 2));
        assertEquals("vwm_compat.dialogue.hunter.vampire.1",
                DialogueCategory.selectKey(ctx(SupernaturalAlignment.HUNTER, false, false, false, false, true, false, false, false, false, false), "greet", 0));
        assertEquals("vwm_compat.dialogue.hunter.suspicious.2",
                DialogueCategory.selectKey(ctx(SupernaturalAlignment.HUNTER, false, false, false, false, true, false, true, false, false, false), "greet", 1));
        assertEquals("vwm_compat.dialogue.witch.leader.1",
                DialogueCategory.selectKey(ctx(SupernaturalAlignment.NONE, true, true, true, false, false, false, false, true, false, false), "greet", 0));
        assertEquals("vwm_compat.dialogue.witch.hunter_warn.1",
                DialogueCategory.selectKey(ctx(SupernaturalAlignment.NONE, true, true, false, false, false, true, false, false, false, true), "greet", 0));
        assertEquals("vwm_compat.dialogue.human.grotesque.1",
                DialogueCategory.selectKey(ctx(SupernaturalAlignment.NONE, false, false, false, false, false, false, false, false, true, false), "greet", 0));
        assertEquals("vwm_compat.dialogue.romance.rival.2",
                DialogueCategory.selectKey(ctx(SupernaturalAlignment.HUNTER, false, false, false, false, true, false, false, false, false, false), "flirt", 1));
        assertEquals("vwm_compat.dialogue.sterile.1",
                DialogueCategory.selectKey(ctx(SupernaturalAlignment.NONE, false, false, false, true, false, false, false, false, false, false), "procreate", 0));
    }

    @Test
    void allDialogueKeysExistInEnglishAndGermanLangFiles() throws Exception {
        JsonObject en = loadLang("/assets/vwm_compat/lang/en_us.json");
        JsonObject de = loadLang("/assets/vwm_compat/lang/de_de.json");
        String[] prefixes = {
                "vwm_compat.dialogue.vampire.ally.",
                "vwm_compat.dialogue.vampire.hunter.",
                "vwm_compat.dialogue.vampire.neutral.",
                "vwm_compat.dialogue.vampire_witch.greet.",
                "vwm_compat.dialogue.hunter.ally.",
                "vwm_compat.dialogue.hunter.vampire.",
                "vwm_compat.dialogue.hunter.suspicious.",
                "vwm_compat.dialogue.witch.leader.",
                "vwm_compat.dialogue.witch.ally.",
                "vwm_compat.dialogue.witch.hunter_warn.",
                "vwm_compat.dialogue.human.grotesque.",
                "vwm_compat.dialogue.human.vampire.",
                "vwm_compat.dialogue.romance.rival.",
                "vwm_compat.dialogue.romance.vampire_mortal.",
                "vwm_compat.dialogue.romance.vampire_witch."
        };
        for (String prefix : prefixes) {
            for (int i = 1; i <= DialogueCategory.VARIANTS; i++) {
                String key = prefix + i;
                assertTrue(en.has(key), "Missing EN lang key: " + key);
                assertTrue(de.has(key), "Missing DE lang key: " + key);
            }
        }
        assertTrue(en.has("vwm_compat.dialogue.sterile.1"));
        assertTrue(de.has("vwm_compat.dialogue.sterile.1"));
        assertTrue(en.has("vwm_compat.message.command_denied_infected"));
        assertTrue(de.has("vwm_compat.message.command_denied_infected"));
    }
}
