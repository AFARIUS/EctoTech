package ectotech.world.draw;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.geom.Geometry;
import mindustry.gen.Building;
import mindustry.world.Block;
import mindustry.world.draw.DrawBlock;

public class DrawFlaps extends DrawBlock {
    public float flapOffset = 3f;
    public Interp flapInterp = Interp.pow2Out;

    protected final TextureRegion[] flapRegions = new TextureRegion[Geometry.d4.length];

    @Override
    public void load(Block block) {
        float extent = block.clipSize;
        for (int i = 0; i < flapRegions.length; i++) {
            TextureRegion flap = flapRegions[i] = Core.atlas.find(block.name + "-flap" + (i + 1));
            extent = Math.max(extent, Math.max(flap.width, flap.height) * flap.scl() + Math.abs(flapOffset) * 2f);
        }
        block.clipSize = extent;
    }

    @Override
    public void draw(Building build) {
        float shift = flapOffset * Mathf.clamp(flapInterp.apply(Mathf.clamp(build.warmup())));
        for (int i = 0; i < flapRegions.length; i++) {
            var dir = Geometry.d4[i];
            Draw.rect(flapRegions[i], build.x + dir.x * shift, build.y + dir.y * shift);
        }
    }

    @Override
    public TextureRegion[] icons(Block block) {
        return flapRegions;
    }
}
