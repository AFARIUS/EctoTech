package ectotech.world.blocks.storage;

import arc.Core;
import arc.Events;
import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.Gl;
import arc.graphics.Pixmap;
import arc.graphics.Texture;
import arc.graphics.Texture.TextureFilter;
import arc.graphics.Texture.TextureWrap;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.graphics.gl.Shader;
import arc.math.Mathf;
import mindustry.game.EventType.DisposeEvent;
import mindustry.graphics.Layer;
import mindustry.world.blocks.storage.StorageBlock;

import static mindustry.Vars.*;

/**
 * Хранилище с кольцевым индикатором: сектора предметов идут друг за другом от startAngle
 * в порядке item.id. Длина сектора — amount / capacity; при сумме > 1 сектора сжимаются.
 * Поддерживаются все предметы игры, включая модовые. Каждый присутствующий предмет
 * получает не меньше minSector оборота.
 */
public class MarkedStorageBlock extends StorageBlock {

    private static Shader shader;
    private static Texture dataTexture;
    private static Pixmap dataPixmap;
    private static int dataWidth;
    private static boolean disposeRegistered;

    /** null — без маски, сплошной диск. */
    public String maskSuffix = "-ring";

    public float offsetX, offsetY;
    /** <= 0 — до края блока. */
    public float radius = -1f;

    /** -90° — нижняя точка. */
    public float startAngle = -90f;
    public boolean clockwise = true;

    public Color emptyColor = Color.valueOf("4b4450");

    /** Ширина смешения на границе секторов, тексели маски. 0 — чистые пиксели. */
    public float edgeSoftness = 0.75f;
    /** 0 — плоская заливка, 1 — светотень спрайта -ring. */
    public float maskShading = 0f;

    /** Минимальная длина сектора присутствующего предмета, доли оборота. */
    public float minSector = 0.012f;

    /** Скорость подтяжки отображаемых долей; 0 — мгновенно. */
    public float smoothSpeed = 0.09f;

    public float ringLayer = Layer.blockOver;

    protected TextureRegion maskRegion;

    public MarkedStorageBlock(String name) {
        super(name);
        coreMerge = false;
        drawCached = false;
        drawDynamic = true;
        buildType = MarkedStorageBuild::new;
    }

    @Override
    public void init() {
        coreMerge = false;
        super.init();
    }

    @Override
    public void load() {
        super.load();
        if (headless) return;

        maskRegion = maskSuffix == null ? Core.atlas.white() : Core.atlas.find(name + maskSuffix);
        if (maskRegion == null || !maskRegion.found()) {
            throw new IllegalStateException(name + ": ring mask not found (" + maskSuffix + ").");
        }

        if (radius <= 0f) radius = size * tilesize / 2f;

        if (!Float.isFinite(radius) || !Float.isFinite(offsetX) || !Float.isFinite(offsetY)
                || !Float.isFinite(startAngle) || !(edgeSoftness >= 0f) || !(minSector >= 0f)
                || emptyColor == null) {
            throw new IllegalArgumentException(name + ": invalid ring settings.");
        }

        clipSize = Math.max(clipSize, 2f * (radius + Mathf.len(offsetX, offsetY)));
    }

    /**
     * Создаётся на render thread при первой отрисовке — к этому моменту
     * загружены все предметы, включая модовые.
     */
    private static Shader shader() {
        if (shader == null) {
            dataWidth = Math.max(content.items().size, 1);

            String frag = "#define MAX_ITEMS " + dataWidth + "\n" + tree.get("shaders/storage-ring.frag").readString();
            shader = new Shader(tree.get("shaders/default.vert").readString(), frag);

            dataPixmap = new Pixmap(dataWidth, 2);
            dataTexture = new Texture(dataPixmap);
            dataTexture.setFilter(TextureFilter.nearest);
            dataTexture.setWrap(TextureWrap.clampToEdge);

            if (!disposeRegistered) {
                disposeRegistered = true;
                Events.on(DisposeEvent.class, e -> {
                    if (shader != null) shader.dispose();
                    if (dataTexture != null) dataTexture.dispose();
                    if (dataPixmap != null) dataPixmap.dispose();
                    shader = null;
                    dataTexture = null;
                    dataPixmap = null;
                });
            }
        }
        return shader;
    }

    public class MarkedStorageBuild extends StorageBuild {

        private float[] smoothed;
        private float[] ends;
        private int[] colors;
        private int count;

        @Override
        public void draw() {
            super.draw();
            if (headless || maskRegion == null) return;

            collect();

            float centerX = x + offsetX, centerY = y + offsetY;
            float diameter = radius * 2f;
            float texelsX = maskSuffix == null ? diameter / Draw.scl : maskRegion.width;
            float texelsY = maskSuffix == null ? diameter / Draw.scl : maskRegion.height;
            float outerAlpha = Draw.getColorAlpha();

            Draw.draw(ringLayer, () -> {
                Shader current = shader();

                Shader previousShader = Draw.getShader();
                Blending previousBlend = Draw.getBlend();
                float previousColor = Draw.getColorPacked();
                float previousMix = Draw.getMixColorPacked();

                try {
                    Draw.flush();

                    // данные именно этого хранилища — в общую data-текстуру
                    upload();

                    Draw.shader(current);
                    current.bind();

                    current.setUniformi("u_texture", 0);
                    current.setUniformi("u_data", 1);
                    current.setUniformf("u_region", maskRegion.u, maskRegion.v, maskRegion.u2, maskRegion.v2);
                    current.setUniformf("u_texels", texelsX, texelsY);
                    current.setUniformf("u_empty", emptyColor.r, emptyColor.g, emptyColor.b, emptyColor.a);
                    current.setUniformf("u_params",
                            startAngle * Mathf.degRad, clockwise ? -1f : 1f, edgeSoftness, maskShading);
                    current.setUniformf("u_count", count);
                    current.setUniformf("u_dataWidth", dataWidth);

                    Gl.activeTexture(Gl.texture1);
                    dataTexture.bind();
                    Gl.activeTexture(Gl.texture0);

                    Draw.blend(Blending.normal);
                    Draw.mixcol();
                    Draw.color(1f, 1f, 1f, outerAlpha);
                    Draw.rect(maskRegion, centerX, centerY, diameter, diameter);
                    Draw.flush();
                } finally {
                    Draw.shader(previousShader);
                    Draw.blend(previousBlend);
                    Draw.mixcol(previousMix);
                    Draw.color(previousColor);
                }
            });
        }

        /** Записывает данные постройки в общую текстуру. Только внутри callback. */
        private void upload() {
            int n = Math.min(count, dataWidth);

            for (int i = 0; i < n; i++) {
                dataPixmap.set(i, 0, colors[i]);

                int v = Mathf.clamp(Math.round(ends[i] * 65535f), 0, 65535);
                dataPixmap.set(i, 1, ((v >>> 8) << 24) | ((v & 0xff) << 16) | 0xff);
            }

            Gl.activeTexture(Gl.texture1);
            dataTexture.draw(dataPixmap);
            Gl.activeTexture(Gl.texture0);
        }

        /** Сглаживает доли и строит границы секторов в порядке item.id. */
        private void collect() {
            var all = content.items();
            int total = all.size;

            if (smoothed == null || smoothed.length < total) {
                smoothed = new float[total];
                ends = new float[total];
                colors = new int[total];
            }

            count = 0;
            float sum = 0f;

            for (int i = 0; i < total; i++) {
                int capacity = getMaximumAccepted(all.get(i));
                float target = capacity <= 0 ? 0f : Mathf.clamp(items.get(all.get(i)) / (float)capacity);

                smoothed[i] = smoothSpeed > 0f ? Mathf.lerpDelta(smoothed[i], target, smoothSpeed) : target;
                if (target <= 0f && smoothed[i] < 0.0005f) smoothed[i] = 0f;

                if (smoothed[i] <= 0f) continue;

                ends[count] = smoothed[i];   // пока — доля
                Color c = all.get(i).color;
                colors[count] = Color.rgba8888(c.r, c.g, c.b, 1f);
                sum += smoothed[i];
                count++;
            }

            if (count == 0) return;

            float scale = sum > 1f ? 1f / sum : 1f;
            for (int i = 0; i < count; i++) ends[i] *= scale;

            float m = Math.min(minSector, 1f / count);
            if (m > 0f) {
                float raised = 0f;
                for (int i = 0; i < count; i++) {
                    ends[i] = Math.max(ends[i], m);
                    raised += ends[i];
                }

                if (raised > 1f) {
                    float k = (1f - count * m) / (raised - count * m);
                    for (int i = 0; i < count; i++) ends[i] = m + (ends[i] - m) * k;
                }
            }

            // доли → накопленные границы
            float acc = 0f;
            for (int i = 0; i < count; i++) {
                acc += ends[i];
                ends[i] = Math.min(acc, 1f);
            }
        }
    }
}