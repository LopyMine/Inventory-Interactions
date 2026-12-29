package net.lopymine.ipi.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.llamalad7.mixinextras.sugar.Local;
import net.lopymine.ip.element.mod.InventoryCursor;
import net.lopymine.ip.renderer.InventoryParticlesRenderer;
import net.lopymine.ipi.config.InventoryInteractionsConfig;
import net.lopymine.ipi.renderer.CursorItemRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Debug(export = true)
@Mixin(value = AbstractContainerScreen.class, priority = 950)
public class HandledScreenMixin {

	//? if >=26.4 {
	/*@WrapOperation(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;extractFloatingItem(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/item/ItemStack;II)V"), method = "extractCarriedItem")
	private void offsetItem(AbstractContainerScreen<?> instance, GuiGraphicsExtractor context, ItemStack stack, int x, int y, Operation<Void> original) {
		if (!InventoryInteractionsConfig.getInstance().getMainConfig().isModEnabled()) {
			original.call(instance, context, stack, x, y);
			return;
		}
		CursorItemRenderer.getInstance().render(stack, context.mouseX(), context.mouseY(), () -> original.call(instance, context, stack, x, y));
	}
	*///?} elif >=26.1 {
	@WrapOperation(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;extractFloatingItem(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V"), method = "extractCarriedItem")
	private void offsetItem(AbstractContainerScreen<?> instance, GuiGraphicsExtractor context, ItemStack stack, int x, int y, String amountText, Operation<Void> original, @Local(argsOnly = true, ordinal = 0) int mouseX, @Local(argsOnly = true, ordinal = 1) int mouseY) {
		if (!InventoryInteractionsConfig.getInstance().getMainConfig().isModEnabled()) {
			original.call(instance, context, stack, x, y, amountText);
			return;
		}
		CursorItemRenderer.getInstance().render(stack, mouseX, mouseY, () -> original.call(instance, context, stack, x, y, amountText));
	}
	//?} elif >=1.21.6 {
	/*@WrapOperation(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;renderFloatingItem(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V"), method = "renderCarriedItem")
	private void offsetItem(AbstractContainerScreen<?> instance, GuiGraphicsExtractor context, ItemStack stack, int x, int y, String amountText, Operation<Void> original, @Local(argsOnly = true, ordinal = 0) int mouseX, @Local(argsOnly = true, ordinal = 1) int mouseY) {
		if (!InventoryInteractionsConfig.getInstance().getMainConfig().isModEnabled()) {
			original.call(instance, context, stack, x, y, amountText);
			return;
		}
		CursorItemRenderer.getInstance().render(stack, mouseX, mouseY, () -> original.call(instance, context, stack, x, y, amountText));
	}
	*///?} else {
	/*@WrapOperation(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;renderFloatingItem(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V", ordinal = 0), method = "render")
	private void offsetItem(AbstractContainerScreen<?> instance, GuiGraphicsExtractor context, ItemStack stack, int x, int y, String amountText, Operation<Void> original, @Local(argsOnly = true, ordinal = 0) int mouseX, @Local(argsOnly = true, ordinal = 1) int mouseY) {
		if (!InventoryInteractionsConfig.getInstance().getMainConfig().isModEnabled()) {
			original.call(instance, context, stack, x, y, amountText);
			return;
		}
		CursorItemRenderer.getInstance().render(stack, mouseX, mouseY, () -> original.call(instance, context, stack, x, y, amountText));
	}
	*///?}

	@Inject(at = @At("HEAD"), method = "tick")
	private void tickCursorItem(CallbackInfo ci) {
		if (!InventoryInteractionsConfig.getInstance().getMainConfig().isModEnabled()) {
			return;
		}
		InventoryCursor cursor = InventoryParticlesRenderer.getInstance().getCursor();
		CursorItemRenderer.getInstance().tick(cursor.getCurrentStack(), cursor);
	}

}