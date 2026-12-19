package org.zeith.hammerlib.client.flowgui.objects.base;

import org.zeith.hammerlib.client.flowgui.GuiObject;

import java.util.*;

public abstract class BaseObjectBuilder<B extends BaseObjectBuilder<B>>
{
	protected final Set<String> tags = new HashSet<>();
	
	protected abstract B self();
	
	public B tag(String tag)
	{
		tags.add(tag);
		return self();
	}
	
	public B tags(Collection<String> tags)
	{
		this.tags.addAll(tags);
		return self();
	}
	
	public B clearTags()
	{
		tags.clear();
		return self();
	}
	
	protected <T extends GuiObject> T decorateBase(T obj)
	{
		obj.tags.addAll(tags);
		return obj;
	}
}