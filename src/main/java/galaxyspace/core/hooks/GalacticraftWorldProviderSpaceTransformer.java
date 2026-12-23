package galaxyspace.core.hooks;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * Makes Galacticraft 1.7.10's WorldProviderSpace tick-counter reflection
 * tolerant of a mismatch between its deobfuscation check and the names exposed
 * by a modded runtime.
 */
public final class GalacticraftWorldProviderSpaceTransformer implements IClassTransformer
{
    private static final String TARGET_CLASS = "micdoodle8.mods.galacticraft.api.prefab.world.gen.WorldProviderSpace";
    private static final String TARGET_INTERNAL_CLASS = "micdoodle8/mods/galacticraft/api/prefab/world/gen/WorldProviderSpace";
    private static final String CLASS_OWNER = "java/lang/Class";
    private static final String DECLARED_FIELD = "getDeclaredField";
    private static final String DECLARED_FIELD_DESC = "(Ljava/lang/String;)Ljava/lang/reflect/Field;";
    private static final String HELPER_CLASS = "galaxyspace/core/hooks/GalacticraftWorldProviderSpaceCompat";
    private static final String HELPER_METHOD = "getTickCounterField";
    private static final String HELPER_METHOD_DESC = "(Ljava/lang/Class;Ljava/lang/String;)Ljava/lang/reflect/Field;";

    @Override
    public byte[] transform(String name, String transformedName, byte[] basicClass)
    {
        if (basicClass == null || (!isTarget(name) && !isTarget(transformedName)))
        {
            return basicClass;
        }

        try
        {
            if (!hasExpectedTickCounterLookup(basicClass))
            {
                return basicClass;
            }

            return patchTickCounterLookup(basicClass);
        }
        catch (RuntimeException exception)
        {
            System.err.println("[GalaxySpace] Could not inspect Galacticraft WorldProviderSpace; "
                    + "its original initializer was left unchanged: " + exception);
            return basicClass;
        }
    }

    private static boolean isTarget(String className)
    {
        return TARGET_CLASS.equals(className) || TARGET_INTERNAL_CLASS.equals(className);
    }

    private static boolean hasExpectedTickCounterLookup(byte[] bytecode)
    {
        final int[] tickCounterStrings = { 0 };
        final int[] declaredFieldCalls = { 0 };

        ClassReader reader = new ClassReader(bytecode);
        reader.accept(new ClassVisitor(Opcodes.ASM5)
        {
            @Override
            public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions)
            {
                if (!"<clinit>".equals(name) || !"()V".equals(desc))
                {
                    return null;
                }

                return new MethodVisitor(Opcodes.ASM5)
                {
                    @Override
                    public void visitLdcInsn(Object value)
                    {
                        if ("tickCounter".equals(value))
                        {
                            tickCounterStrings[0]++;
                        }
                    }

                    @Override
                    public void visitMethodInsn(int opcode, String owner, String methodName, String methodDesc,
                            boolean isInterface)
                    {
                        if (opcode == Opcodes.INVOKEVIRTUAL && CLASS_OWNER.equals(owner)
                                && DECLARED_FIELD.equals(methodName) && DECLARED_FIELD_DESC.equals(methodDesc))
                        {
                            declaredFieldCalls[0]++;
                        }
                    }
                };
            }
        }, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);

        return tickCounterStrings[0] > 0 && declaredFieldCalls[0] == 1;
    }

    private static byte[] patchTickCounterLookup(byte[] bytecode)
    {
        ClassReader reader = new ClassReader(bytecode);
        ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
        final int[] patchedCalls = { 0 };

        ClassVisitor visitor = new ClassVisitor(Opcodes.ASM5, writer)
        {
            @Override
            public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions)
            {
                MethodVisitor methodVisitor = super.visitMethod(access, name, desc, signature, exceptions);
                if (!"<clinit>".equals(name) || !"()V".equals(desc))
                {
                    return methodVisitor;
                }

                return new MethodVisitor(Opcodes.ASM5, methodVisitor)
                {
                    @Override
                    public void visitMethodInsn(int opcode, String owner, String methodName, String methodDesc,
                            boolean isInterface)
                    {
                        if (opcode == Opcodes.INVOKEVIRTUAL && CLASS_OWNER.equals(owner)
                                && DECLARED_FIELD.equals(methodName) && DECLARED_FIELD_DESC.equals(methodDesc))
                        {
                            super.visitMethodInsn(Opcodes.INVOKESTATIC, HELPER_CLASS, HELPER_METHOD,
                                    HELPER_METHOD_DESC, false);
                            patchedCalls[0]++;
                            return;
                        }

                        super.visitMethodInsn(opcode, owner, methodName, methodDesc, isInterface);
                    }
                };
            }
        };

        reader.accept(visitor, 0);
        if (patchedCalls[0] != 1)
        {
            System.err.println("[GalaxySpace] Galacticraft WorldProviderSpace did not match the expected "
                    + "tick-counter lookup; its original initializer was left unchanged.");
            return bytecode;
        }

        System.out.println("[GalaxySpace] Patched Galacticraft WorldProviderSpace to resolve the "
                + "VillageCollection tick counter using MCP/SRG field names.");
        return writer.toByteArray();
    }
}
