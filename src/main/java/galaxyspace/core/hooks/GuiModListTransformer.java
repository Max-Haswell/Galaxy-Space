package galaxyspace.core.hooks;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * Localizes Forge's hard-coded mod detail labels, translates the Galaxy Space
 * description at draw time, and removes the duplicate internal version.
 */
public final class GuiModListTransformer implements IClassTransformer {
    private static final String TARGET_CLASS = "cpw.mods.fml.client.GuiModList";
    private static final String TARGET_INTERNAL_CLASS = "cpw/mods/fml/client/GuiModList";
    private static final String DRAW_SCREEN_DESC = "(IIF)V";
    private static final String DRAW_LINE = "drawLine";
    private static final String DRAW_LINE_DESC = "(Ljava/lang/String;II)I";
    private static final String METADATA_CLASS = "cpw/mods/fml/common/ModMetadata";
    private static final String DESCRIPTION_FIELD = "description";
    private static final String LOCALIZATION_CLASS = "galaxyspace/core/hooks/GuiModListLocalization";
    private static final String DUPLICATE_VERSION_FORMAT = "Version: %s (%s)";

    @Override
    public byte[] transform(String name, String transformedName, byte[] basicClass) {
        if (basicClass == null || (!isTarget(name) && !isTarget(transformedName))) {
            return basicClass;
        }

        ClassReader reader = new ClassReader(basicClass);
        ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
        final boolean[] patched = new boolean[3];

        ClassVisitor visitor = new ClassVisitor(Opcodes.ASM5, writer) {
            @Override
            public MethodVisitor visitMethod(int access, String methodName, String descriptor,
                    String signature, String[] exceptions) {
                MethodVisitor methodVisitor = super.visitMethod(access, methodName, descriptor, signature, exceptions);

                // The override's name is obfuscated in production; its signature is unique in GuiModList.
                if (DRAW_SCREEN_DESC.equals(descriptor)) {
                    return new MethodVisitor(Opcodes.ASM5, methodVisitor) {
                        @Override
                        public void visitLdcInsn(Object value) {
                            if (DUPLICATE_VERSION_FORMAT.equals(value)) {
                                super.visitLdcInsn("Version: %s");
                                patched[0] = true;
                                return;
                            }
                            super.visitLdcInsn(value);
                        }

                        @Override
                        public void visitFieldInsn(int opcode, String owner, String fieldName, String fieldDescriptor) {
                            if (opcode == Opcodes.GETFIELD && METADATA_CLASS.equals(owner)
                                    && DESCRIPTION_FIELD.equals(fieldName)
                                    && "Ljava/lang/String;".equals(fieldDescriptor)) {
                                super.visitMethodInsn(Opcodes.INVOKESTATIC, LOCALIZATION_CLASS,
                                        "localizeDescription",
                                        "(Lcpw/mods/fml/common/ModMetadata;)Ljava/lang/String;", false);
                                patched[1] = true;
                                return;
                            }
                            super.visitFieldInsn(opcode, owner, fieldName, fieldDescriptor);
                        }
                    };
                }

                if (DRAW_LINE.equals(methodName) && DRAW_LINE_DESC.equals(descriptor)) {
                    return new MethodVisitor(Opcodes.ASM5, methodVisitor) {
                        @Override
                        public void visitCode() {
                            super.visitCode();
                            super.visitVarInsn(Opcodes.ALOAD, 1);
                            super.visitMethodInsn(Opcodes.INVOKESTATIC, LOCALIZATION_CLASS,
                                    "localizeLine", "(Ljava/lang/String;)Ljava/lang/String;", false);
                            super.visitVarInsn(Opcodes.ASTORE, 1);
                            patched[2] = true;
                        }
                    };
                }

                return methodVisitor;
            }
        };

        reader.accept(visitor, 0);
        if (!patched[0] || !patched[1] || !patched[2]) {
            System.err.println("[GalaxySpace] Forge GuiModList did not match the expected 1.7.10 layout; "
                    + "the mod-list display was left unchanged.");
            return basicClass;
        }

        System.out.println("[GalaxySpace] Patched Forge GuiModList: single version, localized details and description.");
        return writer.toByteArray();
    }

    private static boolean isTarget(String className) {
        return TARGET_CLASS.equals(className) || TARGET_INTERNAL_CLASS.equals(className);
    }
}
