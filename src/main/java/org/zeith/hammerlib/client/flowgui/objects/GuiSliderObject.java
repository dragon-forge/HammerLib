package org.zeith.hammerlib.client.flowgui.objects;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.client.flowgui.*;
import org.zeith.hammerlib.util.math.Point;
import org.zeith.hammerlib.util.mcf.Resources;

import java.util.function.DoubleConsumer;

/**
 * Slider adapted from NeoForge's {@code net.neoforged.neoforge.client.gui.widget.ExtendedSlider} into {@link GuiObject}.
 */
public class GuiSliderObject
		extends GuiObject
{
	private static final ResourceLocation SLIDER_SPRITE = Resources.location("widget/slider");
	private static final ResourceLocation HIGHLIGHTED_SPRITE = Resources.location("widget/slider_highlighted");
	private static final ResourceLocation HANDLE_SPRITE = Resources.location("widget/slider_handle");
	private static final ResourceLocation HANDLE_HIGHLIGHTED_SPRITE = Resources.location("widget/slider_handle_highlighted");
	
	public int handleSize = 8;
	
	protected double minValue, maxValue;
	protected double stepSize;
	protected double value;
	
	private boolean dragging, hovered;
	
	public @Nullable DoubleConsumer onValueChange;
	
	public GuiSliderObject(String name)
	{
		super(name);
		size(16, 72);
		minValue = 0D;
		maxValue = 1D;
	}
	
	public double getValue()
	{
		return value * (maxValue - minValue) + minValue;
	}
	
	public int getValueInt()
	{
		return (int) Math.round(getValue());
	}
	
	public void setValue(double val)
	{
		setFractionalValue((val - this.minValue) / (this.maxValue - this.minValue));
	}
	
	public void setFractionalValue(double fractionalValue)
	{
		double old = this.value;
		this.value = snapToNearest(fractionalValue);
		
		if(!Mth.equal(old, this.value))
		{
			var cb = onValueChange;
			if(cb != null) cb.accept(getValue());
		}
	}
	
	public double getFraction()
	{
		return value;
	}
	
	private double snapToNearest(double val)
	{
		val = Mth.clamp(val, 0D, 1D);
		
		if(stepSize <= 0D || minValue == maxValue) return val;
		
		double actual = Mth.lerp(val, this.minValue, this.maxValue);
		actual = stepSize * Math.round(actual / stepSize);
		return Mth.map(Mth.clamp(actual, this.minValue, this.maxValue), this.minValue, this.maxValue, 0D, 1D);
	}
	
	private void setValueFromMouse(double relY)
	{
		int travel = (int) height - handleSize;
		if(travel <= 0) return;
		
		setFractionalValue((relY - handleSize * 0.5D) / travel);
	}
	
	@Override
	protected boolean onMouseClicked(Point globalMousePos, MousePos pos, int button, boolean fake)
	{
		if(!pos.isMouseWithin(this) || fake) return false;
		
		dragging = true;
		setValueFromMouse(pos.relY());
		return true;
	}
	
	@Override
	protected boolean onMouseDragged(Point globalMousePos, MousePos pos, int button, MousePos dragPos)
	{
		if(!dragging) return false;
		
		setValueFromMouse(pos.relY());
		return true;
	}
	
	@Override
	protected boolean onMouseReleased(Point globalMousePos, MousePos pos, int button)
	{
		dragging = false;
		return false;
	}
	
	@Override
	protected void render(Graphics gfx, MousePos pos)
	{
		hovered = pos.isMouseWithin(this);
		
		var gg = gfx.gfx();
		int w = (int) width, h = (int) height;
		
		gg.blitSprite(hovered || dragging ? HIGHLIGHTED_SPRITE : SLIDER_SPRITE, 0, 0, w, h);
		
		int travel = Math.max(0, h - handleSize);
		gg.blitSprite(hovered || dragging ? HANDLE_HIGHLIGHTED_SPRITE : HANDLE_SPRITE, 0, (int) (value * travel), w, handleSize);
	}
}