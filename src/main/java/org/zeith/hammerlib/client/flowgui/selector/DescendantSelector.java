package org.zeith.hammerlib.client.flowgui.selector;

import org.zeith.hammerlib.client.flowgui.GuiObject;

import java.util.function.Predicate;

public record DescendantSelector(Predicate<GuiObject> selector, boolean recursive)
		implements Predicate<GuiObject>
{
	@Override
	public boolean test(GuiObject obj)
	{
		for(GuiObject child : obj.getChildren())
			if(selector.test(child) || (recursive && test(child)))
				return true;
		return false;
	}
	
	public static DescendantSelector parse(SelectorParser parser)
	{
		parser.expect('(');
		
		parser.skipWhitespace();
		
		boolean directChild = false;
		
		if(!parser.isEnd() && parser.peek() == '>')
		{
			parser.step(1);
			directChild = true;
			parser.skipWhitespace();
		}
		
		var subSelector = parser.parseSelectorArgument();
		
		parser.expect(')');
		
		return new DescendantSelector(subSelector, !directChild);
	}
}