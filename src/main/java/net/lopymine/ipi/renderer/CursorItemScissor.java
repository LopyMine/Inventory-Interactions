package net.lopymine.ipi.renderer;

//? if <1.21.5 {
/*import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.jetbrains.annotations.Nullable;
import org.joml.*;
import java.lang.Math;
*///?}

public class CursorItemScissor {

	private CursorItemScissor() {
		throw new IllegalStateException("Utility class");
	}

	//? if <1.21.5 {
	/*@Nullable
	private static Matrix4f itemPose;
	private static int itemX;
	private static int itemY;

	public static void start(GuiGraphicsExtractor context, int x, int y) {
		itemPose = new Matrix4f(context.pose().last().pose());
		itemX    = x;
		itemY    = y;
	}

	public static void stop() {
		itemPose = null;
	}

	public static void enable(int x, int y, int width, int height, ScissorEnabler enabler) {
		if (itemPose == null) {
			enabler.enable(x, y, width, height);
			return;
		}

		float minX = Float.MAX_VALUE;
		float minY = Float.MAX_VALUE;
		float maxX = -Float.MAX_VALUE;
		float maxY = -Float.MAX_VALUE;
		for (int i = 0; i < 4; i++) {
			Vector3f corner = itemPose.transformPosition(new Vector3f(itemX + (i % 2) * 16.0F, itemY + (i / 2) * 16.0F, 0.0F));
			minX = Math.min(minX, corner.x());
			minY = Math.min(minY, corner.y());
			maxX = Math.max(maxX, corner.x());
			maxY = Math.max(maxY, corner.y());
		}

		Window window = Minecraft.getInstance().getWindow();
		double scale = window.getGuiScale();
		enabler.enable((int) (minX * scale), (int) (window.getHeight() - maxY * scale), (int) Math.ceil((maxX - minX) * scale), (int) Math.ceil((maxY - minY) * scale));
	}

	public interface ScissorEnabler {

		void enable(int x, int y, int width, int height);

	}
	*///?}

}
