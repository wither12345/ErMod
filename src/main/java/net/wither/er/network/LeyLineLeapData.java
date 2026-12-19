package net.wither.er.network;

import io.netty.buffer.ByteBuf;
import net.mcreator.er.init.ErModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record LeyLineLeapData(BlockPos pos) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<LeyLineLeapData> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("er", "ley_line_leap"));
	public static final StreamCodec<ByteBuf, LeyLineLeapData> STREAM_CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, LeyLineLeapData::pos, LeyLineLeapData::new);

	public LeyLineLeapData(int x, int y, int z) {
		this(new BlockPos(x, y, z));
	}

	@Override
	public CustomPacketPayload.@NotNull Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(final LeyLineLeapData data, final IPayloadContext context) {
		Player player = context.player();
		Level world = player.level();
		context.enqueueWork(() -> {
			BlockPos pos = data.pos();
			if (world.getBlockState(pos).getBlock() == ErModBlocks.STATUEOF_THE_SEVEN_CORE.get()
					|| world.getBlockState(pos).getBlock() == ErModBlocks.TELEPORT_WAYPOINT.get()) {
				player.teleportTo(pos.getX() - 1, pos.getY() - 1, pos.getZ() - 1);
			}
		});
	}
}