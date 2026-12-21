package electrodynamics.client.render;

import org.joml.Matrix4fc;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.network.chat.Component;
import voltaic.client.render.GeometryBufferSource;

/**
 * MC 26.2 removed {@code Font#drawInBatch} together with the NeoForge extension that
 * provided the Component/Matrix4f/MultiBufferSource overload. World-space text is now
 * prepared as a {@link Font.PreparedText} and walked with a {@link Font.GlyphVisitor},
 * submitting each renderable through a vertex consumer taken from its own display-mode
 * render type - the same shape vanilla's {@code NameTagFeatureRenderer} uses.
 */
public final class ElectroWorldText {

    private ElectroWorldText() {
    }

    /**
     * Draws {@code text} at {@code x}, {@code y}, transforming vertices by {@code pose}.
     * Vertices are recorded into {@code bufferSource} per render type, so the output
     * follows whatever recorded-geometry pipeline owns the source.
     */
    public static void drawInBatch(Font font, Component text, float x, float y, int color, Matrix4fc pose,
	    GeometryBufferSource bufferSource, int packedLight) {
	font.prepareText(text.getVisualOrderText(), x, y, color, false, false, 0)
		.visit(new Font.GlyphVisitor() {

		    @Override
		    public void acceptRenderable(TextRenderable renderable) {
			VertexConsumer consumer = bufferSource
				.getBuffer(renderable.renderType(Font.DisplayMode.NORMAL, false));
			renderable.render(pose, consumer, packedLight, false);
		    }
		});
    }
}