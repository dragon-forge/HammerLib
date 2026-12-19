package org.zeith.hammerlib.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.zeith.hammerlib.abstractions.props.KeyMap;
import org.zeith.hammerlib.client.flowgui.data.FlowQuery;
import org.zeith.hammerlib.client.flowgui.objects.GuiRootObject;
import org.zeith.hammerlib.client.flowgui.reader.FlowguiRegistry;

import java.util.Objects;

public class FlowguiSimpleScreen
		extends Screen
{
	protected ResourceLocation prevFlowId;
	protected GuiRootObject root;
	
	protected FlowguiSimpleScreen(Component pTitle)
	{
		super(pTitle);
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
		super.init();
	}
	
	@Override
	public void tick()
	{
		root.sendUpdate();
		
		var newFlowId = getFlowId();
		if(!Objects.equals(newFlowId, prevFlowId))
			init(minecraft, width, height);
	}
	
	protected void updateFields(float partialTime, float smoothPartialTime)
	{
	}
	
	@Override
	public void render(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick)
	{
		renderBackground(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
		updateFields(pPartialTick, minecraft.getTimer().getGameTimeDeltaPartialTick(true));
		super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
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