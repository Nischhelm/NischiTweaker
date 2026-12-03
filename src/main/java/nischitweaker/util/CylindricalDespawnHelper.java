package nischitweaker.util;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import nischitweaker.config.ConfigHandler;

public class CylindricalDespawnHelper {
    public static boolean hasCylindricalDespawn(EntityLiving entity) {
        for (EnumCreatureType type : EnumCreatureType.values())
            if (ConfigHandler.vanilla.hasCylindricalDespawn(type.name()) && entity.isCreatureType(type, false))
                return true;
        return false;
    }
}
