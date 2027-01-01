package nischitweaker.asm.zenutils;

import meldexun.asmutil2.HashMapClassNodeClassTransformer;
import meldexun.asmutil2.IClassTransformerRegistry;
import net.minecraft.launchwrapper.IClassTransformer;
import net.minecraft.launchwrapper.Launch;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;

/**
 * ZenUtils assumes every Java version above 8 to be Cleanroom and then skips mixins Cleanroom doesn't need,
 * which crashes anvils on Forge with newer Java (Thallium)
 */
public class ZenUtilsCleanroomCheckTransformer extends HashMapClassNodeClassTransformer implements IClassTransformer {

    @Override
    protected void registerTransformers(IClassTransformerRegistry registry) {
        // IS_CLEANROOM = !SystemUtils.IS_JAVA_1_8
        // Replace the assigned value by Hook.isCleanroom(value)
        registry.add("youyihj.zenutils.Reference", "<clinit>", ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS, method -> {
            for (AbstractInsnNode insn : method.instructions.toArray()) {
                if (insn.getOpcode() == Opcodes.PUTSTATIC && ((FieldInsnNode) insn).name.equals("IS_CLEANROOM"))
                    method.instructions.insertBefore(insn, new MethodInsnNode(Opcodes.INVOKESTATIC, "nischitweaker/asm/zenutils/ZenUtilsCleanroomCheckTransformer$Hook", "isCleanroom", "(Z)Z", false));
            }
        });
    }

    public static class Hook {
        public static boolean isCleanroom(boolean isNewerJava) {
            return isNewerJava && Launch.classLoader.getResource("com/cleanroommc/common/CleanroomVersion.class") != null;
        }
    }
}
