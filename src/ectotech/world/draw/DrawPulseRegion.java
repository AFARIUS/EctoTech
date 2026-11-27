package ectotech.world.draw;

import arc.Core;
import arc.func.Floatf;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.util.Time;
import mindustry.gen.Building;
import mindustry.world.Block;
import mindustry.world.draw.DrawBlock;

import java.util.WeakHashMap;

public class DrawPulseRegion extends DrawBlock {
    public String suffix;

    public Floatf<Building> colorProgress = Building::warmup;
    public Floatf<Building> activity = build -> build.efficiency;

    public float idleBrightness = 0.4f;
    public float pulseMagnitude = 0.06f, pulsePeriod = 60f;
    public float fadeSpeed = 0.07f;

    protected TextureRegion region;

    public DrawPulseRegion(String suffix) {
        this.suffix = suffix;
    }

    @Override
    public void load(Block block) {
        if (pulsePeriod <= 0f || pulseMagnitude < 0f || pulseMagnitude >= 1f) throw new IllegalArgumentException(block.name + ": invalid pulse settings.");

        region = Core.atlas.find(block.name + suffix);
        block.clipSize = Math.max(block.clipSize, Math.max(region.width, region.height) * region.scl());
    }

    @Override
    public void draw(Building build) {
        float progress = Mathf.clamp(colorProgress.get(build));
        float strength = visualActivity(build);

        float phase = build.totalProgress() * Mathf.PI2 / pulsePeriod;
        float wave = (Mathf.sin(phase) + 1f) * 0.5f;

        float activeBrightness = 1f - wave * pulseMagnitude * strength;
        float brightness = Mathf.clamp(Mathf.lerp(idleBrightness, 1f, progress) * activeBrightness);

        Draw.color(brightness, brightness, brightness, 1f);
        Draw.rect(region, build.x, build.y);
        Draw.color();
    }

    @Override
    public TextureRegion[] icons(Block block) {
        return new TextureRegion[]{region};
    }

    private static class Visual {
        float activity;
        float lastTime = Float.NaN;
    }

    private final WeakHashMap<Building, Visual> visuals = new WeakHashMap<>();

    private float visualActivity(Building build) {
        Visual v = visuals.computeIfAbsent(build, ignored -> new Visual());
        float now = Time.time;

        if (Float.isNaN(v.lastTime)) {
            v.lastTime = now;
            return v.activity;
        }

        float elapsed = Math.max(0f, now - v.lastTime);
        v.lastTime = now;

        float factor = 1f - Mathf.pow(1f - Mathf.clamp(fadeSpeed), elapsed);
        v.activity = Mathf.lerp(v.activity, Mathf.clamp(activity.get(build)), factor);
        return v.activity;
    }
}