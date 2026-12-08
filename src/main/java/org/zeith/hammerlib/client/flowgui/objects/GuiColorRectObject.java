package org.zeith.hammerlib.client.flowgui.objects;

import org.zeith.hammerlib.client.flowgui.*;

public class GuiColorRectObject
		extends GuiObject
{
	public int color = 0xFFFFFFFF;
	
	public GuiColorRectObject(String name)
	{
		super(name);
	}
	
	public GuiColorRectObject setColor(int color)
	{
		this.color = color;
		return this;
	}
	
	@Override
	protected void render(Graphics gfx, MousePos pos)
	{
		gfx.fillF(0, 0, width, height, 0F, color);
	}
}