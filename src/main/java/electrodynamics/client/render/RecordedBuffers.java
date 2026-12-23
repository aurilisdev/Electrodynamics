package electrodynamics.client.render;

import java.util.LinkedHashMap;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import voltaic.client.render.GeometryBufferSource;

/**
 * A {@link GeometryBufferSource} that records vertices per render type instead
 * of drawing them, to be replayed through
 * {@link SubmitNodeCollector#submitCustomGeometry}. It replaces the removed
 * MultiBufferSource/BufferSource flow for renderers that still build geometry
 * through the pose-applying RenderingUtils helpers.
 *
 * Adapted from the recording mechanism in Voltaic's
 * voltaic.client.render.AbstractTileRenderer. The key difference: the
 * RecordingUtils write pre-transformed values through the pose-aware
 * VertexConsumer overloads (addVertex(Matrix4fc, ...),
 * setNormal(PoseStack.Pose, ...)), so replay writes what was recorded verbatim
 * and the submitted pose is only used for node placement, never re-applied to
 * vertices. Light and overlay coordinates ride along in UV2/UV1 because
 * VertexConsumer#setLight/#setOverlay pack into those slots by default.
 */
public class RecordedBuffers implements GeometryBufferSource {

    // 26.3: STRIDE widened for UV3 (slots 15-16); slot 17 reserved to keep the
    // stride even.
    private static final int STRIDE = 18;
    @SuppressWarnings("unused")
    private static final int OFF_X = 0, OFF_NX = 3, OFF_COLOR = 6, OFF_UV0 = 7, OFF_UV1 = 9, OFF_UV2 = 11,
	    OFF_FLAGS = 13, OFF_WIDTH = 14, OFF_UV3 = 15;
    private static final int FLAG_COLOR = 1, FLAG_UV0 = 2, FLAG_UV1 = 4, FLAG_UV2 = 8, FLAG_NORMAL = 16,
	    FLAG_WIDTH = 32, FLAG_UV3 = 64;

    private final Map<RenderType, RecordedGeometry> geometries = new LinkedHashMap<>();

    @Override
    public VertexConsumer getBuffer(RenderType type) {
	return new RecordingVertexConsumer(geometries.computeIfAbsent(type, RecordedGeometry::new));
    }

    /**
     * Submits every recorded geometry through the collector; call while the
     * intended pose is on the stack.
     */
    public void submit(SubmitNodeCollector collector, PoseStack poseStack) {
	for (RecordedGeometry geometry : geometries.values()) {
	    if (geometry.count == 0)
		continue;
	    collector.submitCustomGeometry(poseStack, geometry.type, (last, out) -> geometry.replay(out));
	}
    }

    private static final class RecordedGeometry {
	final RenderType type;
	float[] data = new float[STRIDE * 64];
	int count;

	RecordedGeometry(RenderType type) {
	    this.type = type;
	}

	void ensureCapacity(int vertices) {
	    if (vertices * STRIDE > data.length) {
		float[] grown = new float[data.length * 2];
		System.arraycopy(data, 0, grown, 0, data.length);
		data = grown;
	    }
	}

	int startVertex() {
	    ensureCapacity(count + 1);
	    return count++ * STRIDE;
	}

	void replay(VertexConsumer out) {
	    for (int i = 0; i < count; i++) {
		int base = i * STRIDE;
		float[] data = this.data;
		int flags = (int) data[base + OFF_FLAGS];
		out.addVertex(data[base], data[base + 1], data[base + 2]);
		if ((flags & FLAG_COLOR) != 0) {
		    // Packed ARGB values such as white are NaNs as floats; preserve their payload.
		    out.setColor(Float.floatToRawIntBits(data[base + OFF_COLOR]));
		}
		if ((flags & FLAG_UV0) != 0) {
		    out.setUv(data[base + OFF_UV0], data[base + OFF_UV0 + 1]);
		}
		if ((flags & FLAG_UV1) != 0) {
		    out.setUv1((int) data[base + OFF_UV1], (int) data[base + OFF_UV1 + 1]);
		}
		if ((flags & FLAG_UV2) != 0) {
		    out.setUv2((int) data[base + OFF_UV2], (int) data[base + OFF_UV2 + 1]);
		}
		if ((flags & FLAG_UV3) != 0) {
		    out.setUv3(data[base + OFF_UV3], data[base + OFF_UV3 + 1]);
		}
		if ((flags & FLAG_NORMAL) != 0) {
		    out.setNormal(data[base + OFF_NX], data[base + OFF_NX + 1], data[base + OFF_NX + 2]);
		}
		if ((flags & FLAG_WIDTH) != 0) {
		    out.setLineWidth(data[base + OFF_WIDTH]);
		}
	    }
	}
    }

    private static final class RecordingVertexConsumer implements VertexConsumer {
	private final RecordedGeometry geometry;
	private int base = -1;

	RecordingVertexConsumer(RecordedGeometry geometry) {
	    this.geometry = geometry;
	}

	@Override
	public VertexConsumer addVertex(float x, float y, float z) {
	    base = geometry.startVertex();
	    float[] data = geometry.data;
	    data[base] = x;
	    data[base + 1] = y;
	    data[base + 2] = z;
	    data[base + OFF_FLAGS] = 0;
	    return this;
	}

	@Override
	public VertexConsumer setColor(int r, int g, int b, int a) {
	    return setColor((a << 24) | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF));
	}

	@Override
	public VertexConsumer setColor(int color) {
	    if (base >= 0) {
		geometry.data[base + OFF_COLOR] = Float.intBitsToFloat(color);
		geometry.data[base + OFF_FLAGS] = (int) geometry.data[base + OFF_FLAGS] | FLAG_COLOR;
	    }
	    return this;
	}

	@Override
	public VertexConsumer setUv(float u, float v) {
	    if (base >= 0) {
		geometry.data[base + OFF_UV0] = u;
		geometry.data[base + OFF_UV0 + 1] = v;
		geometry.data[base + OFF_FLAGS] = (int) geometry.data[base + OFF_FLAGS] | FLAG_UV0;
	    }
	    return this;
	}

	@Override
	public VertexConsumer setUv1(int u, int v) {
	    if (base >= 0) {
		geometry.data[base + OFF_UV1] = u;
		geometry.data[base + OFF_UV1 + 1] = v;
		geometry.data[base + OFF_FLAGS] = (int) geometry.data[base + OFF_FLAGS] | FLAG_UV1;
	    }
	    return this;
	}

	@Override
	public VertexConsumer setUv2(int u, int v) {
	    if (base >= 0) {
		geometry.data[base + OFF_UV2] = u;
		geometry.data[base + OFF_UV2 + 1] = v;
		geometry.data[base + OFF_FLAGS] = (int) geometry.data[base + OFF_FLAGS] | FLAG_UV2;
	    }
	    return this;
	}

	@Override
	public VertexConsumer setUv3(float u, float v) {
	    if (base >= 0) {
		geometry.data[base + OFF_UV3] = u;
		geometry.data[base + OFF_UV3 + 1] = v;
		geometry.data[base + OFF_FLAGS] = (int) geometry.data[base + OFF_FLAGS] | FLAG_UV3;
	    }
	    return this;
	}

	@Override
	public VertexConsumer setNormal(float x, float y, float z) {
	    if (base >= 0) {
		float[] data = geometry.data;
		data[base + OFF_NX] = x;
		data[base + OFF_NX + 1] = y;
		data[base + OFF_NX + 2] = z;
		data[base + OFF_FLAGS] = (int) data[base + OFF_FLAGS] | FLAG_NORMAL;
	    }
	    return this;
	}

	@Override
	public VertexConsumer setLineWidth(float width) {
	    if (base >= 0) {
		geometry.data[base + OFF_WIDTH] = width;
		geometry.data[base + OFF_FLAGS] = (int) geometry.data[base + OFF_FLAGS] | FLAG_WIDTH;
	    }
	    return this;
	}
    }
}