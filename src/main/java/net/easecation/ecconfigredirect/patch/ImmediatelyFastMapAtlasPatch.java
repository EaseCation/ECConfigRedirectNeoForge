package net.easecation.ecconfigredirect.patch;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Disables ImmediatelyFast's 4096x4096 RGBA map atlas allocation (64 MiB single texture)
 * which triggers GL_OUT_OF_MEMORY / NativeImage IllegalStateException disconnects on
 * low-VRAM or fragmented address-space GPUs when the first map packet arrives.
 */
public final class ImmediatelyFastMapAtlasPatch {

    private static final String FILE_NAME = "immediatelyfast.json";
    private static final Pattern ENABLED_MAP_ATLAS =
            Pattern.compile("(\"map_atlas_generation\"\\s*:\\s*)true\\b");

    private ImmediatelyFastMapAtlasPatch() {
    }

    public static void apply(ConfigPatchContext context) throws IOException {
        disableMapAtlasGeneration(context.persistentConfigDirectory());
    }

    static boolean disableMapAtlasGeneration(Path persistentDirectory) throws IOException {
        Path configFile = persistentDirectory.resolve(FILE_NAME);
        if (!Files.exists(configFile, LinkOption.NOFOLLOW_LINKS)
                || Files.isDirectory(configFile, LinkOption.NOFOLLOW_LINKS)) {
            return false;
        }
        String original = Files.readString(configFile, StandardCharsets.UTF_8);
        Matcher matcher = ENABLED_MAP_ATLAS.matcher(original);
        if (!matcher.find()) {
            return false;
        }
        String updated = matcher.replaceFirst("$1false");
        Files.writeString(configFile, updated, StandardCharsets.UTF_8);
        ConfigPatchContext.LOGGER.info(
                "Disabled ImmediatelyFast map_atlas_generation in {} to avoid 4096x4096 texture OOM",
                configFile);
        return true;
    }
}
