package galaxyspace.systems.SolarSystem.planets.overworld.gui;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import galaxyspace.GalaxySpace;
import galaxyspace.core.util.GSUtils;
import galaxyspace.systems.SolarSystem.planets.overworld.inventory.ContainerGasGenerator;
import galaxyspace.systems.SolarSystem.planets.overworld.tile.TileEntityGasGenerator;
import micdoodle8.mods.galacticraft.core.client.gui.container.GuiContainerGC;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementInfoRegion;
import micdoodle8.mods.galacticraft.core.energy.EnergyDisplayHelper;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;

@SideOnly(Side.CLIENT)
public class GuiGasGenerator extends GuiContainerGC
{
    private static final ResourceLocation GUI_TEXTURE = new ResourceLocation(GalaxySpace.ASSET_PREFIX, "textures/gui/geothermal_generator.png");
    private final TileEntityGasGenerator tileEntity;
    private final GuiElementInfoRegion fuelTankRegion = new GuiElementInfoRegion(
            (this.width - this.xSize) / 2 + 7, (this.height - this.ySize) / 2 + 28,
            16, 38, new ArrayList<String>(), this.width, this.height, this);

    public GuiGasGenerator(InventoryPlayer playerInventory, TileEntityGasGenerator tileEntity)
    {
        super(new ContainerGasGenerator(playerInventory, tileEntity));
        this.tileEntity = tileEntity;
    }

    @Override
    public void initGui()
    {
        super.initGui();
        this.updateFuelTooltip();
        this.fuelTankRegion.xPosition = (this.width - this.xSize) / 2 + 7;
        this.fuelTankRegion.yPosition = (this.height - this.ySize) / 2 + 28;
        this.fuelTankRegion.parentWidth = this.width;
        this.fuelTankRegion.parentHeight = this.height;
        this.infoRegions.add(this.fuelTankRegion);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY)
    {
        String title = this.tileEntity.getInventoryName();
        this.fontRendererObj.drawString(EnumColor.WHITE + title, 100 - this.fontRendererObj.getStringWidth(title) / 2, 4, 4210752);

        String status;
        if (this.tileEntity.fuelTank.getFluid() == null && this.tileEntity.heatGJperTick <= 0.0F)
        {
            status = EnumColor.RED + GCCoreUtil.translate("gui.status.nofuelgenerator.name");
        }
        else if (this.tileEntity.heatGJperTick <= 0.0F)
        {
            status = GCCoreUtil.translate("gui.status.notGenerating.name");
        }
        else
        {
            status = EnergyDisplayHelper.getEnergyDisplayS(this.tileEntity.heatGJperTick) + "/t";
        }

        this.fontRendererObj.drawString(
                EnumColor.WHITE + GCCoreUtil.translate("gui.message.status.name") + ": " + status,
                72, 50, 4210752);
        this.fontRendererObj.drawString(
                EnumColor.WHITE + GCCoreUtil.translate("container.inventory"),
                14, this.ySize - 93 + 2, 4210752);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY)
    {
        this.mc.renderEngine.bindTexture(GUI_TEXTURE);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

        int left = (this.width - this.xSize) / 2;
        int top = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(left, top, 0, 0, this.xSize, this.ySize);

        FluidStack fuel = this.tileEntity.fuelTank.getFluid();
        if (fuel != null)
        {
            GSUtils.drawFluid(fuel, left + 7, top + 28, 16, 38, this.tileEntity.fuelTank.getCapacity());
        }

        this.mc.renderEngine.bindTexture(GUI_TEXTURE);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.drawTexturedModalRect(left + 5, top + 26, 200, 38, 20, 42);
        this.drawTexturedModalRect(left + 30, top + 33, 176, 58, 24, 16);

        for (int index = 0; index < this.inventorySlots.inventorySlots.size(); index++)
        {
            Slot slot = (Slot) this.inventorySlots.getSlot(index);
            this.drawTexturedModalRect(left + slot.xDisplayPosition - 2, top + slot.yDisplayPosition - 2, 176, 38, 20, 21);
        }

        this.updateFuelTooltip();
    }

    private void updateFuelTooltip()
    {
        List<String> tooltip = new ArrayList<String>();
        FluidStack fuel = this.tileEntity.fuelTank.getFluid();
        if (fuel != null)
        {
            tooltip.add(EnumColor.YELLOW + GCCoreUtil.translate("fluid." + fuel.getFluid().getName()) + ": "
                    + fuel.amount + " / " + this.tileEntity.fuelTank.getCapacity());
        }
        else
        {
            tooltip.add(EnumColor.YELLOW + GCCoreUtil.translate("gui.message.fuel.name") + ": 0 / "
                    + this.tileEntity.fuelTank.getCapacity());
        }
        this.fuelTankRegion.tooltipStrings = tooltip;
    }
}
