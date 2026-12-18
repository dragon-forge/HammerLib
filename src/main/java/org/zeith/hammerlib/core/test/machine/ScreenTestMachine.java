package org.zeith.hammerlib.core.test.machine;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.zeith.hammerlib.client.flowgui.reader.XmlFlowgui;
import org.zeith.hammerlib.client.screen.*;

@XmlFlowgui("test_machine")
@IAdvancedGui.ApplyToJEI
public class ScreenTestMachine
		extends FlowguiScreen<ContainerTestMachine>
		implements IAdvancedGui
{
	public TileTestMachine tile;
	public float progress;
	
	public ScreenTestMachine(ContainerTestMachine container, Inventory inv, Component label)
	{
		super(container, inv, label);
		this.tile = container.tile;
		setSize(176, 166);
	}
	
	@Override
	protected void containerTick()
	{
		menu.containerTick();
		super.containerTick();
	}
	
	@Override
	protected void updateFields(float partialTime, float smoothPartialTime)
	{
		float maxProgress = 200F;
		int mp = tile.maxProgress.getInt();
		if(mp > 0) maxProgress = mp;
		progress = tile.progress.getInt() / maxProgress;
	}
}