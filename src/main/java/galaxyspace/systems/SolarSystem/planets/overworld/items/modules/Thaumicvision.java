package galaxyspace.systems.SolarSystem.planets.overworld.items.modules;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import galaxyspace.core.prefab.items.modules.ItemModule;
import galaxyspace.core.util.GSUtils.Module_Type;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class Thaumicvision extends ItemModule {
	private Item getGogglesItem() {
		return GameRegistry.findItem("Thaumcraft", "ItemGoggles");
	}

	@Override
	public String getName() {
		return "thaumicvision";
	}

	@Override
	public ItemStack getIcon() {

		Item goggles = this.getGogglesItem();
		return new ItemStack(goggles == null ? Items.glass_bottle : goggles);
	}

	@Override
	public int getEquipmentSlot() {
		return 0;
	}

	@Override
	public boolean isActiveModule() {
		return false;
	}

	@Override
	public ItemStack[] getItemsForModule() {
		Item goggles = this.getGogglesItem();
		return goggles == null ? null : new ItemStack[] { new ItemStack(goggles) };
	}

	@Override
	public ItemModule[] getForrbidenModules() {
		return null;
	}

	@Override
	public Module_Type getType() {
		return Module_Type.SPACESUIT;
	}
	
	@Override
	public boolean isLoading()
	{
		return Loader.isModLoaded("Thaumcraft");
	}
}
