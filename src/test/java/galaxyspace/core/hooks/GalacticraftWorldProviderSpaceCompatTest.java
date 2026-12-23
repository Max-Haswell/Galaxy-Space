package galaxyspace.core.hooks;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Field;

import org.junit.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

public class GalacticraftWorldProviderSpaceCompatTest
{
    private static final String TARGET_CLASS = "micdoodle8.mods.galacticraft.api.prefab.world.gen.WorldProviderSpace";
    private static final String TARGET_INTERNAL_CLASS = "micdoodle8/mods/galacticraft/api/prefab/world/gen/WorldProviderSpace";
    private static final String VILLAGE_COLLECTION = "net/minecraft/village/VillageCollection";

    @Test
    public void prefersTheRuntimeSelectedFieldName() throws Exception
    {
        Field field = GalacticraftWorldProviderSpaceCompat.getTickCounterField(BothFieldNames.class, "tickCounter");

        assertEquals("tickCounter", field.getName());
    }

    @Test
    public void fallsBackFromTheDeobfuscatedNameToTheSrgName() throws Exception
    {
        Field field = GalacticraftWorldProviderSpaceCompat.getTickCounterField(SrgFieldNameOnly.class, "tickCounter");

        assertEquals("field_75553_e", field.getName());
    }

    @Test(expected = NoSuchFieldException.class)
    public void reportsWhenNeitherKnownFieldNameExists() throws Exception
    {
        GalacticraftWorldProviderSpaceCompat.getTickCounterField(NoFieldNames.class, "tickCounter");
    }

    @Test
    public void transformsOnlyTheExpectedGalacticraftInitializer()
    {
        byte[] original = createWorldProviderSpaceClass();
        GalacticraftWorldProviderSpaceTransformer transformer = new GalacticraftWorldProviderSpaceTransformer();

        byte[] transformed = transformer.transform(TARGET_CLASS, TARGET_CLASS, original);
        assertTrue("The target class should be transformed", transformed != original);
        assertHelperLookupWasInjected(transformed);

        byte[] untouched = transformer.transform("example.OtherClass", "example.OtherClass", original);
        assertSame(original, untouched);
    }

    private static byte[] createWorldProviderSpaceClass()
    {
        ClassWriter writer = new ClassWriter(0);
        writer.visit(Opcodes.V1_6, Opcodes.ACC_PUBLIC, TARGET_INTERNAL_CLASS, null, "java/lang/Object", null);
        writer.visitField(Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC, "tickCounter",
                "Ljava/lang/reflect/Field;", null, null).visitEnd();

        MethodVisitor method = writer.visitMethod(Opcodes.ACC_STATIC, "<clinit>", "()V", null, null);
        method.visitCode();
        method.visitLdcInsn(Type.getObjectType(VILLAGE_COLLECTION));
        method.visitLdcInsn("tickCounter");
        method.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/lang/Class", "getDeclaredField",
                "(Ljava/lang/String;)Ljava/lang/reflect/Field;", false);
        method.visitFieldInsn(Opcodes.PUTSTATIC, TARGET_INTERNAL_CLASS, "tickCounter", "Ljava/lang/reflect/Field;");
        method.visitInsn(Opcodes.RETURN);
        method.visitMaxs(2, 0);
        method.visitEnd();
        writer.visitEnd();
        return writer.toByteArray();
    }

    private static void assertHelperLookupWasInjected(byte[] bytecode)
    {
        final boolean[] helperFound = { false };
        final boolean[] originalLookupFound = { false };
        ClassReader reader = new ClassReader(bytecode);
        reader.accept(new ClassVisitor(Opcodes.ASM5)
        {
            @Override
            public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions)
            {
                if (!"<clinit>".equals(name))
                {
                    return null;
                }

                return new MethodVisitor(Opcodes.ASM5)
                {
                    @Override
                    public void visitMethodInsn(int opcode, String owner, String methodName, String methodDesc,
                            boolean isInterface)
                    {
                        if (opcode == Opcodes.INVOKESTATIC
                                && "galaxyspace/core/hooks/GalacticraftWorldProviderSpaceCompat".equals(owner)
                                && "getTickCounterField".equals(methodName))
                        {
                            helperFound[0] = true;
                        }
                        if ("java/lang/Class".equals(owner) && "getDeclaredField".equals(methodName))
                        {
                            originalLookupFound[0] = true;
                        }
                    }
                };
            }
        }, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);

        assertTrue("Expected the MCP/SRG lookup helper to be injected", helperFound[0]);
        assertFalse("The direct getDeclaredField call should be replaced", originalLookupFound[0]);
    }

    private static final class BothFieldNames
    {
        @SuppressWarnings("unused")
        private int tickCounter;

        @SuppressWarnings("unused")
        private int field_75553_e;
    }

    private static final class SrgFieldNameOnly
    {
        @SuppressWarnings("unused")
        private int field_75553_e;
    }

    private static final class NoFieldNames
    {
        @SuppressWarnings("unused")
        private int other;
    }
}
