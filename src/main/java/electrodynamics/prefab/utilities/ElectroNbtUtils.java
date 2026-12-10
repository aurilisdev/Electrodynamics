package electrodynamics.prefab.utilities;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.Tag;

/**
 * 1.21.5 deleted {@code NbtUtils.writeBlockPos} /
 * {@code NbtUtils.readBlockPos}. The vanilla replacement,
 * {@code BlockPos.CODEC} reached through {@code CompoundTag#store} /
 * {@code CompoundTag#read}, encodes a position as an int <em>list</em>, which
 * is not what older saves contain.
 * <p>
 * These helpers keep the historical encoding - a three element
 * {@code IntArrayTag} of x, y and z - so block entities written by earlier
 * versions of Electrodynamics keep loading unchanged. Prefer them over
 * {@code BlockPos.CODEC} whenever an existing on-disk format has to survive an
 * upgrade.
 */
public final class ElectroNbtUtils {

    private ElectroNbtUtils() {
    }

    public static Tag writeBlockPos(BlockPos pos) {
	return new IntArrayTag(new int[] { pos.getX(), pos.getY(), pos.getZ() });
    }

    public static Optional<BlockPos> readBlockPos(CompoundTag tag, String key) {
	int[] data = tag.getIntArray(key).orElse(null);
	return data != null && data.length == 3 ? Optional.of(new BlockPos(data[0], data[1], data[2]))
		: Optional.empty();
    }

}