package net.lopymine.ipi.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import java.util.List;
import net.lopymine.ip.element.mod.*;
import net.lopymine.ip.element.mod.spawner.IParticleSpawner;
import net.lopymine.ip.element.mod.spawner.context.ParticleSpawnContext;
import net.lopymine.ip.renderer.InventoryParticlesRenderer;
import net.lopymine.ipi.renderer.CursorItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(InventoryParticlesRenderer.class)
public class InventoryParticlesRendererMixin {

	@WrapOperation(
			at = @At(
					value = "INVOKE",
					target = "Lnet/lopymine/ip/element/mod/spawner/IParticleSpawner;tickAndSpawn(Lnet/lopymine/ip/element/mod/spawner/context/ParticleSpawnContext;)Ljava/util/List;",
					remap = false
			),
			method = "spawnCursorParticles",
			remap = false
	)
	private List<InventoryParticle> markCursorTickSpawn(IParticleSpawner spawner, ParticleSpawnContext context, Operation<List<InventoryParticle>> original) {
		return CursorItemRenderer.getInstance().spawnCursorParticles(() -> original.call(spawner, context));
	}

	@WrapOperation(
			at = @At(
					value = "INVOKE",
					target = "Lnet/lopymine/ip/element/mod/spawner/IParticleSpawner;spawnFromCursor(Lnet/lopymine/ip/element/mod/InventoryCursor;)Ljava/util/List;",
					remap = false
			),
			method = "spawnCursorParticles",
			remap = false
	)
	private List<InventoryParticle> markCursorMoveSpawn(IParticleSpawner spawner, InventoryCursor cursor, Operation<List<InventoryParticle>> original) {
		return CursorItemRenderer.getInstance().spawnCursorParticles(() -> original.call(spawner, cursor));
	}

}
