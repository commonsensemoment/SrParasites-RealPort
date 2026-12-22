package com.example.scapeandrunparasites.compatibility;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import java.util.HashMap;
import net.minecraftforge.fml.ModList;

public class ModCompatibility {
    public static HashMap<String, Boolean> modCompatModules = new HashMap<>();
   public static boolean FLUIDLOGGED_API;

    public static void preInit() {
        modCompatModules.put("ReachFix", ModList.get().isLoaded("reachfix"));
        modCompatModules.put("REID", ModList.get().isLoaded("jeid"));
        SRPMain.LOGGER.info(String.format("[MOD COMPATIBILITY] Checked for %d mods that may be in the list that need patches or alternative code", modCompatModules.size()));
    }

    public static void postInit() {
        if (Boolean.TRUE.equals(modCompatModules.get("REID")) && SRPConfigWorld.biomeRegster && SRPConfigWorld.nodesActivated) {
            SRPMain.LOGGER.error("[MOD COMPATIBILITY] Scape and Run: Parasites is NOT compatible with Roughly Enough IDs or Just Enough IDs. Nodes and biome spread will not function properly as a consequence.");
        }

        SRPMain.LOGGER.info(String.format("[MOD COMPATIBILITY] %d of %d modules activated", modulesActive(), modCompatModules.size()));
    }

    public static int modulesActive() {
        int i = 0;

        for (boolean b : modCompatModules.values()) {
            if (b) {
                ++i;
            }
        }

        return i;
    }

    public static void warnAddonDeprecatedFunction(String oldFunction, String newFunction) {
        SRPMain.LOGGER.warn(String.format("[MOD COMPATIBILITY] An addon is currently using a function that is now deprecated! The old function is %s, and replaced with %s. Failure to update will cause crashes once backwards compatibility is removed. For now, the old function is similar in function to the older version as a failsafe. Please report this to the addon author ASAP.", oldFunction, newFunction));
    }
}
