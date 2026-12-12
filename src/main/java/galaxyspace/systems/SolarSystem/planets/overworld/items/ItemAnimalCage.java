package galaxyspace.systems.SolarSystem.planets.overworld.items;

import java.util.List;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import galaxyspace.GalaxySpace;
import galaxyspace.core.util.GSCreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

/** A reusable, single-animal carrier with a limited number of releases. */
public class ItemAnimalCage extends Item
{
    private static final String ENTITY_DATA_TAG = "entityData";
    private static final String RELEASE_COUNT_TAG = "destroyedLvl";
    private static final int MAX_RELEASES = 3;

    public ItemAnimalCage()
    {
        this.setUnlocalizedName("animal_cage");
        this.setTextureName(GalaxySpace.ASSET_PREFIX + ":basic/animal_cage");
        this.setMaxStackSize(1);
        this.setMaxDamage(0);
        this.setCreativeTab(GSCreativeTabs.GSItemsTab);
    }

    @Override
    public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target)
    {
        if (!(target instanceof EntityAnimal) || getStoredAnimalData(stack) != null)
        {
            return false;
        }

        if (player.worldObj.isRemote)
        {
            return true;
        }

        String entityId = EntityList.getEntityString(target);
        if (entityId == null)
        {
            return false;
        }

        NBTTagCompound entityData = new NBTTagCompound();
        target.writeToNBT(entityData);
        entityData.setString("id", entityId);

        NBTTagCompound cageData = stack.hasTagCompound() ? stack.getTagCompound() : new NBTTagCompound();
        cageData.setTag(ENTITY_DATA_TAG, entityData);
        stack.setTagCompound(cageData);
        target.setDead();
        player.inventory.markDirty();
        return true;
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
            float hitX, float hitY, float hitZ)
    {
        NBTTagCompound entityData = getStoredAnimalData(stack);
        if (entityData == null)
        {
            return false;
        }

        if (world.isRemote)
        {
            return true;
        }

        Entity storedAnimal = EntityList.createEntityFromNBT(entityData, world);
        if (!(storedAnimal instanceof EntityAnimal))
        {
            if (storedAnimal != null)
            {
                storedAnimal.setDead();
            }
            return false;
        }

        storedAnimal.setLocationAndAngles(x + 0.5D, y + 1.0D, z + 0.5D, player.rotationYaw, 0.0F);
        if (!world.spawnEntityInWorld(storedAnimal))
        {
            storedAnimal.setDead();
            return false;
        }

        NBTTagCompound cageData = stack.getTagCompound();
        cageData.removeTag(ENTITY_DATA_TAG);
        int releases = cageData.getInteger(RELEASE_COUNT_TAG) + 1;
        cageData.setInteger(RELEASE_COUNT_TAG, releases);
        if (releases >= MAX_RELEASES)
        {
            stack.stackSize--;
        }

        player.inventory.markDirty();
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced)
    {
        tooltip.add(GCCoreUtil.translate("gui.animal_cage.desc"));

        NBTTagCompound entityData = getStoredAnimalData(stack);
        if (entityData != null)
        {
            String entityId = entityData.getString("id");
            if (!entityId.isEmpty())
            {
                tooltip.add(GCCoreUtil.translate("gui.animal_cage_stored.desc") + " " + entityId);
            }
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean showDurabilityBar(ItemStack stack)
    {
        return stack.hasTagCompound() && stack.getTagCompound().getInteger(RELEASE_COUNT_TAG) > 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public double getDurabilityForDisplay(ItemStack stack)
    {
        if (!stack.hasTagCompound())
        {
            return 0.0D;
        }

        double wear = (double) stack.getTagCompound().getInteger(RELEASE_COUNT_TAG) / (double) MAX_RELEASES;
        return Math.max(0.0D, Math.min(1.0D, wear));
    }

    private static NBTTagCompound getStoredAnimalData(ItemStack stack)
    {
        if (stack != null && stack.hasTagCompound() && stack.getTagCompound().hasKey(ENTITY_DATA_TAG))
        {
            return stack.getTagCompound().getCompoundTag(ENTITY_DATA_TAG);
        }

        return null;
    }
}
