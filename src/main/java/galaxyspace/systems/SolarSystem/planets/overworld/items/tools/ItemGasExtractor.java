package galaxyspace.systems.SolarSystem.planets.overworld.items.tools;

import java.util.List;

import org.lwjgl.input.Keyboard;

import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import galaxyspace.GalaxySpace;
import galaxyspace.api.item.IModificationItem;
import galaxyspace.core.prefab.items.modules.ItemModule;
import galaxyspace.core.registers.fluids.GSFluids;
import galaxyspace.core.registers.items.GSItems;
import galaxyspace.core.util.GSCreativeTabs;
import galaxyspace.core.util.GSUtils.Module_Type;
import galaxyspace.systems.SolarSystem.planets.overworld.items.armor.ItemSpaceArmors;
import galaxyspace.systems.SolarSystem.planets.overworld.items.modules.Energy;
import micdoodle8.mods.galacticraft.api.item.ElectricItemHelper;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.items.GCItems;
import micdoodle8.mods.galacticraft.core.items.ISortableItem;
import micdoodle8.mods.galacticraft.core.items.ItemCanisterGeneric;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.block.Block;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class ItemGasExtractor extends ItemElectricBase implements ISortableItem, IModificationItem
{
    private static final int DISCHARGE_COUNT = 100;
    private static final int EXTRACTION_AMOUNT = 200;
    private static final double REACH_DISTANCE = 5.0D;

    public ItemGasExtractor()
    {
        super();
        this.setUnlocalizedName("gas_extractor");
        this.setTextureName(GalaxySpace.ASSET_PREFIX + ":basic/gas_extractor");
        this.setHasSubtypes(true);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public CreativeTabs getCreativeTab()
    {
        return GSCreativeTabs.GSArmorTab;
    }

    @Override
    public float getMaxElectricityStored(ItemStack stack)
    {
        return stack.hasTagCompound() && stack.getTagCompound().hasKey("energy") ? 18000.0F : 6000.0F;
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean selected)
    {
        super.onUpdate(stack, world, entity, slot, selected);

        if (!stack.hasTagCompound())
        {
            stack.setTagCompound(new NBTTagCompound());
        }

        if (!stack.getTagCompound().hasKey(ItemSpaceArmors.mod_count))
        {
            stack.getTagCompound().setInteger(ItemSpaceArmors.mod_count, this.getModificationCount(stack));
        }
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List items)
    {
        if (tab == GSCreativeTabs.GSArmorTab || tab == CreativeTabs.tabAllSearch)
        {
            ItemStack stack = new ItemStack(this, 1, this.getMaxDamage());
            items.add(ElectricItemHelper.getWithCharge(stack, this.getMaxElectricityStored(stack)));
        }
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced)
    {
        if (!stack.hasTagCompound())
        {
            stack.setTagCompound(new NBTTagCompound());
        }

        tooltip.add(GCCoreUtil.translate("gui.gas_extractor.desc"));
        tooltip.add("");
        tooltip.add(EnumColor.GREY + GCCoreUtil.translate("gui.module.available_modules") + " " + stack.getTagCompound().getInteger(ItemSpaceArmors.mod_count));
        tooltip.add("");
        tooltip.add(EnumColor.AQUA + GCCoreUtil.translate("gui.module.list"));

        if (Keyboard.isKeyDown(Keyboard.KEY_LSHIFT))
        {
            for (ItemModule module : this.getAvailableModules())
            {
                if (stack.getTagCompound().hasKey(module.getName()))
                {
                    tooltip.addAll(FMLClientHandler.instance().getClient().fontRenderer.listFormattedStringToWidth(
                            this.check(stack, module.getName()) + GCCoreUtil.translate("gui.module." + module.getName()), 150));
                }
            }
        }
        else
        {
            int keyCode = FMLClientHandler.instance().getClient().gameSettings.keyBindSneak.getKeyCode();
            tooltip.add(EnumColor.DARK_AQUA + GCCoreUtil.translateWithFormat("itemDesc.shift.name", GameSettings.getKeyDisplayString(keyCode)));
        }

        tooltip.add("");
        super.addInformation(stack, player, tooltip, advanced);
    }

    private String check(ItemStack stack, String key)
    {
        if (stack.hasTagCompound() && stack.getTagCompound().getBoolean(key))
        {
            return EnumChatFormatting.DARK_GREEN + "- ";
        }
        return EnumChatFormatting.DARK_RED + "- ";
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player)
    {
        if (world.isRemote || this.getElectricityStored(stack) < DISCHARGE_COUNT)
        {
            return stack;
        }

        int[] target = this.getTargetGasBlock(world, player);
        int canisterSlot = this.findCanisterSlot(player);
        if (target != null && canisterSlot >= 0 && world.setBlockToAir(target[0], target[1], target[2]))
        {
            this.fillCanister(player, canisterSlot, EXTRACTION_AMOUNT);
            player.inventoryContainer.detectAndSendChanges();

            if (!player.capabilities.isCreativeMode)
            {
                this.discharge(stack, DISCHARGE_COUNT, true);
            }
        }

        return stack;
    }

    /** Walk the player's line of sight so the non-colliding gas fluid is targetable in 1.7.10. */
    private int[] getTargetGasBlock(World world, EntityPlayer player)
    {
        Vec3 start = Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ);
        Vec3 look = player.getLook(1.0F);
        int steps = (int) Math.ceil(REACH_DISTANCE * 10.0D);
        int previousX = Integer.MIN_VALUE;
        int previousY = Integer.MIN_VALUE;
        int previousZ = Integer.MIN_VALUE;

        for (int step = 0; step <= steps; step++)
        {
            double distance = step / 10.0D;
            int x = MathHelper.floor_double(start.xCoord + look.xCoord * distance);
            int y = MathHelper.floor_double(start.yCoord + look.yCoord * distance);
            int z = MathHelper.floor_double(start.zCoord + look.zCoord * distance);

            if (x == previousX && y == previousY && z == previousZ)
            {
                continue;
            }
            previousX = x;
            previousY = y;
            previousZ = z;

            Block block = world.getBlock(x, y, z);
            if (block == GSFluids.BlockNatureGas)
            {
                return new int[] { x, y, z };
            }

            if (block != Blocks.air && block.getCollisionBoundingBoxFromPool(world, x, y, z) != null)
            {
                return null;
            }
        }

        return null;
    }

    private int findCanisterSlot(EntityPlayer player)
    {
        for (int slot = 0; slot < player.inventory.mainInventory.length; slot++)
        {
            ItemStack canister = player.inventory.mainInventory[slot];
            if (canister == null)
            {
                continue;
            }

            if ((canister.getItem() == GSItems.NatureGasCanister && canister.getItemDamage() > 1)
                    || (canister.getItem() == GCItems.oilCanister && canister.getItemDamage() == ItemCanisterGeneric.EMPTY))
            {
                return slot;
            }
        }

        return -1;
    }

    private void fillCanister(EntityPlayer player, int slot, int amount)
    {
        ItemStack canister = player.inventory.mainInventory[slot];
        if (canister.getItem() == GSItems.NatureGasCanister)
        {
            int amountToFill = Math.min(amount, canister.getItemDamage() - 1);
            canister.setItemDamage(canister.getItemDamage() - amountToFill);
            player.inventory.setInventorySlotContents(slot, canister);
        }
        else
        {
            player.inventory.setInventorySlotContents(slot, new ItemStack(GSItems.NatureGasCanister, 1,
                    GSItems.NatureGasCanister.getMaxDamage() - amount));
        }
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        return EnumSortCategoryItem.TOOLS;
    }

    @Override
    public Module_Type getType(ItemStack stack)
    {
        return Module_Type.TOOLS;
    }

    @Override
    public int getModificationCount(ItemStack stack)
    {
        return 1;
    }

    public ItemModule[] getAvailableModules()
    {
        return new ItemModule[] { new Energy() };
    }
}
