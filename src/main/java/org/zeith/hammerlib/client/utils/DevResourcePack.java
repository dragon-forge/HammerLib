package org.zeith.hammerlib.client.utils;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.*;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.fml.loading.FMLPaths;
import org.jetbrains.annotations.NotNull;
import org.zeith.hammerlib.util.mcf.ModHelper;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.function.Function;

@Getter
@Slf4j
public class DevResourcePack
		extends PathPackResources
{
	protected final Path source;
	protected final String sourceSet;
	
	public DevResourcePack(PackLocationInfo info, String sourceSet, Path source)
	{
		super(info, source);
		this.sourceSet = sourceSet;
		this.source = source;
	}
	
	public static @NotNull List<DevResourcePack> create()
	{
		var resources = findResourceDirs();
		if(resources.isEmpty()) return List.of();
		
		Function<String, PackLocationInfo> info = (n) -> new PackLocationInfo(
				"dev_" + n,
				Component.literal("Dev (Src Set '" + n + "')"),
				PackSource.DEFAULT,
				Optional.empty()
		);
		
		return resources.entrySet().stream().map(e -> new DevResourcePack(info.apply(e.getKey()), e.getKey(), e.getValue())).toList();
	}
	
	@NotNull
	public static Map<String, Path> findResourceDirs()
	{
		if(!ModHelper.inDev()) return Map.of();
		
		var pth = FMLPaths.GAMEDIR.get();
		if(pth == null) pth = Path.of(".").toAbsolutePath();
		while(true)
		{
			pth = pth.getParent();
			if(pth == null) break;
			var src = pth.resolve("src");
			
			var main = src.resolve("main");
			if(Files.isDirectory(main) && Files.isDirectory(main.resolve("java")) && Files.isDirectory(main.resolve("resources")))
			{
				Map<String, Path> paths = new LinkedHashMap<>();
				
				try(var s = Files.list(src).filter(Files::isDirectory))
				{
					var itr = s.iterator();
					while(itr.hasNext())
					{
						var it = itr.next();
						var sourceSet = it.getFileName().toString();
						if(sourceSet.toLowerCase(Locale.ROOT).contains("test")) continue;
						var res = it.resolve("resources");
						if(Files.isDirectory(res)) paths.put(sourceSet, res);
					}
				} catch(IOException e)
				{
					log.warn("Failed to list resources directory: {}", src, e);
				}
				
				return paths;
			}
		}
		
		return Map.of();
	}
}