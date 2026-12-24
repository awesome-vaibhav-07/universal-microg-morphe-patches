package io.github.universalmicrog.patches.all.misc.microg;

import app.morphe.patcher.patch.Patch;
import app.morphe.patcher.patch.PatchDefinition;
import app.morphe.patcher.patch.PatchFunctionsKt;
import app.morphe.patcher.patch.PatchKt;
import app.morphe.patcher.xml.ResourceXml;
import app.morphe.patcher.xml.XmlElement;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Set;
import java.util.logging.Logger;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;

public final class AmoledThemePatchKt {
    private static final Set<String> DARK_HEX = new HashSet<>(Arrays.asList(
            "#121212", "#ff121212",
            "#181818", "#ff181818",
            "#1c1c1c", "#ff1c1c1c",
            "#1e1e1e", "#ff1e1e1e",
            "#1f1f1f", "#ff1f1f1f",
            "#202020", "#ff202020",
            "#212121", "#ff212121",
            "#242424", "#ff242424",
            "#262626", "#ff262626",
            "#2b2b2b", "#ff2b2b2b",
            "#303030", "#ff303030"
    ));

    private static final Patch amoledThemePatch = PatchKt.patch(
            "AMOLED Dark Theme",
            "Converts Dark theme background and surface colors in res/values-night/colors.xml and res/values/colors.xml to pure AMOLED black (#000000).",
            false,
            new Function1<PatchDefinition, Unit>() {
                @Override
                public Unit invoke(PatchDefinition def) {
                    def.execute(new Function0<Unit>() {
                        @Override
                        public Unit invoke() {
                            Logger log = Logger.getLogger("AmoledThemePatch");
                            int changed = 0;
                            changed += patchColorsXml("res/values-night/colors.xml", false);
                            changed += patchColorsXml("res/values/colors.xml", true);
                            log.info("AMOLED Dark Theme: updated " + changed + " color entries to #ff000000.");
                            return Unit.INSTANCE;
                        }
                    });
                    return Unit.INSTANCE;
                }
            }
    );

    private AmoledThemePatchKt() {}

    public static Patch getAmoledThemePatch() {
        return amoledThemePatch;
    }

    private static int patchColorsXml(String path, boolean requireDarkName) {
        ResourceXml xml = PatchFunctionsKt.resourceXmlOrNull$default(path, null, 2, null);
        if (xml == null) {
            return 0;
        }
        int count = 0;
        try {
            Iterator<XmlElement> it = xml.elements("color").iterator();
            while (it.hasNext()) {
                XmlElement el = it.next();
                String text = el.getText();
                if (text == null) {
                    continue;
                }
                String lower = text.trim().toLowerCase(Locale.ROOT);
                if (!DARK_HEX.contains(lower)) {
                    continue;
                }
                if (requireDarkName) {
                    String name = el.attribute("name");
                    if (name == null) {
                        continue;
                    }
                    String n = name.toLowerCase(Locale.ROOT);
                    if (!n.contains("dark") && !n.contains("night") && !n.contains("black")) {
                        continue;
                    }
                }
                el.setText("#ff000000");
                count++;
            }
        } finally {
            try {
                xml.close();
            } catch (Exception ignored) {}
        }
        return count;
    }
}
