package ectotech.world.blocks.units;

import arc.Core;
import arc.graphics.Pixmap;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.util.Eachable;
import mindustry.entities.units.BuildPlan;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.MultiPacker;
import mindustry.graphics.MultiPacker.PageType;
import mindustry.world.blocks.units.UnitFactory;

/**
 * UnitFactory:
 * bottom → out → юнит/анимация → корпус и закрытые стороны → top.
 * Ориентация исходных спрайтов:
 * -out смотрит вправо;
 * -side1 и -side2 смотрят вправо.
 */
public class EnclosedUnitFactory extends UnitFactory {
    public TextureRegion bottomRegion;
    public TextureRegion sideRegion1, sideRegion2;

    public EnclosedUnitFactory(String name) {
        super(name);
        buildType = EnclosedUnitFactoryBuild::new;
    }

    @Override
    public void load() {
        super.load();

        bottomRegion = Core.atlas.find(name + "-bottom");
        sideRegion1 = Core.atlas.find(name + "-side1");
        sideRegion2 = Core.atlas.find(name + "-side2");
    }

    /**
     * Эти регионы нужны ванильной сборке иконки и ghost-конструкции.
     * Собранную иконку со стенками ниже генерирует createIcons().
     */
    @Override
    public TextureRegion[] icons() {
        return new TextureRegion[]{bottomRegion, outRegion, region, topRegion};
    }

    @Override
    public void createIcons(MultiPacker packer) {
        super.createIcons(packer);

        Pixmap icon = packer.get(bottomRegion).crop();
        Pixmap side1 = packer.get(sideRegion1).crop();
        Pixmap side2 = packer.get(sideRegion2).crop();

        try {
            icon.draw(packer.get(outRegion), true);
            icon.draw(packer.get(region), true);

            drawRotated(icon, side1, 1);
            drawRotated(icon, side2, 2);
            drawRotated(icon, side2, 3);

            icon.draw(packer.get(topRegion), true);
            Drawf.checkBleed(icon);

            // Дубликат того же имени и размера заменяет сгенерированный выше full-icon.
            packer.add(PageType.main, "block-" + name + "-full", icon);
        } finally {
            icon.dispose();
            side1.dispose();
            side2.dispose();
        }
    }

    /** Поворот полного холста на 90° против часовой стрелки за один шаг. */
    private static void drawRotated(Pixmap target, Pixmap source, int turns) {
        Pixmap current = source;
        Pixmap owned = null;

        for (int i = 0; i < (turns & 3); i++) {
            Pixmap next = new Pixmap(current.height, current.width);

            for (int y = 0; y < current.height; y++) {
                for (int x = 0; x < current.width; x++) {
                    // Pixmap: начало координат сверху слева, Y направлена вниз.
                    next.set(y, current.width - 1 - x, current.get(x, y));
                }
            }

            if (owned != null) owned.dispose();
            owned = next;
            current = next;
        }

        try {
            target.draw(current, (target.width - current.width) / 2, (target.height - current.height) / 2, true);
        } finally {
            if (owned != null) owned.dispose();
        }
    }

    @Override
    public void drawPlanRegion(BuildPlan plan, Eachable<BuildPlan> list) {
        float x = plan.drawx(), y = plan.drawy();
        int output = plan.rotation & 3;

        Draw.rect(bottomRegion, x, y);
        Draw.rect(outRegion, x, y, plan.rotation * 90f);
        Draw.rect(region, x, y);
        drawClosedSides(x, y, 1 << output);
        Draw.rect(topRegion, x, y);
    }

    /** Спрайты side1/side2 в исходном виде направлены вправо. */
    protected void drawClosedSides(float x, float y, int openMask) {
        for (int direction = 0; direction < 4; direction++) {
            if ((openMask & (1 << direction)) != 0) continue;

            TextureRegion side = direction < 2 ? sideRegion1 : sideRegion2;
            Draw.rect(side, x, y, direction * 90f);
        }
    }

    public class EnclosedUnitFactoryBuild extends UnitFactoryBuild {
        @Override
        public void draw() {
            Draw.rect(bottomRegion, x, y);
            Draw.rect(outRegion, x, y, rotdeg());

            if (currentPlan != -1) {
                UnitPlan plan = plans.get(currentPlan);
                Draw.draw(Layer.blockOver, () ->
                        Drawf.construct(this, plan.unit, rotdeg() - 90f, progress / plan.time, speedScl, time)
                );
            }

            Draw.z(Layer.blockOver);
            payRotation = rotdeg();
            drawPayload();

            Draw.z(Layer.blockOver + 0.05f);
            Draw.rect(region, x, y);
            drawClosedSides(x, y, 1 << (rotation & 3));

            Draw.z(Layer.blockOver + 0.1f);
            Draw.rect(topRegion, x, y);
        }
    }
}