package net.easecation.ecconfigredirect.patch;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImmediatelyFastMapAtlasPatchTest {

    @Test
    void disablesEnabledMapAtlasInExistingConfig(@TempDir Path tempDir) throws Exception {
        Path cfg = tempDir.resolve("immediatelyfast.json");
        Files.writeString(cfg, "{\n  \"font_atlas_resizing\": true,\n  \"map_atlas_generation\": true\n}\n", StandardCharsets.UTF_8);

        assertTrue(ImmediatelyFastMapAtlasPatch.disableMapAtlasGeneration(tempDir));
        String content = Files.readString(cfg, StandardCharsets.UTF_8);
        assertTrue(content.contains("\"map_atlas_generation\": false"));
        assertTrue(content.contains("\"font_atlas_resizing\": true"));
        // Idempotent on second run
        assertFalse(ImmediatelyFastMapAtlasPatch.disableMapAtlasGeneration(tempDir));
    }

    @Test
    void skipsWhenFileIsMissing(@TempDir Path tempDir) throws Exception {
        assertFalse(ImmediatelyFastMapAtlasPatch.disableMapAtlasGeneration(tempDir));
    }
}
