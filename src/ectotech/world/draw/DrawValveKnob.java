package ectotech.world.draw;

import arc.Core;
import arc.func.Floatf;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Interp;
import arc.math.Mathf;
import mindustry.gen.Building;
import mindustry.world.Block;
import mindustry.world.draw.DrawBlock;

import java.util.WeakHashMap;

import static mindustry.Vars.state;

public class DrawValveKnob extends DrawBlock {
    public final String suffix;

    /** Желаемая открытость 0..1; источник выбирается при регистрации. */
    public Floatf<Building> open = Building::warmup;

    public Interp curve = Interp.pow2Out;

    /** Начальный угол относительно направления постройки и ход открытия. */
    public float closedOffset = 0f;
    public float turnAngle = -90f;

    /** Только скорость визуального следования за open. */
    public float response = 0.16f;

    protected TextureRegion region;
    private final WeakHashMap<Building, Float> displayedOpen = new WeakHashMap<>();

    public DrawValveKnob(String suffix) {
        this.suffix = suffix;
    }

    @Override
    public void load(Block block) {
        region = Core.atlas.find(block.name + suffix);
        if (!region.found()) {
            throw new IllegalStateException(block.name + ": missing region " + suffix);
        }
    }

    @Override
    public void draw(Building build) {
        float target = Mathf.clamp(open.get(build));
        float previous = displayedOpen.getOrDefault(build, 0f);
        float visible = state.isPaused() ? previous : Mathf.lerpDelta(previous, target, response);

        displayedOpen.put(build, visible);

        float angle = build.rotdeg() + closedOffset + turnAngle * curve.apply(visible);
        Draw.rect(region, build.x, build.y, angle);
    }

    @Override
    public TextureRegion[] icons(Block block) {
        return new TextureRegion[]{region};
    }
}