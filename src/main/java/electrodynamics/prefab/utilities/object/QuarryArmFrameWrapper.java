package electrodynamics.prefab.utilities.object;

import org.jspecify.annotations.Nullable;

import voltaic.prefab.utilities.object.Location;

public record QuarryArmFrameWrapper(@Nullable Location frame, int deltaX, int deltaZ, float degrees) {

}
