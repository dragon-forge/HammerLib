package org.zeith.hammerlib.client.flowgui.selector;

import org.zeith.hammerlib.client.flowgui.GuiObject;

import java.util.function.Predicate;

public enum ChildFilter
		implements Predicate<GuiObject>
{
	FIRST_CHILD
			{
				@Override
				public boolean test(GuiObject obj)
				{
					GuiObject parent = obj.getParent();
					return parent != null &&
							!parent.getChildren().isEmpty() &&
							parent.getChildren().getFirst() == obj;
				}
			},
	LAST_CHILD
			{
				@Override
				public boolean test(GuiObject obj)
				{
					GuiObject parent = obj.getParent();
					return parent != null &&
							!parent.getChildren().isEmpty() &&
							parent.getChildren().getLast() == obj;
				}
			};
	
	@Override
	public abstract boolean test(GuiObject guiObject);
}
