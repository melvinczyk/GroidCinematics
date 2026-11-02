package com.groid.cinematics.compat.vzling.wraith.client.trail;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;
import org.joml.Vector4f;

public class Trail {
    private static final int CAPACITY = 2048;
    private final List<TrailPoint> points = new ArrayList();
    private final List<TrailPoint> renderPoints = new ArrayList();
    private float length;

    public void update(TrailPoint point) {
        if (this.points.isEmpty() || ((TrailPoint)this.points.get(0)).pos().distanceTo(point.pos()) > 0.01D) {
            this.points.add(0, point);
        }

        while(this.points.size() > 2048) {
            this.points.remove(this.points.size() - 1);
        }

    }

    public void clear() {
        this.points.clear();
        this.renderPoints.clear();
    }

    public void setLength(float length) {
        this.length = length;
    }

    public List<TrailPoint> getRenderPoints() {
        return this.renderPoints;
    }

    public void prepareRender() {
        this.renderPoints.clear();
        this.renderPoints.addAll(this.points);
        if (this.renderPoints.size() >= 2 && !(this.length <= 0.001F)) {
            this.prepare(this.length);
        } else {
            this.renderPoints.clear();
        }
    }

    private void prepare(float renderLength) {
        List<TrailPoint> trimmed = new ArrayList();
        float totalLength = 0.0F;

        for(int i = 0; i < this.renderPoints.size() - 1; ++i) {
            TrailPoint from = (TrailPoint)this.renderPoints.get(i);
            TrailPoint to = (TrailPoint)this.renderPoints.get(i + 1);
            float distance = (float)from.pos().distanceTo(to.pos());
            totalLength += distance;
            if (totalLength > renderLength) {
                this.renderPoints.set(i + 1, interpolate((totalLength - renderLength) / distance, to, from));
                trimmed.addAll(this.renderPoints.subList(0, i + 2));
                totalLength = renderLength;
                break;
            }
        }

        if (!trimmed.isEmpty()) {
            this.renderPoints.clear();
            this.renderPoints.addAll(trimmed);
        }

        float currentLength = 0.0F;

        for(int i = 0; i < this.renderPoints.size() - 1; ++i) {
            TrailPoint from = (TrailPoint)this.renderPoints.get(i);
            TrailPoint to = (TrailPoint)this.renderPoints.get(i + 1);
            from.setProgressFactor(Mth.clamp((totalLength - currentLength) / renderLength, 0.0F, 1.0F));
            currentLength += (float)from.pos().distanceTo(to.pos());
        }

        ((TrailPoint)this.renderPoints.get(this.renderPoints.size() - 1)).setProgressFactor(0.0F);
    }

    private static TrailPoint interpolate(float progress, TrailPoint from, TrailPoint to) {
        TrailPoint point = TrailPoint.fixed(from.pos().subtract(from.offset()).lerp(to.pos().subtract(to.offset()), (double)progress), from.pos().add(from.offset()).lerp(to.pos().add(to.offset()), (double)progress));
        point.setColor((new Vector4f(from.color())).lerp(to.color(), progress));
        return point;
    }
}
