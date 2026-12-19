package org.zeith.hammerlib.client.flowgui.objects;

import lombok.Getter;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.*;
import org.zeith.hammerlib.client.flowgui.*;
import org.zeith.hammerlib.util.colors.ColorHelper;

import java.util.List;

public class GuiTextWrappedObject
		extends GuiObject
{
	protected @Getter Font font;
	protected @Getter FormattedText text;
	protected @Getter List<FormattedCharSequence> lines = List.of();
	public float red, green, blue;
	public boolean shadow;
	public int lineGap = 1;
	public boolean centered = false;
	
	public GuiTextWrappedObject(String name, Font font, FormattedText text, int color, boolean shadow)
	{
		super(name);
		this.font = font;
		this.shadow = shadow;
		this.text = text;
		setColor(color);
		updateDimensions();
	}
	
	public GuiTextWrappedObject setColor(int color)
	{
		this.red = ColorHelper.getRed(color);
		this.green = ColorHelper.getGreen(color);
		this.blue = ColorHelper.getBlue(color);
		return this;
	}
	
	public GuiTextWrappedObject setShadow(boolean shadow)
	{
		this.shadow = shadow;
		return this;
	}
	
	public GuiTextWrappedObject setFont(Font font)
	{
		this.font = font;
		updateDimensions();
		return this;
	}
	
	public GuiTextWrappedObject setText(FormattedText text)
	{
		this.text = text;
		updateDimensions();
		return this;
	}
	
	public void updateDimensions()
	{
		this.lines = font.split(text, (int) this.width);
		this.height = (font.lineHeight + lineGap) * lines.size();
	}
	
	@Override
	protected void render(Graphics gfx, MousePos pos)
	{
		for(int i = 0, len = lines.size(); i < len; i++)
		{
			var ln = lines.get(i);
			int x = centered ? (int) ((width - font.width(ln)) / 2) : 0;
			gfx.drawString(font, ln, x, (font.lineHeight + lineGap) * i, FastColor.ARGB32.colorFromFloat(alphaValue, red, green, blue), shadow);
		}
	}
}