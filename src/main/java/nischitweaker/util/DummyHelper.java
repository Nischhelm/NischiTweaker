package nischitweaker.util;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.util.ResourceLocation;

public class DummyHelper {
    private static final ResourceLocation DUMMY = new ResourceLocation("testdummy", "dummy");

    public static boolean isDummy(Entity entity) {
        return entity != null && DUMMY.equals(EntityList.getKey(entity));
    }
}
