package org.zeith.hammerlib.client.flowgui.selector;

import org.zeith.hammerlib.client.flowgui.GuiObject;

import java.util.*;
import java.util.function.Predicate;

public class GuiSelector
		implements Predicate<GuiObject>
{
	protected final String string;
	protected final List<ParsedSelector> variants;
	
	public GuiSelector(String string, List<ParsedSelector> variants)
	{
		this.string = string;
		this.variants = variants;
	}
	
	public static GuiSelector parse(String selector)
	{
		return new SelectorParser(selector).parse();
	}
	
	@Override
	public boolean test(GuiObject obj)
	{
		return variants.stream().anyMatch(p -> p.test(obj));
	}
	
	@Override
	public String toString()
	{
		return "GuiSelector{" +
				"string='" + string + '\'' +
				", variants=" + variants +
				'}';
	}
	
	@Override
	public boolean equals(Object o)
	{
		if(!(o instanceof GuiSelector that)) return false;
		return Objects.equals(string, that.string);
	}
	
	@Override
	public int hashCode()
	{
		return Objects.hashCode(string);
	}
}