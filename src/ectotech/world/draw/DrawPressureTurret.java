package ectotech.world.draw;

import arc.graphics.g2d.Draw;
import arc.util.Tmp;
import mindustry.graphics.Drawf;
import mindustry.type.Liquid;
import mindustry.world.Block;
import mindustry.world.blocks.defense.turrets.Turret;
import mindustry.world.blocks.defense.turrets.Turret.TurretBuild;
import mindustry.world.draw.DrawTurret;

public class DrawPressureTurret extends DrawTurret {
    public DrawInnerPressure pressureWindow = new DrawInnerPressure("-liquid");

    public DrawPressureTurret() {}

    public DrawPressureTurret(String basePrefix) {
        super(basePrefix);
    }

    @Override
    public void load(Block block) {
        super.load(block);
        pressureWindow.load(block);
    }

    @Override
    public void drawTurret(Turret block, TurretBuild build) {
        float x = build.x + build.recoilOffset.x;
        float y = build.y + build.recoilOffset.y;
        float rotation = build.drawrot();

        if (block.region.found()) {
            Draw.rect(block.region, x, y, rotation);
        }

        if (liquid.found()) {
            Liquid toDraw = liquidDraw == null ? build.liquids.current() : liquidDraw;
            Drawf.liquid(liquid, x, y, build.liquids.get(toDraw) / block.liquidCapacity, toDraw.color.write(Tmp.c1).a(1f), rotation);
        }

        pressureWindow.drawAt(build, x, y, rotation);

        if (top.found()) {
            Draw.rect(top, x, y, rotation);
        }
    }
}