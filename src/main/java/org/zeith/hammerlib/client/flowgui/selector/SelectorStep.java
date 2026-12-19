package org.zeith.hammerlib.client.flowgui.selector;

import org.zeith.hammerlib.client.flowgui.GuiObject;

import java.util.*;
import java.util.function.Predicate;

public record SelectorStep(
		Set<String> ids,
		Set<String> tags,
		List<Predicate<GuiObject>> extra,
		char relation
)
		implements Predicate<GuiObject>
{
	@Override
	public boolean test(GuiObject obj)
	{
		for(String id : ids)
			if(!id.equals(obj.getName()))
				return false;
		
		if(!obj.hasAllTags(tags))
			return false;
		
		for(var sub : extra)
			if(!sub.test(obj))
				return false;
		
		return true;
	}
	
	@Override
	public String toString()
	{
		return "Step[" +
				"ids=" + ids +
				", tags=" + tags +
				", extra=" + extra +
				", relation='" + relation +
				"']";
	}
}