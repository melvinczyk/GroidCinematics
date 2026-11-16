package com.groid.cinematics.memory.delve;

import com.google.gson.*;
import org.junit.jupiter.api.Test;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

/** A family with a role the enum lacks ("ambush") made DelveData.themes() throw and the whole Delve fail to load (0.278.0). */
class ThemeRolesTest {
    @Test void everyFamilyRoleIsARole() {
        JsonObject root = JsonParser.parseReader(new InputStreamReader(getClass().getResourceAsStream("/data/groidcinematics/memory/delve/themes.json"), StandardCharsets.UTF_8)).getAsJsonObject();
        for (JsonElement t : root.getAsJsonArray("themes"))
            for (JsonElement f : t.getAsJsonObject().getAsJsonArray("families")) {
                String role = f.getAsJsonObject().get("role").getAsString();
                assertDoesNotThrow(() -> Theme.Role.valueOf(role.toUpperCase(java.util.Locale.ROOT)), t.getAsJsonObject().get("id") + ": " + f);
            }
    }
}
