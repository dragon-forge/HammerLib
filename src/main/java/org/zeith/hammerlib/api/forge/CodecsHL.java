package org.zeith.hammerlib.api.forge;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.level.ChunkPos;
import org.zeith.hammerlib.api.io.serializers.codec.CodecSerializer;

import java.util.Locale;

public class CodecsHL
{
	public static final Codec<Integer> HEX_INT_CODEC = Codec.string(1, 8).xmap(
			str -> Integer.parseUnsignedInt(str, 16),
			i -> Integer.toUnsignedString(i, 16).toUpperCase(Locale.ROOT)
	);
	
	@CodecSerializer(GlobalPos.class)
	public static final Codec<GlobalPos> GLOBAL_POS_CODEC = GlobalPos.CODEC;
	
	@CodecSerializer(ChunkPos.class)
	public static final Codec<ChunkPos> CHUNK_POS_CODEC = RecordCodecBuilder.create(inst ->
			inst.group(
					Codec.INT.fieldOf("x").forGetter(c -> c.x),
					Codec.INT.fieldOf("z").forGetter(c -> c.z)
			).apply(inst, ChunkPos::new)
	);
}