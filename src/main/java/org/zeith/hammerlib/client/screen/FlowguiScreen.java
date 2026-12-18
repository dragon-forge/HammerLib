package org.zeith.hammerlib.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jetbrains.annotations.NotNull;
import org.zeith.hammerlib.abstractions.props.KeyMap;
import org.zeith.hammerlib.api.inv.ITickableContainer;
import org.zeith.hammerlib.client.flowgui.data.FlowQuery;
import org.zeith.hammerlib.client.flowgui.objects.GuiRootObject;
import org.zeith.hammerlib.client.flowgui.reader.FlowguiRegistry;
import org.zeith.hammerlib.client.flowgui.util.GuiObjectHelper;

import java.util.*;

public class FlowguiScreen<T extends AbstractContainerMenu>
		extends ScreenWTFMojang<T>
		implements IAdvancedGui
{
	protected ResourceLocation prevFlowId;
	protected GuiRootObject root;
	
	public FlowguiScreen(T container, Inventory playerInv, Component name)
	{
		super(container, playerInv, name);
	}
	
	@Override
	protected void renderLabels(GuiGraphics pose, int mouseX, int mouseY)
	{
		renderForeground(pose, mouseX, mouseY);
	}
	
	@Override
	public List<Rect2i> getExtraAreas()
	{
		return GuiObjectHelper.getAllAreas(root);
	}
	
	@Override
	public Object getIngredientUnderMouse(double mouseX, double mouseY)
	{
		return GuiObjectHelper.getIngredientUnderMouse(root, mouseX, mouseY);
	}
	
	protected void populateQuery(FlowQuery q)
	{
	}
	
	protected void populateKeymap(KeyMap context)
	{
	}
	
	protected final void populateMandatoryKeymap(KeyMap keymap, ResourceLocation id)
	{
		var q = createQuery();
		populateQuery(q);
		keymap
				.with(FlowguiRegistry.QUERY, q)
				.with(FlowguiRegistry.ROOT_ID, id)
				.with(FlowguiRegistry.PREVIOUS_ROOT, root);
	}
	
	protected FlowQuery createQuery()
	{
		return new FlowQuery(this);
	}
	
	@NotNull
	protected ResourceLocation getFlowId()
	{
		return FlowguiRegistry.getId(getClass());
	}
	
	@NotNull
	protected GuiRootObject createRoot(ResourceLocation id)
	{
		var keymap = KeyMap.createHash();
		populateMandatoryKeymap(keymap, id);
		populateKeymap(keymap);
		return FlowguiRegistry.readRoot(keymap);
	}
	
	@Override
	protected void init()
	{
		prevFlowId = getFlowId();
		root = addRenderableWidget(createRoot(prevFlowId));
		imageWidth = (int) root.getScaledWidth();
		imageHeight = (int) root.getScaledHeight();
		super.init();
	}
	
	@Override
	protected void containerTick()
	{
		super.containerTick();
		if(getMenu() instanceof ITickableContainer tc)
			tc.containerTick();
		
		root.sendUpdate();
		
		var newFlowId = getFlowId();
		if(!Objects.equals(newFlowId, prevFlowId))
			init(minecraft, width, height);
	}
	
	protected void updateFields(float partialTime, float smoothPartialTime)
	{
	}
	
	@Override
	protected void renderBackground(GuiGraphics pose, float partialTime, int mouseX, int mouseY)
	{
		updateFields(partialTime, minecraft.getTimer().getGameTimeDeltaPartialTick(true));
	}
	
	@Override
	public boolean mouseDragged(double pMouseX, double pMouseY, int pButton, double pDragX, double pDragY)
	{
		if(root != null && root.mouseDragged(pMouseX, pMouseY, pButton, pDragX, pDragY))
			return true;
		return super.mouseDragged(pMouseX, pMouseY, pButton, pDragX, pDragY);
	}
	
	@Override
	public boolean mouseScrolled(double pMouseX, double pMouseY, double pScrollX, double pScrollY)
	{
		return (root != null && root.mouseScrolled(pMouseX, pMouseY, pScrollX, pScrollY)) || super.mouseScrolled(pMouseX, pMouseY, pScrollX, pScrollY);
	}
	
	@Override
	public boolean keyPressed(int pKeyCode, int pScanCode, int pModifiers)
	{
		return (root != null && root.keyPressed(pKeyCode, pScanCode, pModifiers)) || super.keyPressed(pKeyCode, pScanCode, pModifiers);
	}
	
	@Override
	public boolean keyReleased(int pKeyCode, int pScanCode, int pModifiers)
	{
		return (root != null && root.keyReleased(pKeyCode, pScanCode, pModifiers)) || super.keyReleased(pKeyCode, pScanCode, pModifiers);
	}
	
	@Override
	public boolean charTyped(char pCodePoint, int pModifiers)
	{
		return (root != null && root.charTyped(pCodePoint, pModifiers)) || super.charTyped(pCodePoint, pModifiers);
	}
	
	@Override
	public boolean mouseReleased(double pMouseX, double pMouseY, int pButton)
	{
		return (root != null && root.mouseReleased(pMouseX, pMouseY, pButton)) || super.mouseReleased(pMouseX, pMouseY, pButton);
	}
}