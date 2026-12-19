package org.zeith.hammerlib.client.flowgui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.zeith.hammerlib.client.flowgui.objects.*;
import org.zeith.hammerlib.client.flowgui.util.Tooltip;
import org.zeith.hammerlib.util.java.Cast;

import java.util.*;
import java.util.function.Supplier;

public class GuiObjectBuilder
{
	private final String name;
	private final Set<String> tags = new HashSet<>();
	
	public GuiObjectBuilder(String name)
	{
		this.name = name;
	}
	
	public static GuiObjectBuilder named(String name)
	{
		return new GuiObjectBuilder(name);
	}
	
	public GuiObjectBuilder tags(String... tags)
	{
		this.tags.addAll(Arrays.asList(tags));
		return this;
	}
	
	protected <T extends GuiObject> T decorateObject(T in)
	{
		in.tags.addAll(tags);
		return in;
	}
	
	public GuiObject empty()
	{
		return decorateObject(new GuiObject(name));
	}
	
	public GuiSlotLinkObject slot(Slot slot)
	{
		return decorateObject(new GuiSlotLinkObject(name).bindToSlot(slot));
	}
	
	public GuiColorRectObject rect(
			int color,
			float width, float height
	)
	{
		GuiColorRectObject rect = new GuiColorRectObject(name);
		rect.setColor(color);
		rect.size(width, height);
		return decorateObject(rect);
	}
	
	public GuiImageObject fullImage(
			ResourceLocation tex,
			float width, float height
	)
	{
		return image(tex, 0, 0, width, height, width, height);
	}
	
	public GuiImageObject image(
			ResourceLocation tex,
			float uOffset, float vOffset,
			float width, float height,
			float txWidth, float txHeight)
	{
		return decorateObject(new GuiImageObject(name, Cast.constant(tex), uOffset, vOffset, width, height, txWidth, txHeight));
	}
	
	public GuiImageObject image(
			ResourceLocation tex,
			float uOffset, float vOffset,
			float width, float height)
	{
		return image(tex, uOffset, vOffset, width, height, 256, 256);
	}
	
	
	public GuiImageObject fullImage(
			Supplier<ResourceLocation> tex,
			float width, float height
	)
	{
		return image(tex, 0, 0, width, height, width, height);
	}
	
	public GuiImageObject image(
			Supplier<ResourceLocation> tex,
			float uOffset, float vOffset,
			float width, float height,
			float txWidth, float txHeight)
	{
		return decorateObject(new GuiImageObject(name, tex, uOffset, vOffset, width, height, txWidth, txHeight));
	}
	
	public GuiImageObject image(
			Supplier<ResourceLocation> tex,
			float uOffset, float vOffset,
			float width, float height)
	{
		return image(tex, uOffset, vOffset, width, height, 256, 256);
	}
	
	public GuiImageObject image(
			ResourceLocation tex,
			float uOffset, float vOffset,
			int width, int height,
			int txWidth, int txHeight)
	{
		return decorateObject(new GuiImageObject(name, Cast.constant(tex), uOffset, vOffset, width, height, txWidth, txHeight));
	}
	
	public GuiImageObject image(
			ResourceLocation tex,
			float uOffset, float vOffset,
			int width, int height)
	{
		return image(tex, uOffset, vOffset, width, height, 256, 256);
	}
	
	public GuiTextObject text(Font font, FormattedCharSequence text, int color, boolean shadow)
	{
		return decorateObject(new GuiTextObject(name, font, text, color, shadow));
	}
	
	public GuiTextObject text(Component text, int color, boolean shadow)
	{
		return text(Minecraft.getInstance().font, text.getVisualOrderText(), color, shadow);
	}
	
	public GuiTextObject text(Component text)
	{
		return text(text, 0xFFFFFFFF, true);
	}
	
	public GuiTextWrappedObject wrappedText(Font font, FormattedText text, int color, boolean shadow)
	{
		return decorateObject(new GuiTextWrappedObject(name, font, text, color, shadow));
	}
	
	public GuiTextWrappedObject wrappedText(FormattedText text, int color, boolean shadow)
	{
		return wrappedText(Minecraft.getInstance().font, text, color, shadow);
	}
	
	public GuiTextWrappedObject wrappedText(FormattedText text)
	{
		return wrappedText(text, 0xFFFFFFFF, true);
	}
	
	public GuiButtonObject.GuiButtonObjectBuilder button()
	{
		return GuiButtonObject.builder(name).tags(tags);
	}
	
	public GuiSpriteButtonObject.SpriteButtonBuilder spriteButton()
	{
		return GuiSpriteButtonObject.of(name).tags(tags);
	}
	
	public GuiEditBoxObject.EditBoxBuilder editBox()
	{
		return GuiEditBoxObject.builder(name).tags(tags);
	}
	
	public GuiItemObject item(Supplier<ItemStack> stack)
	{
		return decorateObject(new GuiItemObject(name, stack));
	}
	
	public GuiTooltipObject tooltip(Tooltip tooltip)
	{
		return decorateObject(new GuiTooltipObject(name).tooltip(tooltip));
	}
}