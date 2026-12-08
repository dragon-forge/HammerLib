package org.zeith.hammerlib.client.flowgui.readers;

import org.zeith.hammerlib.abstractions.props.KeyMap;
import org.zeith.hammerlib.annotations.ide.*;
import org.zeith.hammerlib.api.data.IDataNode;
import org.zeith.hammerlib.client.flowgui.objects.GuiColorRectObject;
import org.zeith.hammerlib.client.flowgui.reader.*;
import org.zeith.hammerlib.proxy.HLConstants;

import java.util.concurrent.atomic.AtomicReference;

import static org.zeith.hammerlib.client.flowgui.reader.ComDrivers.driveColor;

@Namespace(HLConstants.MOD_ID)
@FlowguiReader("rect")
public class FlowguiRectReader
		extends GuiReader<GuiColorRectObject>
{
	@AllowJS
	@AllowedValues(AllowedValues.HEX_COLOR)
	public static final @Default("#FFFFFF") String KEY_TINT = "color";
	
	@Override
	protected GuiColorRectObject readObject(KeyMap map, String name, IDataNode node)
	{
		AtomicReference<GuiColorRectObject> self = new AtomicReference<>();
		var ctx = getDriverContext(map, node, self);
		
		var image = new GuiColorRectObject(name);
		self.set(image);
		
		driveColor(ctx, KEY_TINT, 0xFFFFFFFF, false, image::setColor);
		
		return image;
	}
}