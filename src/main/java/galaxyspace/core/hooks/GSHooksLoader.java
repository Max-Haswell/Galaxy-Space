package galaxyspace.core.hooks;

import cpw.mods.fml.relauncher.IFMLLoadingPlugin.MCVersion;
import galaxyspace.core.hooklib.minecraft.HookLoader;
import galaxyspace.core.hooklib.minecraft.PrimaryClassTransformer;

@MCVersion("1.7.10")
public class GSHooksLoader extends HookLoader{

	@Override
    public String[] getASMTransformerClass() {
        return new String[]{
                GalacticraftRocketFuelTransformer.class.getName(),
                GalacticraftWorldProviderSpaceTransformer.class.getName(),
                GuiModListTransformer.class.getName(),
                PrimaryClassTransformer.class.getName()
        };
    }
	
	@Override
	protected void registerHooks() {
		registerHookContainer("galaxyspace.core.hooks.GSHooksManager");
	}

}
