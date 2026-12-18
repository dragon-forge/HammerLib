package org.zeith.hammerlib.client.flowgui.objects;

import lombok.Getter;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.util.*;
import org.zeith.hammerlib.client.flowgui.*;
import org.zeith.hammerlib.util.colors.ColorHelper;

public class GuiTextObject
		extends GuiObject
{
	protected @Getter Font font;
	protected @Getter FormattedCharSequence text;
	public float red, green, blue;
	public boolean shadow;
	
	public GuiTextObject(String name, Font font, FormattedCharSequence text, int color, boolean shadow)
	{
		super(name);
		this.font = font;
		this.text = text;
		this.shadow = shadow;
		setColor(color);
		updateDimensions();
	}
	
	public GuiTextObject setColor(int color)
	{
		this.red = ColorHelper.getRed(color);
		this.green = ColorHelper.getGreen(color);
		this.blue = ColorHelper.getBlue(color);
		return this;
	}
	
	public GuiTextObject setShadow(boolean shadow)
	{
		this.shadow = shadow;
		return this;
	}
	
	public GuiTextObject setFont(Font font)
	{
		this.font = font;
		updateDimensions();
		return this;
	}
	
	public GuiTextObject setText(Component text)
	{
		return setText(text.getVisualOrderText());
	}
	
	public GuiTextObject setText(FormattedCharSequence text)
	{
		this.text = text;
		updateDimensions();
		return this;
	}
	
	public void updateDimensions()
	{
		this.width = font.width(text);
		this.height = font.lineHeight;
	}
	
	@Override
	protected void render(Graphics gfx, MousePos pos)
	{
		gfx.drawString(font, text, 0, 0, FastColor.ARGB32.colorFromFloat(alphaValue, red, green, blue), shadow);
	}
}