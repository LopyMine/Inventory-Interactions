package net.lopymine.ipi.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.lopymine.ipi.renderer.CursorItemRenderer;
import net.minecraft.client.gui.*;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(GuiGraphicsExtractor.class)
public class DrawContextMixin {

	//? if >=26.1 {
	@WrapMethod(method = "item(Lnet/minecraft/world/item/ItemStack;II)V")
	//?} else {
	/*@WrapMethod(method = "renderItem(Lnet/minecraft/world/item/ItemStack;II)V")
	*///?}
	private void moveCursorItem(ItemStack stack, int x, int y, Operation<Void> original) {
		CursorItemRenderer.getInstance().renderItem((GuiGraphicsExtractor) (Object) this, x, y, () -> original.call(stack, x, y));
	}

	//? if >=26.1 {
	@WrapMethod(method = "itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V")
	//?} else {
	/*@WrapMethod(method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V")
	*///?}
	private void moveCursorItemDecorations(Font font, ItemStack stack, int x, int y, @Nullable String amountText, Operation<Void> original) {
		CursorItemRenderer.getInstance().renderDecorations((GuiGraphicsExtractor) (Object) this, stack, amountText, (itemStack, text) -> original.call(font, itemStack, x, y, text));
	}

}
