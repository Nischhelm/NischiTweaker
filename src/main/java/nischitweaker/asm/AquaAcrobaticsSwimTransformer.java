package nischitweaker.asm;

import fermiumbooter.util.FermiumJarScanner;
import meldexun.asmutil2.ASMUtil;
import meldexun.asmutil2.HashMapClassNodeClassTransformer;
import meldexun.asmutil2.IClassTransformerRegistry;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.launchwrapper.IClassTransformer;
import nischitweaker.Tags;
import nischitweaker.config.ConfigHandler;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class AquaAcrobaticsSwimTransformer extends HashMapClassNodeClassTransformer implements IClassTransformer {
    private static final String HOOK = "nischitweaker/asm/AquaAcrobaticsSwimTransformer$Hook";

    @Override
    protected void registerTransformers(IClassTransformerRegistry registry) {
        if(!ConfigHandler.aquaacrobatics.sprintSwimmingTweaks || !FermiumJarScanner.isModPresent("aquaacrobatics")) return;

        // Aqua Acrobatics replaces EntityPlayer.travel with the @Inject handler EntityPlayerMixin.travel, so its constants are patched in the mixin class itself
        registry.add("com.fuzs.aquaacrobatics.core.mixin.EntityPlayerMixin", "travel", "(FFFLorg/spongepowered/asm/mixin/injection/callback/CallbackInfo;)V", ClassWriter.COMPUTE_MAXS, method -> {
            // -- Collect Targets

            // float f5 = this.isSprinting() ? 0.9F : this.getWaterSlowDown();
            AbstractInsnNode drag = single(method, "sprint drag", insn -> isLdc(insn, 0.9F));
            // double d4 = lookY < -0.2 ? 0.085 : 0.06;
            AbstractInsnNode steeringDown = single(method, "steering looking down", insn -> isLdc(insn, 0.085D));
            AbstractInsnNode steering = single(method, "steering", insn -> isLdc(insn, 0.06D));
            // this.motionY += (lookY - motionY) * d4; -> the instructions from DLOAD lookY to DADD
            AbstractInsnNode lookY = single(method, "steering", insn -> matchesOpcodes(insn,
                    Opcodes.DLOAD, Opcodes.DLOAD, Opcodes.DSUB, Opcodes.DLOAD, Opcodes.DMUL, Opcodes.DADD
            ));
            // if (lookY <= 0.0 || this.isJumping || ...)
            AbstractInsnNode isJumping = single(method, "isJumping", insn ->
                    insn.getOpcode() == Opcodes.GETFIELD &&
                    (((FieldInsnNode) insn).name.equals("isJumping") || ((FieldInsnNode) insn).name.equals("field_70703_bu"))
            );
            // this.moveRelative(strafe, vertical, forward, f6);
            AbstractInsnNode moveRelative = single(method, "moveRelative", insn ->
                    insn.getOpcode() == Opcodes.INVOKEVIRTUAL && ((MethodInsnNode) insn).desc.equals("(FFFF)V")
            );
            if(drag == null || steeringDown == null || steering == null || lookY == null || isJumping == null || moveRelative == null) {
                Tags.LOGGER.error("Aqua Acrobatics sprint swimming tweaks not applied, Aqua Acrobatics version doesn't match");
                return;
            }

            // -- ModifyConstant the targets

            ASMUtil.replace(method, drag, new MethodInsnNode(Opcodes.INVOKESTATIC, HOOK, "getSprintDrag", "()F", false));
            ASMUtil.replace(method, steeringDown, new MethodInsnNode(Opcodes.INVOKESTATIC, HOOK, "getSteeringDown", "()D", false));
            ASMUtil.replace(method, steering, new MethodInsnNode(Opcodes.INVOKESTATIC, HOOK, "getSteering", "()D", false));
            // this.motionY = Hook.steerVertically(this.motionY, lookY, d4, this, this.isJumping);
            AbstractInsnNode steeringStep = next(next(next(lookY)));
            FieldInsnNode jumpingField = (FieldInsnNode) isJumping;
            method.instructions.insertBefore(lookY, ASMUtil.listOf(
                    new VarInsnNode(Opcodes.DLOAD, ((VarInsnNode) lookY).var),
                    new VarInsnNode(Opcodes.DLOAD, ((VarInsnNode) steeringStep).var),
                    new VarInsnNode(Opcodes.ALOAD, 0),
                    new VarInsnNode(Opcodes.ALOAD, 0),
                    new FieldInsnNode(Opcodes.GETFIELD, jumpingField.owner, jumpingField.name, jumpingField.desc),
                    new MethodInsnNode(Opcodes.INVOKESTATIC, HOOK, "steerVertically", "(DDDLnet/minecraft/entity/EntityLivingBase;Z)D", false)
            ));
            AbstractInsnNode dadd = next(next(steeringStep));
            for(AbstractInsnNode insn = lookY, end = dadd.getNext(); insn != end; ) {
                AbstractInsnNode following = insn.getNext();
                method.instructions.remove(insn);
                insn = following;
            }
            method.instructions.insertBefore(moveRelative, ASMUtil.listOf(
                    new VarInsnNode(Opcodes.ALOAD, 0),
                    new MethodInsnNode(Opcodes.INVOKESTATIC, HOOK, "scaleSwimAcceleration", "(FLnet/minecraft/entity/EntityLivingBase;)F", false)
            ));
            Tags.LOGGER.info("Applied Aqua Acrobatics sprint swimming tweaks");
        });
    }

    private static boolean isLdc(AbstractInsnNode insn, Object value) {
        return insn instanceof LdcInsnNode && value.equals(((LdcInsnNode) insn).cst);
    }

    private static boolean matchesOpcodes(AbstractInsnNode insn, int... opcodes) {
        for(int opcode : opcodes) {
            if(insn == null || insn.getOpcode() != opcode) return false;
            insn = next(insn);
        }
        return true;
    }

    private static AbstractInsnNode next(AbstractInsnNode insn) {
        do insn = insn.getNext(); while(insn != null && insn.getOpcode() < 0);
        return insn;
    }

    private static AbstractInsnNode single(MethodNode method, String name, Predicate<AbstractInsnNode> filter) {
        List<AbstractInsnNode> found = ASMUtil.stream(method).filter(filter).collect(Collectors.toList());
        if(found.size() == 1) return found.get(0);
        Tags.LOGGER.error("Expected one {} instruction in Aqua Acrobatics EntityPlayerMixin.travel, found {}", name, found.size());
        return null;
    }

    public static class Hook {
        public static float getSprintDrag() {
            return ConfigHandler.aquaacrobatics.sprintDrag;
        }

        public static double getSteering() {
            return ConfigHandler.aquaacrobatics.steering;
        }

        public static double getSteeringDown() {
            return ConfigHandler.aquaacrobatics.steeringDown;
        }

        public static double steerVertically(double motionY, double lookY, double steering, EntityLivingBase entity, boolean jumping) {
            double target = lookY * ConfigHandler.aquaacrobatics.speedMultiplier;
            if(!jumping || !entity.isInWater()) return motionY + (target - motionY) * steering;
            // The jump key already pushed motionY up this tick (EntityLivingBase.handleJumpWater). Use whichever is faster, jump push or steering, instead of both
            double beforeJump = motionY - 0.04F * entity.getEntityAttribute(EntityLivingBase.SWIM_SPEED).getAttributeValue();
            return Math.max(motionY, beforeJump + (target - beforeJump) * steering);
        }

        public static float scaleSwimAcceleration(float acceleration, EntityLivingBase entity) {
            return entity.isSprinting() ? acceleration * ConfigHandler.aquaacrobatics.speedMultiplier : acceleration;
        }
    }
}
