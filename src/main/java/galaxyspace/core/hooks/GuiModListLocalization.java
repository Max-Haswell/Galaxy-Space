package galaxyspace.core.hooks;

import cpw.mods.fml.common.ModMetadata;
import net.minecraft.client.resources.I18n;

/** Client-side formatting helpers used by the Forge mod-list transformer. */
public final class GuiModListLocalization {
    private static final String DESCRIPTION_KEY = "galaxyspace.modinfo.description";
    private static final String DEFAULT_DESCRIPTION = "Global addon for Galacticraft 3.";
    private static final String ORIGINAL_CREDITS = "Thanks to the original Galaxy Space authors.";
    private static final String CONTINUATION_AUTHOR = "Max_Haswell";

    private GuiModListLocalization() {
    }

    public static String localizeDescription(ModMetadata metadata) {
        if (metadata == null || !"GalaxySpace".equalsIgnoreCase(metadata.modId)) {
            return metadata == null ? "" : metadata.description;
        }

        String translated = I18n.format(DESCRIPTION_KEY);
        return DESCRIPTION_KEY.equals(translated)
                ? (metadata.description == null ? DEFAULT_DESCRIPTION : metadata.description)
                : translated;
    }

    public static String localizeLine(String line) {
        if (line == null) {
            return null;
        }

        if (line.startsWith("Version: ")) {
            return translate("galaxyspace.modinfo.version", line, line.substring("Version: ".length()));
        }

        String modIdPrefix = "Mod ID: '";
        String modStateSeparator = "' Mod State: ";
        if (line.startsWith(modIdPrefix)) {
            int stateSeparator = line.indexOf(modStateSeparator, modIdPrefix.length());
            if (stateSeparator >= 0) {
                String modId = line.substring(modIdPrefix.length(), stateSeparator);
                String state = line.substring(stateSeparator + modStateSeparator.length());
                return translate("galaxyspace.modinfo.mod_id_state", line, modId, state);
            }
        }

        if (line.startsWith("Credits: ")) {
            String credits = line.substring("Credits: ".length());
            if (ORIGINAL_CREDITS.equals(credits)) {
                return translate("galaxyspace.modinfo.original_credits", line);
            }
            return translate("galaxyspace.modinfo.credits", line, credits);
        }

        if (line.startsWith("Authors: ")) {
            String authors = line.substring("Authors: ".length());
            if (CONTINUATION_AUTHOR.equals(authors)) {
                return translate("galaxyspace.modinfo.continuation_author", line);
            }
            return translate("galaxyspace.modinfo.authors", line, authors);
        }

        if (line.startsWith("URL: ")) {
            return translate("galaxyspace.modinfo.url", line, line.substring("URL: ".length()));
        }

        if ("No child mods for this mod".equals(line)) {
            return translate("galaxyspace.modinfo.no_children", line);
        }

        if (line.startsWith("Child mods: ")) {
            return translate("galaxyspace.modinfo.children", line, line.substring("Child mods: ".length()));
        }

        return line;
    }

    private static String translate(String key, String fallback, Object... arguments) {
        String translated = I18n.format(key, arguments);
        return key.equals(translated) ? fallback : translated;
    }
}
