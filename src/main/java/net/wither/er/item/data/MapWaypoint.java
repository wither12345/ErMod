package net.wither.er.item.data;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;

public record MapWaypoint(boolean isStatue, BlockPos pos) {

	public CompoundTag save() {
		CompoundTag tag = NbtUtils.writeBlockPos(pos);
		tag.putBoolean("isStatue", isStatue);
		return tag;
	}

	public static MapWaypoint load(CompoundTag tag) {
		return new MapWaypoint(tag.getBoolean("isStatue"), NbtUtils.readBlockPos(tag));
	}
}