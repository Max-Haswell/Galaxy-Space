package galaxyspace.systems.SolarSystem.planets.overworld.items.modules;

import galaxyspace.core.prefab.items.modules.ItemModule;
import galaxyspace.core.util.GSUtils.Module_Type;
import galaxyspace.systems.SolarSystem.planets.overworld.items.armor.ItemSpaceArmors;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class Stepassist extends ItemModule {

	private static final Map<EntityPlayer, Float> STEP_HEIGHT_BEFORE_ASSIST = new WeakHashMap<EntityPlayer, Float>();
	private int energy_cost = 0;

	/**
	 * Restore the player's previous step height after the module stops being worn.
	 * Armor tick callbacks stop as soon as the boots are removed, so this cleanup
	 * is called from the common player-tick handler as well.
	 */
	public static void restoreIfModuleRemoved(EntityPlayer player) {
		ItemStack boots = player.getCurrentArmor(0);
		boolean hasStepAssist = boots != null
				&& boots.getItem() instanceof ItemSpaceArmors
				&& ((ItemSpaceArmors) boots.getItem()).getArmorType(boots) == 0
				&& boots.hasTagCompound()
				&& boots.getTagCompound().getBoolean("stepassist");

		if (!hasStepAssist) {
			restoreStepHeight(player);
		}
	}

	private static void restoreStepHeight(EntityPlayer player) {
		Float previousStepHeight = STEP_HEIGHT_BEFORE_ASSIST.remove(player);
		if (previousStepHeight != null) {
			player.stepHeight = previousStepHeight;
		}
	}
	
	@Override
	public String getName() {
		return "stepassist";
	}

	@Override
	public ItemStack getIcon() {
		return new ItemStack(Items.slime_ball, 1, 0);
	}

	@Override
	public int getEquipmentSlot() {
		return 3;
	}

	@Override
	public boolean isActiveModule() {
		return false;
	}

	@Override
	public ItemStack[] getItemsForModule() {
		return new ItemStack[] { new ItemStack(Items.slime_ball, 4, 0) };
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
	public int getDischargeCount() { return energy_cost; }
	
	@Override
	public void onUpdate(World world, EntityPlayer player, ItemStack itemStack, boolean enable) 
	{
		float step = 0F;		
		
		if(ItemSpaceArmors.pressedKey[1]) {
			step = 1.5F;
			energy_cost = 4;
		}
		else {
			step = 1.0F;
			energy_cost = 0;
		}
		
						
		if (!STEP_HEIGHT_BEFORE_ASSIST.containsKey(player)) {
			STEP_HEIGHT_BEFORE_ASSIST.put(player, player.stepHeight);
		}
		player.stepHeight = step;
	}

}
