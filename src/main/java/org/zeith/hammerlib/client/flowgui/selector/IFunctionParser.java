package org.zeith.hammerlib.client.flowgui.selector;

import org.zeith.hammerlib.client.flowgui.GuiObject;

import java.util.function.Predicate;

public interface IFunctionParser
{
	Predicate<GuiObject> parse(SelectorParser parser);
}