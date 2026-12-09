package galaxyspace.core.hooks;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * Repairs Galacticraft GTNH's legacy Galaxy Space fuel integration at runtime.
 *
 * Older Galacticraft versions put lookups for Galaxy Space rocket tiers 4-8 in
 * one all-or-nothing block. Galaxy Space only implements tiers 4-6, so the
 * lookups for tiers 7-8 prevent even the supported rockets from being handled.
 * This transformer redirects that block's mod-presence check through Galaxy
 * Space's compatibility helper and registers fuels for the actual supported
 * rocket classes instead of manufacturing unsupported rocket classes.
 */
public final class GalacticraftRocketFuelTransformer implements IClassTransformer {
    private static final String TARGET_CLASS = "micdoodle8.mods.galacticraft.core.recipe.RecipeManagerGC";
    private static final String TARGET_METHOD = "addUniversalRecipes";
    private static final String TARGET_METHOD_DESC = "()V";
    private static final String GALAXY_SPACE_MOD_ID = "GalaxySpace";
    private static final String TIER_7_CLASS = "galaxyspace.core.entity.rocket.EntityTier7Rocket";
    private static final String TIER_8_CLASS = "galaxyspace.core.entity.rocket.EntityTier8Rocket";
    private static final String LOADER_CLASS = "cpw/mods/fml/common/Loader";
    private static final String COMPAT_CLASS = "galaxyspace/core/integration/GalacticraftRocketFuelCompat";
    private static final String MOD_LOADED_DESC = "(Ljava/lang/String;)Z";

    @Override
    public byte[] transform(String name, String transformedName, byte[] basicClass) {
        if (basicClass == null || (!TARGET_CLASS.equals(name) && !TARGET_CLASS.equals(transformedName))) {
            return basicClass;
        }

        if (!hasUnsupportedGalaxySpaceRocketLookups(basicClass)) {
            return basicClass;
        }

        return patchLegacyIntegration(basicClass);
    }

    private static boolean hasUnsupportedGalaxySpaceRocketLookups(byte[] bytecode) {
        final boolean[] found = new boolean[5];
        ClassReader reader = new ClassReader(bytecode);
        reader.accept(new ClassVisitor(Opcodes.ASM5) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
                if (!TARGET_METHOD.equals(name) || !TARGET_METHOD_DESC.equals(desc)) {
                    return null;
                }

                return new MethodVisitor(Opcodes.ASM5) {
                    @Override
                    public void visitLdcInsn(Object value) {
                        if (TIER_7_CLASS.equals(value)) {
                            found[0] = true;
                        } else if (TIER_8_CLASS.equals(value)) {
                            found[1] = true;
                        } else if (GALAXY_SPACE_MOD_ID.equals(value)) {
                            found[2] = true;
                        }
                    }

                    @Override
                    public void visitMethodInsn(int opcode, String owner, String methodName, String methodDesc, boolean isInterface) {
                        if (opcode == Opcodes.INVOKESTATIC && "java/lang/Class".equals(owner)
                                && "forName".equals(methodName)
                                && "(Ljava/lang/String;)Ljava/lang/Class;".equals(methodDesc)) {
                            found[3] = true;
                        }
                        if (opcode == Opcodes.INVOKESTATIC && LOADER_CLASS.equals(owner)
                                && "isModLoaded".equals(methodName) && MOD_LOADED_DESC.equals(methodDesc)) {
                            found[4] = true;
                        }
                    }
                };
            }
        }, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);

        return found[0] && found[1] && found[2] && found[3] && found[4];
    }

    private static byte[] patchLegacyIntegration(byte[] bytecode) {
        ClassReader reader = new ClassReader(bytecode);
        ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
        final boolean[] patched = new boolean[2];

        ClassVisitor visitor = new ClassVisitor(Opcodes.ASM5, writer) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
                MethodVisitor methodVisitor = super.visitMethod(access, name, desc, signature, exceptions);
                if (!TARGET_METHOD.equals(name) || !TARGET_METHOD_DESC.equals(desc)) {
                    return methodVisitor;
                }

                return new MethodVisitor(Opcodes.ASM5, methodVisitor) {
                    @Override
                    public void visitCode() {
                        super.visitCode();
                        super.visitMethodInsn(Opcodes.INVOKESTATIC, COMPAT_CLASS,
                                "registerSupportedRocketFuels", "()V", false);
                        patched[0] = true;
                    }

                    @Override
                    public void visitMethodInsn(int opcode, String owner, String methodName, String methodDesc, boolean isInterface) {
                        if (opcode == Opcodes.INVOKESTATIC && LOADER_CLASS.equals(owner)
                                && "isModLoaded".equals(methodName) && MOD_LOADED_DESC.equals(methodDesc)) {
                            super.visitMethodInsn(Opcodes.INVOKESTATIC, COMPAT_CLASS,
                                    "isLoadedForLegacyRecipeManager", methodDesc, false);
                            patched[1] = true;
                            return;
                        }
                        super.visitMethodInsn(opcode, owner, methodName, methodDesc, isInterface);
                    }
                };
            }
        };

        reader.accept(visitor, 0);
        if (!patched[0] || !patched[1]) {
            System.err.println("[GalaxySpace] Could not safely patch Galacticraft's legacy rocket integration; "
                    + "the original class was left unchanged.");
            return bytecode;
        }

        System.out.println("[GalaxySpace] Patched Galacticraft RecipeManagerGC: unsupported Tier 7/8 lookups "
                + "are bypassed and fuel is registered for Galaxy Space's real Tier 4-6 rockets.");
        return writer.toByteArray();
    }
}
