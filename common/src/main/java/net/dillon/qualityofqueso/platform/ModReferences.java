package net.dillon.qualityofqueso.platform;

import net.dillon.dillonlib.core.DillonLibModReferences;
import net.dillon.dillonlib.platform.info.ModReference;

public class ModReferences {
    public static final ModReference VIAFABRICPLUS = ModReference.of("viafabricplus");
    private static final ModReference FOV_CHANGER = ModReference.of("fovchanger");

    public static boolean isFovChangerLoaded() {
        return DillonLibModReferences.isModLoaded(FOV_CHANGER);
    }
}