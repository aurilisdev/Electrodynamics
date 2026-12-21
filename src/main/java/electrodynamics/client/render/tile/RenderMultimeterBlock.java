package electrodynamics.client.render.tile;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;

import electrodynamics.client.render.ElectroWorldText;
import electrodynamics.common.tile.electricitygrid.TileMultimeterBlock;
import electrodynamics.prefab.utilities.ElectroTextUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import voltaic.client.render.GeometryBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import voltaic.api.electricity.formatting.ChatFormatter;
import voltaic.api.electricity.formatting.DisplayUnits;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.prefab.utilities.math.Color;
import voltaic.prefab.utilities.math.MathUtils;

public class RenderMultimeterBlock extends AbstractTileRenderer<TileMultimeterBlock> {

    public static final Direction[] DIRS_TO_CHECK = { Direction.NORTH, Direction.SOUTH, Direction.EAST,
	    Direction.WEST };

    public RenderMultimeterBlock(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileMultimeterBlock multimeter, float partialTicks, PoseStack stack, GeometryBufferSource buffer,
	    int combinedLight, int combinedOverlay, Vec3 cameraPos) {

	for (Direction dir : DIRS_TO_CHECK) {

	    if (dir == multimeter.getFacing()) {
		continue;
	    }

	    /* TRANSFER */

	    Font font = Minecraft.getInstance().font;

	    stack.pushPose();

	    stack.translate(0.5 + dir.getStepX() / 1.999, 0.85 + dir.getStepY() / 2.0, 0.5 + dir.getStepZ() / 1.999);

	    rotateMatrix(stack, dir);

	    Component transfer = ElectroTextUtils.gui("multimeterblock.transfer",
		    ChatFormatter.getDisplayShort(multimeter.joules.getValue() * 20.0, DisplayUnits.WATT, 2));

	    float scale = 0.0215f / (font.width(transfer) / 32f);

	    stack.scale(-scale, -scale, -scale);

	    Matrix4f matrix4f = stack.last().pose();

	    float textX = -font.width(transfer) / 2.0f;

	    ElectroWorldText.drawInBatch(font, transfer, textX, 0, Color.WHITE.color(), matrix4f, buffer,
		    combinedLight);

	    stack.popPose();

	    /* VOLTAGE */

	    stack.pushPose();

	    stack.translate(0.5 + dir.getStepX() / 1.999, 0.70 + dir.getStepY() / 2.0, 0.5 + dir.getStepZ() / 1.999);

	    rotateMatrix(stack, dir);

	    Component voltage = ElectroTextUtils.gui("multimeterblock.voltage",
		    ChatFormatter.getDisplayShort(multimeter.voltage.getValue(), DisplayUnits.VOLTAGE, 2));

	    scale = 0.0215f / (font.width(voltage) / 32f);

	    stack.scale(-scale, -scale, -scale);

	    matrix4f = stack.last().pose();

	    textX = -font.width(voltage) / 2.0f;

	    ElectroWorldText.drawInBatch(font, voltage, textX, 0, Color.WHITE.color(), matrix4f, buffer,
		    combinedLight);

	    stack.popPose();

	    /* MINIMUM VOLTAGE */

	    stack.pushPose();

	    stack.translate(0.5 + dir.getStepX() / 1.999, 0.55 + dir.getStepY() / 2.0, 0.5 + dir.getStepZ() / 1.999);

	    rotateMatrix(stack, dir);

	    double minVolt = multimeter.minVoltage.getValue();
	    if (minVolt < 0) {
		minVolt = multimeter.voltage.getValue();
	    }

	    Component minVoltage = ElectroTextUtils.gui("multimeterblock.minvoltage",
		    ChatFormatter.getDisplayShort(minVolt, DisplayUnits.VOLTAGE, 2));

	    scale = 0.0215f / (font.width(minVoltage) / 32f);

	    stack.scale(-scale, -scale, -scale);

	    matrix4f = stack.last().pose();

	    textX = -font.width(minVoltage) / 2.0f;

	    ElectroWorldText.drawInBatch(font, minVoltage, textX, 0, Color.WHITE.color(), matrix4f, buffer,
		    combinedLight);

	    stack.popPose();

	    /* RESISTANCE */

	    stack.pushPose();

	    stack.translate(0.5 + dir.getStepX() / 1.999, 0.40 + dir.getStepY() / 2.0, 0.5 + dir.getStepZ() / 1.999);

	    rotateMatrix(stack, dir);

	    Component resistance = ElectroTextUtils.gui("multimeterblock.resistance",
		    ChatFormatter.getDisplayShort(multimeter.resistance.getValue(), DisplayUnits.RESISTANCE, 2));

	    scale = 0.0215f / (font.width(resistance) / 32f);

	    stack.scale(-scale, -scale, -scale);

	    matrix4f = stack.last().pose();

	    textX = -font.width(resistance) / 2.0f;

	    ElectroWorldText.drawInBatch(font, resistance, textX, 0, Color.WHITE.color(), matrix4f, buffer,
		    combinedLight);

	    stack.popPose();

	    /* LOSS (is this) */

	    stack.pushPose();

	    stack.translate(0.5 + dir.getStepX() / 1.999, 0.25 + dir.getStepY() / 2.0, 0.5 + dir.getStepZ() / 1.999);

	    rotateMatrix(stack, dir);

	    Component loss = ElectroTextUtils.gui("multimeterblock.loss",
		    ChatFormatter.getDisplayShort(multimeter.loss.getValue() * 20, DisplayUnits.WATT, 2));

	    scale = 0.0215f / (font.width(loss) / 32f);

	    stack.scale(-scale, -scale, -scale);

	    matrix4f = stack.last().pose();

	    textX = -font.width(loss) / 2.0f;

	    ElectroWorldText.drawInBatch(font, loss, textX, 0, Color.WHITE.color(), matrix4f, buffer,
		    combinedLight);

	    stack.popPose();

	}

    }

    private static void rotateMatrix(PoseStack stack, Direction dir) {
	switch (dir) {
	case EAST -> stack.mulPose(MathUtils.rotQuaternionDeg(0, -90, 0));// stack.mulPose(new Quaternion(0, -90, 0,
									  // true));
	case SOUTH -> stack.mulPose(MathUtils.rotQuaternionDeg(0, 180, 0));// stack.mulPose(new Quaternion(0, 180, 0,
									   // true));
	case WEST -> stack.mulPose(MathUtils.rotQuaternionDeg(0, 90, 0));// stack.mulPose(new Quaternion(0, 90, 0,
									 // true));
	default -> {
	}
	}
    }

}
