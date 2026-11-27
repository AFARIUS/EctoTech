package ectotech.world.draw;

import arc.Core;
import arc.Events;
import arc.func.Floatf;
import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.Gl;
import arc.graphics.Texture;
import arc.graphics.Texture.TextureFilter;
import arc.graphics.Texture.TextureWrap;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.graphics.gl.Shader;
import arc.math.Angles;
import arc.math.Mathf;
import arc.util.Time;
import ectotech.EctoVars;
import ectotech.world.pressure.interfaces.Pressurized;
import ectotech.world.pressure.interfaces.PressurizedGenerator;
import mindustry.game.EventType.DisposeEvent;
import mindustry.gen.Building;
import mindustry.world.Block;
import mindustry.world.draw.DrawBlock;

import java.util.WeakHashMap;

import static mindustry.Vars.*;

public class DrawInnerPressure extends DrawBlock {
    private static final String noisePath = "sprites/noise.png";

    private static InnerPressureShader shader;
    private static boolean disposeRegistered;

    /** null — прямоугольник; иначе суффикс маски. */
    public String mask;

    /** <= 0 — вычислить размер при загрузке. */
    public float width = -1f, height = -1f;

    public float offsetX, offsetY, inset;
    public float opacity = 0.8f;
    public float noiseScale = 20f;

    /** Время сглаживания в игровых тиках. <= 0 — без сглаживания. */
    public float smoothTime = 10f;

    public boolean rotate = true;

    /** -1 — вакуум, 0 — атмосферное давление, 1 — рабочий предел. */
    public Floatf<Building> level = DrawInnerPressure::pressureLevel;

    /** Независимая активность потока/механизма, 0..1. */
    public Floatf<Building> activity = build -> 0f;

    /** Добавочный угол окна в градусах. */
    public Floatf<Building> angle = build -> 0f;

    protected TextureRegion region;

    private final WeakHashMap<Building, VisualState> visuals = new WeakHashMap<>();

    public DrawInnerPressure() {}

    public DrawInnerPressure(String mask) {
        this.mask = mask;
    }

    public DrawInnerPressure(String mask, float inset) {
        this.mask = mask;
        this.inset = inset;
    }

    /** Знаковый уровень по давлению и верхней границе положительной шкалы. */
    public static float pressureLevel(float pressure, float top) {
        float ambient = EctoVars.defaultPressure;
        if (!Float.isFinite(pressure)) return 0f;

        if (pressure < ambient) {
            float range = Math.max(ambient - EctoVars.absMinPressure, 0.001f);
            return -Mathf.sqrt(Mathf.clamp((ambient - pressure) / range));
        }

        if (!Float.isFinite(top) || top <= ambient || top >= Float.MAX_VALUE / 4f) return 0f;

        return Mathf.sqrt(Mathf.clamp((pressure - ambient) / (top - ambient), 0f, 2.25f));
    }

    public static float pressureLevel(Building build) {
        if (!(build instanceof Pressurized source)) return 0f;

        float top = source instanceof PressurizedGenerator generator ? generator.maxPressure() : source.criticalPressure();

        return pressureLevel(source.pressure(), top);
    }

    @Override
    public void load(Block block) {
        if (headless) return;

        region = mask == null ? Core.atlas.white() : Core.atlas.find(block.name + mask);

        if (!region.found()) {
            throw new IllegalStateException(block.name + ": pressure mask not found (" + mask + ").");
        }

        if (!Float.isFinite(inset) || inset < 0f || !Float.isFinite(offsetX) || !Float.isFinite(offsetY) || !Float.isFinite(noiseScale) || noiseScale <= 0f || !Float.isFinite(opacity) || opacity < 0f || opacity > 1f || !Float.isFinite(smoothTime) || level == null || activity == null) {
            throw new IllegalArgumentException(block.name + ": invalid pressure drawing settings.");
        }

        float defaultSize = block.size * tilesize - inset * 2f;

        if (width <= 0f) width = defaultSize;
        if (height <= 0f) height = defaultSize;

        if (!Float.isFinite(width) || width <= 0f || !Float.isFinite(height) || height <= 0f) {
            throw new IllegalArgumentException(block.name + ": invalid pressure window size.");
        }

        block.clipSize = Math.max(block.clipSize, Mathf.len(width, height) + Mathf.len(offsetX, offsetY) * 2f);

        if (!Core.assets.contains(noisePath, Texture.class)) {
            Core.assets.load(noisePath, Texture.class).loaded = texture -> {
                texture.setFilter(TextureFilter.linear);
                texture.setWrap(TextureWrap.repeat);
            };
        }

        visuals.clear();
    }

    @Override
    public void draw(Building build) {
        float housing = rotate ? build.drawrot() : 0f;
        float rotation = housing + (angle == null ? 0f : angle.get(build));

        float x = build.x + Angles.trnsx(housing, offsetX, offsetY);
        float y = build.y + Angles.trnsy(housing, offsetX, offsetY);

        drawMask(build, region, x, y, width * Draw.xscl, height * Draw.yscl, rotation);
    }

    public void drawAt(Building build, float x, float y, float rotation) {
        drawMask(build, region, x, y, width * Draw.xscl, height * Draw.yscl, rotation);
    }

    protected void drawMask(Building build, TextureRegion maskRegion, float x, float y, float drawWidth, float drawHeight, float rotation) {
        if (headless || build.isPayload() || opacity <= 0f || maskRegion == null || !maskRegion.found() || !Core.assets.isLoaded(noisePath)) {
            return;
        }

        if (!Float.isFinite(x) || !Float.isFinite(y) || !Float.isFinite(drawWidth) || drawWidth == 0f || !Float.isFinite(drawHeight) || drawHeight == 0f || !Float.isFinite(rotation)) {
            return;
        }

        VisualState visual = updateVisual(build);
        if (visual == null) return;

        float drawLevel = visual.level;
        float drawActivity = visual.activity;

        if (Math.abs(drawLevel) + drawActivity < 0.0001f) return;

        float drawAlpha = opacity * Draw.getColorAlpha();
        float scale = noiseScale;

        Draw.draw(Draw.z(), () -> {
            Draw.flush();

            InnerPressureShader current = getShader();

            Shader previousShader = Draw.getShader();
            Blending previousBlend = Draw.getBlend();
            float previousColor = Draw.getColorPacked();
            float previousMix = Draw.getMixColorPacked();

            try {
                current.region = maskRegion;
                current.level = drawLevel;
                current.activity = drawActivity;
                current.scale = scale;
                current.rotation = rotation * Mathf.degRad;
                current.centerX = x;
                current.centerY = y;
                current.width = drawWidth;
                current.height = drawHeight;

                Draw.shader(current);
                Draw.blend(Blending.normal);
                Draw.mixcol();
                Draw.color(Color.white, drawAlpha);

                Draw.rect(maskRegion, x, y, drawWidth, drawHeight, rotation);

                Draw.flush();
            } finally {
                Draw.shader(previousShader);
                Draw.blend(previousBlend);
                Draw.mixcol(previousMix);
                Draw.color(previousColor);
            }
        });
    }

    private VisualState updateVisual(Building build) {
        float targetLevel = level.get(build);
        float targetActivity = activity.get(build);

        if (!Float.isFinite(targetLevel)) targetLevel = 0f;
        if (!Float.isFinite(targetActivity)) targetActivity = 0f;

        targetLevel = Mathf.clamp(targetLevel, -1f, 1.5f);
        targetActivity = Mathf.clamp(targetActivity);

        double now = Time.getInternalTime();

        VisualState visual = visuals.get(build);

        if (visual == null) {
            if (Math.abs(targetLevel) + targetActivity < 0.0001f) {
                return null;
            }

            visual = new VisualState();
            visual.time = now;
            visuals.put(build, visual);
        }

        double elapsed = now - visual.time;
        visual.time = now;

        if (elapsed < 0d) {
            visual.level = 0f;
            visual.activity = 0f;
        } else if (smoothTime <= 0f) {
            visual.level = targetLevel;
            visual.activity = targetActivity;
        } else if (elapsed > 0d) {
            float blend = (float)(1d - Math.exp(-elapsed / smoothTime));

            visual.level = Mathf.lerp(visual.level, targetLevel, blend);
            visual.activity = Mathf.lerp(visual.activity, targetActivity, blend);
        }

        return visual;
    }

    private static InnerPressureShader getShader() {
        if (shader == null) {
            shader = new InnerPressureShader();

            if (!disposeRegistered) {
                disposeRegistered = true;

                Events.on(DisposeEvent.class, event -> {
                    if (shader != null) {
                        shader.dispose();
                        shader = null;
                    }
                });
            }
        }

        return shader;
    }

    private static class VisualState {
        double time;
        float level;
        float activity;
    }

    private static class InnerPressureShader extends Shader {
        final Texture noise;

        TextureRegion region;

        float level, activity, scale, rotation;
        float centerX, centerY, width, height;

        InnerPressureShader() {
            super(tree.get("shaders/default.vert"), tree.get("shaders/inner-pressure.frag"));

            noise = Core.assets.get(noisePath, Texture.class);
            noise.setFilter(TextureFilter.linear);
            noise.setWrap(TextureWrap.repeat);
        }

        @Override
        public void apply() {
            setUniformi("u_texture", 0);
            setUniformi("u_noise", 1);

            setUniformf("u_uv", region.u, region.v);
            setUniformf("u_uv2", region.u2, region.v2);
            setUniformf("u_center", centerX, centerY);
            setUniformf("u_size", width, height);
            setUniformf("u_rot", rotation);
            setUniformf("u_scale", scale);
            setUniformf("u_time", Time.time);
            setUniformf("u_level", level);
            setUniformf("u_activity", activity);

            noise.bind(1);
            Gl.activeTexture(Gl.texture0);
        }
    }
}