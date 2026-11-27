package ectotech.world.draw;

import arc.func.Floatf;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.math.Mathf;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.gen.Building;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.world.Block;
import mindustry.world.draw.DrawBlock;

import java.util.WeakHashMap;

public class DrawRegenCore extends DrawBlock {
    public Floatf<Building> activity = build -> build.efficiency;
    public Floatf<Building> boost = build -> build.optionalEfficiency;

    public float radius = 3.5f, rotateSpeed = 2f;
    public float layer = Layer.effect;
    public int sides = 4;

    public Color color = Pal.heal.cpy(), boostColor = Color.white.cpy();
    public float lightRadius = 24f, lightOpacity = 0.5f;

    public float fadeSpeed = 0.07f;

    @Override
    public void load(Block block) {
        block.clipSize = Math.max(block.clipSize, radius * 2f);
        block.lightClipSize = Math.max(block.lightClipSize, lightRadius * 2.8f);
    }

    @Override
    public void draw(Building build) {
        Visual v = visual(build);
        float strength = v.strength;
        if (strength <= 0.001f) return;
        float boosted = v.boost;

        float rotation = build.totalProgress() * rotateSpeed;
        float size = radius * strength;
        Color tint = Tmp.c1.set(color).lerp(boostColor, boosted * 0.5f);

        float z = Draw.z();
        Draw.z(layer);

        Draw.color(tint, strength);
        Fill.poly(build.x, build.y, sides, size, rotation);

        if (boosted > 0f) {
            Draw.color(tint, strength * boosted * 0.8f);
            Fill.poly(build.x, build.y, sides, size * 0.55f, -rotation * 1.5f);
        }

        Draw.color();
        Draw.z(z);
    }

    @Override
    public void drawLight(Building build) {
        Visual v = visual(build);
        float strength = v.strength;
        if (strength <= 0.001f) return;
        float boosted = v.boost;

        Drawf.light(build.x, build.y, lightRadius * (1f + boosted * 0.4f), Tmp.c1.set(color).lerp(boostColor, boosted * 0.5f), lightOpacity * strength);
    }

    private static class Visual {
        float strength, boost;
        float lastTime = Float.NaN;
    }

    private final WeakHashMap<Building, Visual> visuals = new WeakHashMap<>();

    private Visual visual(Building build) {
        Visual v = visuals.computeIfAbsent(build, ignored -> new Visual());
        float now = Time.time;

        if (Float.isNaN(v.lastTime)) {
            v.lastTime = now;
            return v;
        }

        float elapsed = Math.max(0f, now - v.lastTime);
        v.lastTime = now;

        float factor = 1f - Mathf.pow(1f - Mathf.clamp(fadeSpeed), elapsed);
        v.strength = Mathf.lerp(v.strength, Mathf.clamp(activity.get(build)), factor);
        v.boost = Mathf.lerp(v.boost, Mathf.clamp(boost.get(build)), factor);
        return v;
    }
}