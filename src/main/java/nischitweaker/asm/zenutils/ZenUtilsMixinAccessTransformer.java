package nischitweaker.asm.zenutils;

import meldexun.asmutil2.ASMUtil;
import meldexun.asmutil2.HashMapClassNodeClassTransformer;
import meldexun.asmutil2.IClassTransformerRegistry;
import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.spongepowered.asm.mixin.transformer.Proxy;

import java.lang.reflect.Field;

/**
 * ZenUtils directly accesses Mixin internals that are only public in MixinBooter's Mixin, which crashes with any other Mixin
 */
public class ZenUtilsMixinAccessTransformer extends HashMapClassNodeClassTransformer implements IClassTransformer {

    private static final String PACKAGE = "org/spongepowered/asm/mixin/transformer/";
    private static final String HOOK = "nischitweaker/asm/zenutils/ZenUtilsMixinAccessTransformer$Hook";

    @Override
    protected void registerTransformers(IClassTransformerRegistry registry) {
        // Replace MixinTransformer.class by Hook.getTransformerClass()
        // Replace Proxy.transformer by Hook.getTransformer()
        // Remove the cast to MixinProcessor, it's only used reflectively
        registry.add("youyihj.zenutils.impl.zenscript.mixin.ZenMixin", "load", ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS, method -> {
            for (AbstractInsnNode insn : method.instructions.toArray()) {
                if (insn instanceof LdcInsnNode && Type.getObjectType(PACKAGE + "MixinTransformer").equals(((LdcInsnNode) insn).cst))
                    ASMUtil.replace(method, insn, new MethodInsnNode(Opcodes.INVOKESTATIC, HOOK, "getTransformerClass", "()Ljava/lang/Class;", false));
                else if (insn.getOpcode() == Opcodes.GETSTATIC && ((FieldInsnNode) insn).owner.equals(PACKAGE + "Proxy") && ((FieldInsnNode) insn).name.equals("transformer"))
                    ASMUtil.replace(method, insn, new MethodInsnNode(Opcodes.INVOKESTATIC, HOOK, "getTransformer", "()Ljava/lang/Object;", false));
                else if (insn.getOpcode() == Opcodes.CHECKCAST && ((TypeInsnNode) insn).desc.equals(PACKAGE + "MixinProcessor"))
                    method.instructions.remove(insn);
            }
        });
    }

    public static class Hook {
        public static Class<?> getTransformerClass() throws ReflectiveOperationException {
            return getTransformer().getClass();
        }

        public static Object getTransformer() throws ReflectiveOperationException {
            Field transformer = Proxy.class.getDeclaredField("transformer");
            transformer.setAccessible(true);
            return transformer.get(null);
        }
    }
}
