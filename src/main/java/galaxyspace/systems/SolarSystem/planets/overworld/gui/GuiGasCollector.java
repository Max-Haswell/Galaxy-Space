package galaxyspace.systems.SolarSystem.planets.overworld.gui;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import galaxyspace.GalaxySpace;
import galaxyspace.core.util.GSUtils;
import galaxyspace.systems.SolarSystem.planets.overworld.inventory.ContainerGasCollector;
import galaxyspace.systems.SolarSystem.planets.overworld.tile.TileEntityGasCollector;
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
public class GuiGasCollector extends GuiContainerGC
{
    private static final ResourceLocation GUI_TEXTURE = new ResourceLocation(
            GalaxySpace.ASSET_PREFIX, "textures/gui/base_gui.png");

    private final TileEntityGasCollector tileEntity;
    private final GuiElementInfoRegion electricInfoRegion = new GuiElementInfoRegion(0, 0, 56, 9,
            new ArrayList<String>(), 0, 0, this);
    private final GuiElementInfoRegion gasTankRegion = new GuiElementInfoRegion(0, 0, 16, 38,
            new ArrayList<String>(), 0, 0, this);

    public GuiGasCollector(InventoryPlayer playerInventory, TileEntityGasCollector tileEntity)
    {
        super(new ContainerGasCollector(playerInventory, tileEntity));
        this.tileEntity = tileEntity;
        this.ySize = 204;
    }

    @Override
    public void initGui()
    {
        super.initGui();

        this.electricInfoRegion.xPosition = (this.width - this.xSize) / 2 + 17;
        this.electricInfoRegion.yPosition = (this.height - this.ySize) / 2 + 102;
        this.electricInfoRegion.parentWidth = this.width;
        this.electricInfoRegion.parentHeight = this.height;
        this.infoRegions.add(this.electricInfoRegion);

        List<String> batteryTooltip = new ArrayList<String>();
        batteryTooltip.add(GCCoreUtil.translate("gui.batterySlot.desc.0"));
        batteryTooltip.add(GCCoreUtil.translate("gui.batterySlot.desc.1"));
        this.infoRegions.add(new GuiElementInfoRegion((this.width - this.xSize) / 2 + 77,
                (this.height - this.ySize) / 2 + 93, 18, 18, batteryTooltip, this.width, this.height, this));

        List<String> containerTooltip = new ArrayList<String>();
        containerTooltip.add(GCCoreUtil.translate("gui.gas_collector.container"));
        this.infoRegions.add(new GuiElementInfoRegion((this.width - this.xSize) / 2 + 78,
                (this.height - this.ySize) / 2 + 17, 20, 20, containerTooltip, this.width, this.height, this));

        this.gasTankRegion.xPosition = (this.width - this.xSize) / 2 + 80;
        this.gasTankRegion.yPosition = (this.height - this.ySize) / 2 + 40;
        this.gasTankRegion.parentWidth = this.width;
        this.gasTankRegion.parentHeight = this.height;
        this.infoRegions.add(this.gasTankRegion);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY)
    {
        String title = this.tileEntity.getInventoryName();
        this.fontRendererObj.drawString(EnumColor.WHITE + title,
                86 - this.fontRendererObj.getStringWidth(title) / 2, 1, 4210752);

        String status = this.tileEntity.processTicks > 0
                ? EnumColor.BRIGHT_GREEN + GCCoreUtil.translate("gui.status.running.name")
                : EnumColor.ORANGE + GCCoreUtil.translate("gui.status.idle.name");
        String statusText = EnumColor.WHITE + GCCoreUtil.translate("gui.message.status.name") + ": " + status;
        this.fontRendererObj.drawString(statusText, 128 - this.fontRendererObj.getStringWidth(statusText) / 2,
                104, 4210752);
        this.fontRendererObj.drawString(EnumColor.WHITE + GCCoreUtil.translate("container.inventory"),
                15, this.ySize - 88, 4210752);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY)
    {
        this.mc.renderEngine.bindTexture(GUI_TEXTURE);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

        int left = (this.width - this.xSize) / 2;
        int top = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(left, top, 0, 0, this.xSize, this.ySize);

        List<String> energyTooltip = new ArrayList<String>();
        energyTooltip.add(GCCoreUtil.translate("gui.energyStorage.desc.0"));
        EnergyDisplayHelper.getEnergyDisplayTooltip(this.tileEntity.getEnergyStoredGC(),
                this.tileEntity.getMaxEnergyStoredGC(), energyTooltip);
        this.electricInfoRegion.tooltipStrings = energyTooltip;

        this.drawTexturedModalRect(left + 16, top + 102, 192, 47, 56, 9);
        this.drawTexturedModalRect(left + 4, top + 102, 192, 56, 11, 10);
        if (this.tileEntity.getEnergyStoredGC() > 0.0F)
        {
            int energyLevel = this.tileEntity.getScaledElecticalLevel(55);
            this.drawTexturedModalRect(left + 17, top + 103, 192, 0, energyLevel, 7);
            this.drawTexturedModalRect(left + 3, top + 102, 192, 7, 11, 10);
        }

        for (int index = 0; index < this.inventorySlots.inventorySlots.size(); index++)
        {
            Slot slot = (Slot) this.inventorySlots.getSlot(index);
            int textureX = index == 0 ? 213 : 192;
            this.drawTexturedModalRect(left + slot.xDisplayPosition - 2,
                    top + slot.yDisplayPosition - 2, textureX, 26, 20, 21);
        }

        FluidStack fluid = this.tileEntity.gasTank.getFluid();
        if (fluid != null)
        {
            GSUtils.drawFluid(fluid, this.width / 2 - 8, this.height / 2 - 62,
                    16, 38, this.tileEntity.gasTank.getCapacity());
        }

        this.mc.renderEngine.bindTexture(GUI_TEXTURE);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.drawTexturedModalRect(left + this.xSize / 2 - 10, top + 38, 212, 66, 20, 42);

        List<String> tankTooltip = new ArrayList<String>();
        if (fluid == null)
        {
            tankTooltip.add(EnumColor.YELLOW + GCCoreUtil.translate("gui.message.fuel.name") + ": 0 / "
                    + this.tileEntity.gasTank.getCapacity());
        }
        else
        {
            tankTooltip.add(EnumColor.YELLOW + fluid.getLocalizedName() + ": " + fluid.amount + " / "
                    + this.tileEntity.gasTank.getCapacity());
        }
        this.gasTankRegion.tooltipStrings = tankTooltip;
    }
}
