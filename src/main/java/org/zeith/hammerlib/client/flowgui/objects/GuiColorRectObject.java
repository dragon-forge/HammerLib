package org.zeith.hammerlib.client.flowgui.objects;

import net.minecraft.util.FastColor;
import org.zeith.hammerlib.client.flowgui.*;
import org.zeith.hammerlib.util.colors.ColorHelper;

public class GuiColorRectObject
		extends GuiObject
{
	public float red = 1.0F, green = 1.0F, blue = 1.0F;
	
	public GuiColorRectObject(String name)
	{
		super(name);
	}
	
	public GuiColorRectObject setColor(int color)
	{
		this.red = ColorHelper.getRed(color);
		this.green = ColorHelper.getGreen(color);
		this.blue = ColorHelper.getBlue(color);
		return this;
	}
	
	@Override
	protected void render(Graphics gfx, MousePos pos)
	{
		gfx.fillF(0, 0, width, height, 0F, FastColor.ARGB32.colorFromFloat(red, green, blue, alphaValue));
	}
}