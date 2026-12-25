package org.zeith.hammerlib.api.forge;

import com.google.gson.*;
import com.mojang.serialization.*;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.*;
import it.unimi.dsi.fastutil.longs.*;
import net.minecraft.network.*;
import net.minecraft.network.codec.*;
import net.minecraft.resources.RegistryOps;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;

/**
 * This is a realm of non-efficient codecs. Use carefully.
 */
public class StreamCodecs
{
	private static final Gson GSON = new Gson();
	
	public static final StreamCodec<ByteBuf, BlockState> BLOCK_STATE = ByteBufCodecs.idMapper(Block.BLOCK_STATE_REGISTRY);
	
	public static final StreamCodec<ByteBuf, Matrix4f> MATRIX_4F = StreamCodec.of((buf, val) ->
			{
				float[] tmp = new float[16];
				val.get(tmp);
				for(int i = 0; i < 16; i++)
					buf.writeFloat(tmp[i]);
			}, (buf) ->
			{
				float[] tmp = new float[16];
				for(int i = 0; i < 16; i++) tmp[i] = buf.readFloat();
				return new Matrix4f().set(tmp);
			}
	);
	
	public static final StreamCodec<FriendlyByteBuf, Long2ByteOpenHashMap> LONG2BYTE_OPEN_HASH_MAP = StreamCodec.of((pBuffer, pValue) ->
			{
				pBuffer.writeVarInt(pValue.size());
				for(Long2ByteMap.Entry e : pValue.long2ByteEntrySet())
				{
					pBuffer.writeLong(e.getLongKey());
					pBuffer.writeByte(e.getByteValue());
				}
			}, pBuffer ->
			{
				int entries = pBuffer.readVarInt();
				Long2ByteOpenHashMap map = new Long2ByteOpenHashMap(entries);
				for(int i = 0; i < entries; i++)
				{
					long key = pBuffer.readLong();
					byte value = pBuffer.readByte();
					map.put(key, value);
				}
				return map;
			}
	);
	
	public static <T> StreamCodec<RegistryFriendlyByteBuf, T> createRegistryAwareStreamCodec(Codec<T> codec)
	{
		return StreamCodec.of(
				(buf, t) ->
				{
					var res = codec.encodeStart(RegistryOps.create(JsonOps.INSTANCE, buf.registryAccess()), t);
					buf.writeUtf(GSON.toJson(res.getOrThrow(comp -> new EncoderException("Failed to encode: " + comp + " " + t))));
				},
				(buf) ->
				{
					JsonElement jsonelement = GsonHelper.fromJson(GSON, buf.readUtf(), JsonElement.class);
					DataResult<T> dataresult = codec.parse(RegistryOps.create(JsonOps.INSTANCE, buf.registryAccess()), jsonelement);
					return dataresult.getOrThrow(comp -> new DecoderException("Failed to decode json: " + comp));
				}
		);
	}
}