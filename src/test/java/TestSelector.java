import org.zeith.hammerlib.client.flowgui.GuiObject;

public class TestSelector
{
	public static void main(String[] args)
	{
		var root = GuiObject.root();
		
		root.add(
				GuiObject.create("test").tags("ctr").empty()
				         .addChild(
								 GuiObject.create("testChild").tags("slot").empty()
						 )
		);
		root.add(
				GuiObject.create("test2").tags("ctr").empty()
				         .addChild(
								 GuiObject.create("testChild").tags("slot").empty()
						 )
		);
		root.add(
				GuiObject.create("test3").tags("ctr").empty()
				         .addChild(
								 GuiObject.create("testChild").tags("slot2").empty()
						 )
		);
		
		System.out.println(root);
		System.out.println("Select result:");
		root.select(".ctr:has(.slot)").forEach(System.out::println);
	}
}