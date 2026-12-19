package org.zeith.hammerlib.client.flowgui.selector;

import org.zeith.hammerlib.client.flowgui.GuiObject;

import java.util.List;
import java.util.function.Predicate;

public record ParsedSelector(List<SelectorStep> steps)
		implements Predicate<GuiObject>
{
	@Override
	public boolean test(GuiObject obj)
	{
		return matches(obj, steps.size() - 1);
	}
	
	private boolean matches(GuiObject obj, int index)
	{
		if(obj == null || !steps.get(index).test(obj))
			return false;
		
		if(index == 0)
			return true;
		
		char relation = steps.get(index).relation();
		
		if(relation == '>')
			return matches(obj.getParent(), index - 1);
		
		for(GuiObject parent = obj.getParent(); parent != null; parent = parent.getParent())
			if(matches(parent, index - 1))
				return true;
		
		return false;
	}
}