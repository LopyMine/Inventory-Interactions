package net.lopymine.ipi.renderer;

import com.mojang.blaze3d.platform.Window;
import java.util.List;
import lombok.*;
import lombok.experimental.ExtensionMethod;
import net.lopymine.ip.element.base.*;
import net.lopymine.ipi.config.InventoryInteractionsConfig;
import net.lopymine.ipi.config.model.*;
import net.lopymine.ipi.family.generation.BaseTextureGenerationManager;
import net.lopymine.ipi.physics.ItemPhysics;
import net.lopymine.ipi.renderer.CursorItemRenderer.Renderer;
import net.lopymine.ipi.resourcepack.manager.PhysicsModelsConfigsManager;
import net.lopymine.ipi.utils.DimensionOffset;
import net.lopymine.mossylib.extension.DrawContextExtension;
import net.lopymine.mossylib.utils.ArgbUtils;
import net.minecraft.client.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.world.item.*;

@Getter
@Setter
@ExtensionMethod(DrawContextExtension.class)
public class CursorItem extends TickElement implements IMovableElement, IRotatableElement {

	protected final ItemPhysics physics = new ItemPhysics();

	protected DimensionOffset massCenter = PhysicsModelsConfigsManager.STANDARD_MODEL.getMassCenter();
	protected DimensionOffset grabPos = PhysicsModelsConfigsManager.STANDARD_MODEL.getGrabPos();

	protected Item item = Items.AIR;

	protected double x = 0.0D;
	protected double y = 0.0D;

	protected double lastX = 0.0D;
	protected double lastY = 0.0D;

	protected double lastSpeedX = 0.0D;
	protected double lastSpeedY = 0.0D;

	protected double speedX = 0.0D;
	protected double speedY = 0.0D;

	protected double angle = 0.0D;
	protected double lastAngle = 0.0D;

	protected long lastFrameTime = 0L;

	public void reset(Item item, PhysicsModel model, double pivotX, double pivotY) {
		this.massCenter = model.getMassCenter();
		this.grabPos    = model.getGrabPos();
		this.item       = item;

		this.physics.reset(model, Math.toRadians(this.getLocalAngle()));
		this.lastFrameTime = System.nanoTime();

		this.x = pivotX + this.physics.getOffsetX();
		this.y = pivotY + this.physics.getOffsetY();

		this.lastX = this.x;
		this.lastY = this.y;

		this.lastSpeedX = 0.0D;
		this.lastSpeedY = 0.0D;

		this.speedX = 0.0D;
		this.speedY = 0.0D;

		this.angle     = this.normalize360(this.getLocalAngle());
		this.lastAngle = this.angle;
	}

	public void render(GuiGraphicsExtractor context, float tickProgress, Renderer drawItem) {
		MouseHandler mouseHandler = Minecraft.getInstance().mouseHandler;
		Window window = Minecraft.getInstance().getWindow();
		//? if >=26.4 {
		/*double mouseX = mouseHandler.getScaledXPos(window);
		double mouseY = mouseHandler.getScaledYPos(window);
		*///?} else {
		double mouseX = mouseHandler.xpos() * window.getGuiScaledWidth() / window.getScreenWidth();
		double mouseY = mouseHandler.ypos() * window.getGuiScaledHeight() / window.getScreenHeight();
		//?}

		long time = System.nanoTime();
		this.physics.update(mouseX, mouseY, (time - this.lastFrameTime) / 1.0E9D);
		this.lastFrameTime = time;

		float renderX = (float) (mouseX + this.physics.getOffsetX());
		float renderY = (float) (mouseY + this.physics.getOffsetY());
		float renderAngle = (float) (Math.toDegrees(this.physics.getAngle()) - this.getLocalAngle());

		context.push();
		context.translate(renderX, renderY, 0F);
		context.rotateZ(renderAngle);
		context.translate((float) (-this.massCenter.getOffsetX() - 0.5F), (float) (-this.massCenter.getOffsetY() - 0.5F), 0);

		drawItem.run(0, 0);

		this.renderDebugDots(context, this.massCenter, this.grabPos);
		context.pop();
		this.renderDebugItemPosition(context, renderX, renderY, tickProgress);
	}

	private void renderDebugDots(GuiGraphicsExtractor context, DimensionOffset massCenter, DimensionOffset grabPos) {
		if (!InventoryInteractionsConfig.getInstance().getMainConfig().isDebugModeEnabled()) {
			return;
		}
		context.fill(0, 0, 1, 1, ArgbUtils.getArgb(255, 255, 255, 0));
		context.fill((int) massCenter.getOffsetX(), (int) massCenter.getOffsetY(), (int) massCenter.getOffsetX() + 2, (int) massCenter.getOffsetY() + 2, PhysicsModelConfig.SHAPE_COLOR);
		context.fill((int) grabPos.getOffsetX(), (int) grabPos.getOffsetY(), (int) grabPos.getOffsetX() + 1, (int) grabPos.getOffsetY() + 1, PhysicsModelConfig.GRAB_POS_COLOR);
		List<DimensionOffset> offsets = BaseTextureGenerationManager.ITEM_SEPARATORS.get(this.item);
		if (offsets != null) {
			for (DimensionOffset offset : offsets) {
				context.fill((int) offset.getOffsetX(), (int) offset.getOffsetY(), (int) offset.getOffsetX() + 1, (int) offset.getOffsetY() + 1, ArgbUtils.getArgb(255, 0, 255, 0));
			}
		}
	}

	private void renderDebugItemPosition(GuiGraphicsExtractor context, float renderX, float renderY, float tickProgress) {
		if (!InventoryInteractionsConfig.getInstance().getMainConfig().isDebugModeEnabled()) {
			return;
		}
		context.push();
		context.translate(renderX, renderY, 0F);
		context.fill(0, 0, 3, 3, ArgbUtils.getArgb(255, 255, 255, 255));

		double localAngle = this.normalize360(Math.toDegrees(Math.atan2((float) Mth.lerp(tickProgress, this.lastSpeedX, this.speedX), (float) Mth.lerp(tickProgress, this.lastSpeedY, this.speedY))));

		context.push();
		context.rotateZ((float) -localAngle);
		context.fill(0, 0, 1, 10, ArgbUtils.getArgb(255, 128, 128, 255));
		context.pop();

		context.pop();
	}

	public float getRenderAngle(float tickProgress) {
		float angle = (float) (this.lastAngle + Mth.wrapDegrees(this.angle - this.lastAngle) * tickProgress);
		return (float) this.normalize360(angle - this.getLocalAngle());
	}

	private double getLocalAngle() {
		double localX = this.massCenter.x() - this.grabPos.x();
		double localY = this.massCenter.y() - this.grabPos.y();
		return Math.toDegrees(Math.atan2(localY, localX));
	}

	public float getRenderX(float tickProgress) {
		return (float) Mth.lerp(tickProgress, this.lastX, this.x);
	}

	public float getRenderY(float tickProgress) {
		return (float) Mth.lerp(tickProgress, this.lastY, this.y);
	}

	private double normalize360(double angle) {
		angle %= 360D;
		if (angle < 0f) {
			angle += 360D;
		}
		return angle;
	}

	public void tick(IMovableElement pivot) {
		super.tick();

		this.lastX     = this.x;
		this.lastY     = this.y;
		this.lastAngle = this.angle;

		this.x     = pivot.getX() + this.physics.getOffsetX();
		this.y     = pivot.getY() + this.physics.getOffsetY();
		this.angle = this.normalize360(Math.toDegrees(this.physics.getAngle()));

		this.lastSpeedX = this.speedX;
		this.lastSpeedY = this.speedY;
		this.speedX     = this.x - this.lastX;
		this.speedY     = this.y - this.lastY;
	}

	public boolean isItemChanged(Item item) {
		return this.item != item;
	}
}
