package net.lopymine.ipi.physics;

import lombok.Getter;
import net.lopymine.ipi.config.model.PhysicsModel;
import net.lopymine.ipi.config.physics.PhysicsConfig;

@Getter
public class ItemPhysics {

	private static final double STEPS_PER_SECOND = 480.0D;
	private static final double TICKS_PER_SECOND = 20.0D;
	private static final double MAX_FRAME_SECONDS = 0.25D;
	private static final double HAND_SMOOTHING_SECONDS = 0.02D;
	private static final double HAND_SPEED = 300.0D;
	private static final double HAND_IMPULSE = 2.0D;
	private static final double GRAVITY = 200.0D;
	private static final double SWING_FRICTION = 0.06D;
	private static final double SPIN_FRICTION = 0.025D;
	private static final double MAX_ANGULAR_VELOCITY = 22.0D;

	private PhysicsConfig config;
	private double radius;

	private double angle;
	private double angularVelocity;

	private double velocityX;
	private double velocityY;

	private double pivotX;
	private double pivotY;
	private boolean started;

	public void reset(PhysicsModel model, double angle) {
		this.config          = model.getPhysicsConfig();
		this.radius          = model.getRadius();
		this.angle           = angle;
		this.angularVelocity = 0.0D;
		this.velocityX       = 0.0D;
		this.velocityY       = 0.0D;
		this.started         = false;
	}

	public void update(double pivotX, double pivotY, double seconds) {
		if (!this.started || seconds > MAX_FRAME_SECONDS) {
			this.started = true;
			this.pivotX  = pivotX;
			this.pivotY  = pivotY;
			return;
		}
		if (seconds <= 0.0D) {
			return;
		}

		double rawVelocityX = (pivotX - this.pivotX) / seconds;
		double rawVelocityY = (pivotY - this.pivotY) / seconds;
		this.pivotX = pivotX;
		this.pivotY = pivotY;

		int steps = (int) Math.ceil(seconds * STEPS_PER_SECOND);
		double delta = seconds / steps;
		double smoothing = 1.0D - Math.exp(-delta / HAND_SMOOTHING_SECONDS);

		for (int i = 0; i < steps; i++) {
			double lastPushX = this.getPush(this.velocityX);
			double lastPushY = this.getPush(this.velocityY);
			this.velocityX += (rawVelocityX - this.velocityX) * smoothing;
			this.velocityY += (rawVelocityY - this.velocityY) * smoothing;
			this.step(this.getPush(this.velocityX) - lastPushX, this.getPush(this.velocityY) - lastPushY, delta);
		}
	}

	private double getPush(double velocity) {
		double speed = Math.hypot(this.velocityX, this.velocityY);
		double impulse = Math.copySign(Math.sqrt(Math.abs(velocity) / TICKS_PER_SECOND), velocity);
		return HAND_IMPULSE * this.config.getCursorImpulseInheritCoefficient() * impulse - velocity / (1.0D + speed / HAND_SPEED);
	}

	private void step(double pushX, double pushY, double delta) {
		double gravity = GRAVITY * this.config.getGravity();
		double braking = -TICKS_PER_SECOND * Math.log(Math.max(this.config.getBraking(), 0.001D));
		double swingFriction = braking + SWING_FRICTION * Math.abs(gravity) / this.radius;

		double tangentX = -Math.sin(this.angle);
		double tangentY = Math.cos(this.angle);

		this.angularVelocity += (pushX * tangentX + (pushY + gravity * delta) * tangentY) / this.radius;
		this.angularVelocity *= Math.exp(-swingFriction * delta);
		this.angularVelocity /= Math.sqrt(1.0D + 2.0D * SPIN_FRICTION * this.angularVelocity * this.angularVelocity * delta);
		this.angularVelocity  = Math.max(-MAX_ANGULAR_VELOCITY, Math.min(MAX_ANGULAR_VELOCITY, this.angularVelocity));
		this.angle           += this.angularVelocity * delta;
	}

	public double getOffsetX() {
		return Math.cos(this.angle) * this.radius;
	}

	public double getOffsetY() {
		return Math.sin(this.angle) * this.radius;
	}

}
