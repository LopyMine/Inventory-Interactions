package net.lopymine.ipi.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.systems.RenderSystem;
import net.lopymine.ipi.renderer.CursorItemScissor;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(RenderSystem.class)
public class RenderSystemMixin {

	//? if <1.21.5 {
	/*@WrapMethod(method = "enableScissor(IIII)V", remap = false)
	private static void keepRotatedItemVisible(int x, int y, int width, int height, Operation<Void> original) {
		CursorItemScissor.enable(x, y, width, height, original::call);
	}
	*///?}

}
