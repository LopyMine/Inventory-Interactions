package net.lopymine.ipi.renderer;

import java.util.*;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

@Getter
public class CursorDelay {

	private static final long NANOS_PER_MILLISECOND = 1_000_000L;
	private static final long MAX_FRAME_NANOS = 250L * NANOS_PER_MILLISECOND;

	private final Deque<Point> points = new ArrayDeque<>();

	@Nullable
	private Point previousPoint;
	private long lastTime;

	private double x;
	private double y;

	public void reset() {
		this.points.clear();
		this.previousPoint = null;
	}

	public void update(double mouseX, double mouseY, long time, int milliseconds) {
		if (time - this.lastTime > MAX_FRAME_NANOS) {
			this.reset();
		}
		this.lastTime = time;
		this.points.addLast(new Point(mouseX, mouseY, time));

		long delayedTime = time - Math.max(milliseconds, 0) * NANOS_PER_MILLISECOND;
		while (!this.points.isEmpty() && this.points.peekFirst().time() <= delayedTime) {
			this.previousPoint = this.points.pollFirst();
		}

		Point previous = this.previousPoint;
		Point next = this.points.peekFirst();
		if (previous == null || next == null) {
			Point point = previous == null ? next : previous;
			this.x = point.x();
			this.y = point.y();
			return;
		}

		double progress = Math.max(0.0D, (double) (delayedTime - previous.time()) / (next.time() - previous.time()));
		this.x = previous.x() + (next.x() - previous.x()) * progress;
		this.y = previous.y() + (next.y() - previous.y()) * progress;
	}

	private record Point(double x, double y, long time) {

	}

}
