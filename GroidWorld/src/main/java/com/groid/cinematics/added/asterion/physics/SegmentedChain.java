package com.groid.cinematics.added.asterion.physics;

import java.util.List;
import java.util.function.BiFunction;
import com.groid.cinematics.added.asterion.physics.RigidBodyDynamics;
import com.groid.cinematics.added.asterion.port.compat.MathCompat;
import net.minecraft.world.phys.Vec3;

public final class SegmentedChain {
    private final Vec3[] points;
    private final Vec3[] old;
    private final Vec3[] previous;
    private final Vec3[] smooth;
    private double spacing;

    public Vec3 endPoint() {
        return this.smooth[this.smooth.length - 1];
    }

    public boolean isSettled() {
        for (int i = 1; i < this.points.length; ++i) {
            if (!(this.smooth[i].distanceToSqr(this.previous[i]) > 1.0E-6)) continue;
            return false;
        }
        return true;
    }

    public void rest() {
        System.arraycopy(this.smooth, 0, this.previous, 0, this.smooth.length);
    }

    public Vec3 closestPoint(Vec3 target) {
        Vec3 best = this.smooth[0];
        double nearest = best.distanceToSqr(target);
        for (int i = 1; i < this.smooth.length; ++i) {
            Vec3 start = this.smooth[i - 1];
            Vec3 span = this.smooth[i].subtract(start);
            double size = span.lengthSqr();
            Vec3 point = size < 1.0E-10 ? start : start.add(span.scale(MathCompat.clamp(target.subtract(start).dot(span) / size, 0.0, 1.0)));
            double distance = point.distanceToSqr(target);
            if (!(distance < nearest)) continue;
            nearest = distance;
            best = point;
        }
        return best;
    }

    public Vec3 tangentAt(Vec3 target) {
        Vec3 tangent = this.smooth[1].subtract(this.smooth[0]);
        double nearest = Double.POSITIVE_INFINITY;
        for (int i = 1; i < this.smooth.length; ++i) {
            Vec3 span = this.smooth[i].subtract(this.smooth[i - 1]);
            double size = span.lengthSqr();
            Vec3 point = size < 1.0E-10 ? this.smooth[i - 1] : this.smooth[i - 1].add(span.scale(MathCompat.clamp(target.subtract(this.smooth[i - 1]).dot(span) / size, 0.0, 1.0)));
            double distance = point.distanceToSqr(target);
            if (!(distance < nearest) || !(size > 1.0E-10)) continue;
            nearest = distance;
            tangent = span;
        }
        return tangent.normalize();
    }

    public void payout(double length) {
        this.spacing = Math.max(0.02, length / (double)(this.points.length - 1));
    }

    public SegmentedChain(Vec3 start, Vec3 end, int segments, double length) {
        segments = MathCompat.clamp((long)segments, 2, 96);
        this.points = new Vec3[segments + 1];
        this.old = (Vec3[])this.points.clone();
        this.previous = (Vec3[])this.points.clone();
        this.smooth = (Vec3[])this.points.clone();
        this.spacing = length / (double)segments;
        for (int i = 0; i <= segments; ++i) {
            this.previous[i] = this.smooth[i] = start.lerp(end, (double)i / (double)segments);
            this.old[i] = this.smooth[i];
            this.points[i] = this.smooth[i];
        }
    }

    public void sag(Vec3 start, Vec3 end) {
        double length = this.spacing * (double)(this.points.length - 1);
        double low = 0.0;
        double high = length * 0.5;
        Vec3 bend = end.subtract(start).horizontalDistanceSqr() < 0.0625 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, -1.0, 0.0);
        for (int pass = 0; pass < 24; ++pass) {
            double sag = (low + high) * 0.5;
            double total = 0.0;
            Vec3 last = start;
            for (int i = 1; i < this.points.length; ++i) {
                double t = (double)i / (double)(this.points.length - 1);
                Vec3 next = start.lerp(end, t).add(bend.scale(4.0 * sag * t * (1.0 - t)));
                total += last.distanceTo(next);
                last = next;
            }
            if (total < length) {
                low = sag;
                continue;
            }
            high = sag;
        }
        for (int i = 0; i < this.points.length; ++i) {
            double t = (double)i / (double)(this.points.length - 1);
            this.previous[i] = this.smooth[i] = start.lerp(end, t).add(bend.scale(4.0 * (low + high) * 0.5 * t * (1.0 - t)));
            this.old[i] = this.smooth[i];
            this.points[i] = this.smooth[i];
        }
    }

    public SegmentedChain extended(int segments, double length) {
        Vec3[] shape = this.rendered(1.0);
        double oldLength = this.spacing * (double)(this.points.length - 1);
        SegmentedChain next = new SegmentedChain(shape[0], shape[shape.length - 1].add(0.0, -(length - oldLength), 0.0), segments, length);
        for (int i = 0; i < next.points.length; ++i) {
            Vec3 point;
            double distance = (double)i * next.spacing;
            double index = distance / this.spacing;
            int low = Math.min(shape.length - 1, (int)index);
            next.previous[i] = next.smooth[i] = (point = low == shape.length - 1 ? shape[low].add(0.0, -Math.max(0.0, distance - oldLength), 0.0) : shape[low].lerp(shape[low + 1], index - (double)low));
            next.old[i] = next.smooth[i];
            next.points[i] = next.smooth[i];
        }
        return next;
    }

    public void step(Vec3 start, Vec3 end, boolean pinEnd, BiFunction<Vec3, Vec3, Vec3> collision, List<Vec3> bodies) {
        System.arraycopy(this.smooth, 0, this.previous, 0, this.points.length);
        for (int substep = 0; substep < 3; ++substep) {
            int i;
            this.points[0] = this.old[0] = start;
            if (pinEnd) {
                Vec3 vec3 = end;
                this.old[this.points.length - 1] = vec3;
                this.points[this.points.length - 1] = vec3;
            }
            for (i = 1; i < this.points.length - (pinEnd ? 1 : 0); ++i) {
                Vec3 current = this.points[i];
                Vec3 velocity = current.subtract(this.old[i]).scale(0.9);
                if (velocity.lengthSqr() > 0.25) {
                    velocity = velocity.normalize().scale(0.5);
                }
                Vec3 next = current.add(velocity).add(0.0, -0.008888888888888889, 0.0);
                for (Vec3 body : bodies) {
                    Vec3 delta = next.subtract(body);
                    double distance = delta.length();
                    if (distance < 0.45 && distance > 1.0E-4) {
                        next = next.add(delta.scale((0.45 - distance) / distance * 0.8));
                        continue;
                    }
                    if (!(distance <= 1.0E-4)) continue;
                    next = next.add(0.36, 0.0, 0.0);
                }
                this.old[i] = current;
                this.points[i] = collision.apply(current, next);
                if (!(this.points[i].distanceToSqr(next) > 1.0E-8)) continue;
                Vec3 normal = this.points[i].subtract(next).normalize();
                Vec3 contactMotion = RigidBodyDynamics.reflect(this.points[i].subtract(current), normal, 0.02, 0.35);
                this.old[i] = this.points[i].subtract(contactMotion);
            }
            for (int pass = 0; pass < 12; ++pass) {
                for (int sweep = 0; sweep < this.points.length - 1; ++sweep) {
                    boolean b;
                    int i2 = (pass & 1) == 0 ? sweep : this.points.length - 2 - sweep;
                    Vec3 delta = this.points[i2 + 1].subtract(this.points[i2]);
                    double distance = delta.length();
                    if (distance < 1.0E-6) continue;
                    Vec3 correction = delta.scale((distance - this.spacing) / distance);
                    boolean a = i2 == 0;
                    boolean bl = b = pinEnd && i2 + 1 == this.points.length - 1;
                    if (!a) {
                        this.points[i2] = this.points[i2].add(correction.scale(b ? 1.0 : 0.5));
                    }
                    if (b) continue;
                    this.points[i2 + 1] = this.points[i2 + 1].subtract(correction.scale(a ? 1.0 : 0.5));
                }
            }
            for (i = 1; i < this.points.length - (pinEnd ? 1 : 0); ++i) {
                Vec3 corrected;
                Vec3 span;
                if (!pinEnd && (span = this.points[i].subtract(this.points[i - 1])).lengthSqr() > this.spacing * this.spacing) {
                    this.points[i] = this.points[i - 1].add(span.normalize().scale(this.spacing));
                }
                if ((corrected = collision.apply(this.old[i], this.points[i])).distanceToSqr(this.points[i]) > 1.0E-6) {
                    Vec3 normal = corrected.subtract(this.points[i]).normalize();
                    Vec3 contactMotion = RigidBodyDynamics.reflect(corrected.subtract(this.old[i]), normal, 0.0, 0.45);
                    this.old[i] = corrected.subtract(contactMotion.scale(0.82));
                }
                this.points[i] = corrected;
            }
        }
        this.smoothRender(pinEnd);
    }

    private void smoothRender(boolean pinEnd) {
        for (int i = 0; i < this.points.length; ++i) {
            if (i == 0 || pinEnd && i == this.points.length - 1 || this.smooth[i].distanceToSqr(this.points[i]) > 16.0) {
                this.smooth[i] = this.points[i];
                continue;
            }
            if (!(this.smooth[i].distanceToSqr(this.points[i]) > 1.0E-6)) continue;
            this.smooth[i] = this.smooth[i].lerp(this.points[i], 0.45);
        }
    }

    public Vec3[] rendered(double partial) {
        Vec3[] result = new Vec3[this.points.length];
        for (int i = 0; i < this.points.length; ++i) {
            result[i] = this.previous[i].lerp(this.smooth[i], MathCompat.clamp(partial, 0.0, 1.0));
        }
        return result;
    }

    public boolean near(Vec3 body, double radius) {
        for (Vec3 point : this.points) {
            if (!(point.distanceToSqr(body) < radius * radius)) continue;
            return true;
        }
        return false;
    }
}

