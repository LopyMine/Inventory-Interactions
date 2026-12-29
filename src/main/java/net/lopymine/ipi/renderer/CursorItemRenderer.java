package net.lopymine.ipi.renderer;

import java.util.function.Supplier;
import lombok.Getter;
import net.lopymine.ip.element.base.IMovableElement;
import net.lopymine.ip.element.mod.InventoryCursor;
import net.lopymine.ip.renderer.InventoryParticlesRenderer;
import net.lopymine.ipi.config.*;
import net.lopymine.ipi.config.model.PhysicsModel;
import net.lopymine.ipi.resourcepack.manager.PhysicsModelsConfigsManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.*;
import org.jetbrains.annotations.Nullable;

@Getter
public class CursorItemRenderer {

	private static final CursorItemRenderer INSTANCE = new CursorItemRenderer();

	private final CursorItem cursorItem = new CursorItem();

	private boolean rendering;
	private boolean moving;
	private boolean spawningCursorParticles;

	private CursorItemRenderer() {
	}

	public static CursorItemRenderer getInstance() {
		return INSTANCE;
	}

	public <T> T spawnCursorParticles(Supplier<T> spawn) {
		boolean previous = this.spawningCursorParticles;
		this.spawningCursorParticles = true;
		try {
			return spawn.get();
		} finally {
			this.spawningCursorParticles = previous;
		}
	}

	public boolean shouldAttachParticlesToCursorItem() {
		return this.spawningCursorParticles
				&& InventoryInteractionsConfig.getInstance().getMainConfig().isModEnabled()
				&& this.canAnimate(InventoryParticlesRenderer.getInstance().getCursor().getCurrentStack().getItem());
	}

	private boolean canAnimate(Item item) {
		return item != Items.AIR && InventoryInteractionsConfig.getInstance().getItemsConfig().canAnimate(item);
	}

	public void render(ItemStack stack, int mouseX, int mouseY, Runnable drawFloatingItem) {
		Item item = stack.getItem();
		if (!this.canAnimate(item)) {
			drawFloatingItem.run();
			return;
		}

		InventoryCursor cursor = InventoryParticlesRenderer.getInstance().getCursor();
		cursor.setMouseX(mouseX);
		cursor.setMouseY(mouseY);

		this.update(stack.getItem(), cursor);

		//? if >=1.21.5 {
		float tickProgress = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true);
		//?} elif >=1.21.4 {
		/*float tickProgress = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true);
		 *///?} elif >=1.21.1 {
		/*float tickProgress = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
		 *///?} else {
		/*float tickProgress = Minecraft.getInstance().getFrameTime();
		 *///?}

		this.cursorItem.update(tickProgress);
		this.rendering = true;
		try {
			drawFloatingItem.run();
		} finally {
			this.rendering = false;
		}
	}

	public void renderItem(GuiGraphicsExtractor context, int x, int y, Runnable drawItem) {
		if (!this.rendering || this.moving) {
			drawItem.run();
			return;
		}

		this.moving = true;
		try {
			this.cursorItem.renderItem(context, x, y, drawItem);
		} finally {
			this.moving = false;
		}
	}

	public void renderDecorations(GuiGraphicsExtractor context, ItemStack stack, @Nullable String amountText, DecorationsRenderer drawDecorations) {
		if (!this.rendering || this.moving) {
			drawDecorations.run(stack, amountText);
			return;
		}

		DecorationsMode mode = InventoryInteractionsConfig.getInstance().getMainConfig().getDecorationsMode();
		if (mode.isStaticBar() == mode.isStaticCount()) {
			this.cursorItem.renderDecorations(context, mode.isStaticBar(), () -> drawDecorations.run(stack, amountText));
			return;
		}

		this.cursorItem.renderDecorations(context, mode.isStaticBar(), () -> drawDecorations.run(stack, ""));
		if (amountText != null || stack.getCount() != 1) {
			String count = amountText != null ? amountText : String.valueOf(stack.getCount());
			this.cursorItem.renderDecorations(context, mode.isStaticCount(), () -> drawDecorations.run(new ItemStack(Items.STICK), count));
		}
	}

	public void update(Item item, IMovableElement pivot) {
		if (!this.cursorItem.isItemChanged(item)) {
			return;
		}

		PhysicsModel config = item == Items.AIR ? PhysicsModelsConfigsManager.STANDARD_MODEL : PhysicsModelsConfigsManager.get(item);
		this.cursorItem.reset(item, config, pivot.getX(), pivot.getY());
	}

	public void tick(ItemStack stack, IMovableElement pivot) {
		CursorItemRenderer.getInstance().update(stack.getItem(), pivot);

		boolean empty = this.cursorItem.getItem() == Items.AIR || stack.isEmpty();
		if (empty) {
			return;
		}

		this.cursorItem.tick(pivot);
	}

	public interface DecorationsRenderer {

		void run(ItemStack stack, @Nullable String amountText);

	}
}