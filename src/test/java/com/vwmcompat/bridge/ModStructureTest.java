package com.vwmcompat.bridge;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

final class ModStructureTest {
    private static final Set<String> GUARDED_PREFIXES = Set.of(
            "vampirism.", "jawr.", "mca.", "vj.", "vm.", "jm.", "vjm."
    );

    // Client mixins that target vanilla classes are always safe to apply and need no mod guard.
    private static final Set<String> UNCONDITIONAL_PREFIXES = Set.of("client.");

    @Test
    void allDeclaredMixinsAreInGuardedSubpackagesAndPresent() throws Exception {
        try (InputStream is = ModStructureTest.class.getResourceAsStream("/vwm_compat.mixins.json")) {
            assertNotNull(is, "vwm_compat.mixins.json must exist on test classpath");
            JsonObject root = JsonParser.parseReader(new InputStreamReader(is, StandardCharsets.UTF_8)).getAsJsonObject();
            assertEquals("com.vwmcompat.bridge.mixin.VwmCompatMixinPlugin", root.get("plugin").getAsString());

            for (String arrayName : new String[]{"mixins", "client"}) {
                if (!root.has(arrayName)) continue;
                for (JsonElement elem : root.getAsJsonArray(arrayName)) {
                    String mixinRel = elem.getAsString();
                    assertTrue(
                            GUARDED_PREFIXES.stream().anyMatch(mixinRel::startsWith)
                                    || UNCONDITIONAL_PREFIXES.stream().anyMatch(mixinRel::startsWith),
                            "Mixin '" + mixinRel + "' must live under a conditional subpackage or the unconditional client package"
                    );
                    String classPath = "/com/vwmcompat/bridge/mixin/" + mixinRel.replace('.', '/') + ".class";
                    assertNotNull(ModStructureTest.class.getResource(classPath), "Missing compiled mixin " + classPath);
                }
            }
        }
    }

    @Test
    void requiredDataFilesExist() {
        String[] paths = {
                "/data/c/tags/item/crops/garlic.json",
                "/data/c/tags/block/crops/garlic.json",
                "/data/c/tags/item/foods/garlic.json",
                "/data/vampirism/data_maps/entity_type/entity_blood.json",
                "/data/vwm_compat/tags/entity_type/mca_villagers.json",
                "/data/witchery/nature/vampirism_flora.json",
                "/assets/vwm_compat/textures/entity/villager/vampire_overlay.png",
                "/assets/vwm_compat/textures/entity/villager/werewolf_overlay.png"
        };
        for (String p : paths) {
            assertNotNull(ModStructureTest.class.getResource(p), "Expected resource missing: " + p);
        }
    }
}
