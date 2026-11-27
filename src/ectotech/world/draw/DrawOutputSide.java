package ectotech.world.draw;

import arc.Core;
import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.util.Eachable;
import mindustry.entities.units.BuildPlan;
import mindustry.gen.Building;
import mindustry.graphics.Layer;
import mindustry.world.Block;
import mindustry.world.draw.DrawBlock;


public class DrawOutputSide extends DrawBlock {
    public TextureRegion heat, glow, top1, top2;
    public String suffix;

    public Color warmupColor = new Color(1f, 0.22f, 0.22f, 0.8f);
    public float warmupPulse = 0.3f, warmupScl = 10f, warmupMult = 1.2f;

    public int rotOffset = 0;
    public boolean drawOutputWarmup = false;
    public boolean drawGlow = false;

    public DrawOutputSide(String suffix) {
        this.suffix = suffix;
    }

    public DrawOutputSide(String suffix, int rotOffset, boolean drawOutputWarmup, boolean drawGlow) {
        this.suffix = suffix;
        this.rotOffset = rotOffset;
        this.drawOutputWarmup = drawOutputWarmup;
        this.drawGlow = drawGlow;
    }

    @Override
    public void draw(Building build){
        float rotdeg = (build.rotation + rotOffset) * 90;
        Draw.rect(Mathf.mod((build.rotation + rotOffset), 4) > 1 ? top2 : top1, build.x, build.y, rotdeg);

        if (drawOutputWarmup && build.efficiency > 0f) {
            Draw.z(Layer.blockAdditive);
            Draw.blend(Blending.additive);
            Draw.color(warmupColor, warmupColor.a * (1f - warmupPulse + Mathf.absin(warmupScl, warmupPulse)));
            if(heat.found()) Draw.rect(heat, build.x, build.y, rotdeg);
            Draw.color(Draw.getColor().mul(warmupMult));
            if(drawGlow && glow.found()) Draw.rect(glow, build.x, build.y);
            Draw.blend();
            Draw.color();
        }
    }

    @Override
    public void drawPlan(Block block, BuildPlan plan, Eachable<BuildPlan> list){
        Draw.rect(Mathf.mod((plan.rotation + rotOffset), 4) > 1 ? top2 : top1, plan.drawx(), plan.drawy(), (plan.rotation + rotOffset) * 90);
    }

    @Override
    public void load(Block block){
        heat = Core.atlas.find(block.name + "-warmup");
        glow = Core.atlas.find(block.name + "-glow");
        top1 = Core.atlas.find(block.name + suffix + "1");
        top2 = Core.atlas.find(block.name + suffix + "2");
    }

}
