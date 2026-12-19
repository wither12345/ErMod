package net.wither.er.item.data;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;

public record MapWaypoint(boolean isStatue, BlockPos pos) {

	public CompoundTag save() {
		CompoundTag tag = new CompoundTag();
		tag.put("pos", NbtUtils.writeBlockPos(pos));
		tag.putBoolean("isStatue", isStatue);
		return tag;
	}

	public static MapWaypoint load(CompoundTag tag) {
		return new MapWaypoint(tag.getBoolean("isStatue"), NbtUtils.readBlockPos(tag, "pos").orElse(BlockPos.ZERO));
	}
}