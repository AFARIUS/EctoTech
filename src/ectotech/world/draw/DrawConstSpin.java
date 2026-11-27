package ectotech.world.draw;

import arc.func.Boolf;
import arc.graphics.g2d.Draw;
import arc.math.Mathf;
import arc.util.Time;
import mindustry.gen.Building;
import mindustry.graphics.Drawf;
import mindustry.world.draw.DrawRegion;

import java.util.WeakHashMap;

public class DrawConstSpin extends DrawRegion {
    public Boolf<Building> active = build -> build.enabled && build.efficiency > 0f;

    private final WeakHashMap<Building, SpinState> states = new WeakHashMap<>();

    public DrawConstSpin(String suffix, float speed) {
        super(suffix, speed);
    }

    /** Угол без добавочного rotation и ориентации корпуса. */
    public float angle(Building build) {
        double now = Time.getInternalTime();

        SpinState state = states.get(build);

        if (state == null) {
            state = new SpinState();
            state.time = now;
            states.put(build, state);
        }

        double elapsed = now - state.time;
        state.time = now;

        // Не восстанавливаем вращение за длительное отсутствие в кадре.
        if (elapsed > 0d && elapsed <= 60d && active.get(build)) {
            state.angle = Mathf.mod(state.angle + rotateSpeed * (float)elapsed, 360f);
        }

        return state.angle;
    }

    @Override
    public void draw(Building build) {
        float drawAngle = angle(build) + rotation + (buildingRotate ? build.rotdeg() : 0f);

        float previousZ = Draw.z();
        float previousColor = Draw.getColorPacked();

        try {
            if (layer > 0f) Draw.z(layer);
            if (color != null) Draw.color(color);
            if (spinSprite) {
                Drawf.spinSprite(region, build.x + x, build.y + y, drawAngle);
            } else {
                Draw.rect(region, build.x + x, build.y + y, drawAngle);
            }
        } finally {
            Draw.color(previousColor);
            Draw.z(previousZ);
        }
    }

    private static class SpinState {
        double time;
        float angle;
    }
}