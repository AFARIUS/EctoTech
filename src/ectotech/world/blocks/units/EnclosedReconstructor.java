package ectotech.world.blocks.units;

import arc.Core;
import arc.graphics.Pixmap;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.util.Eachable;
import mindustry.entities.units.BuildPlan;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.MultiPacker;
import mindustry.graphics.MultiPacker.PageType;
import mindustry.world.blocks.units.Reconstructor;

/**
 * Reconstructor:
 * bottom → in/out → payload/анимация → корпус и закрытые стороны → top.
 * Ориентация исходных спрайтов:
 * -in смотрит влево (ванильная ориентация);
 * -out, -side1 и -side2 смотрят вправо.
 */
public class EnclosedReconstructor extends Reconstructor {
    public TextureRegion bottomRegion;
    public TextureRegion sideRegion1, sideRegion2;

    public EnclosedReconstructor(String name) {
        super(name);
        buildType = EnclosedReconstructorBuild::new;
    }

    @Override
    public void load() {
        super.load();

        bottomRegion = Core.atlas.find(name + "-bottom");
        sideRegion1 = Core.atlas.find(name + "-side1");
        sideRegion2 = Core.atlas.find(name + "-side2");
    }

    @Override
    public TextureRegion[] icons() {
        // -in базово влево, -out базово вправо.
        return new TextureRegion[]{
                bottomRegion, inRegion, outRegion, region, topRegion
        };
    }

    @Override
    public void createIcons(MultiPacker packer) {
        super.createIcons(packer);

        Pixmap icon = packer.get(bottomRegion).crop();
        Pixmap side1 = packer.get(sideRegion1).crop();
        Pixmap side2 = packer.get(sideRegion2).crop();

        try {
            // Иконка показывает прямой проход: вход слева, выход справа.
            icon.draw(packer.get(inRegion), true);
            icon.draw(packer.get(outRegion), true);
            icon.draw(packer.get(region), true);

            // Открыты лево и право. Закрыты верх и низ:
            drawRotated(icon, side1, 1); // верх
            drawRotated(icon, side2, 3); // низ

            icon.draw(packer.get(topRegion), true);
            Drawf.checkBleed(icon);

            packer.add(PageType.main, "block-" + name + "-full", icon);
        } finally {
            icon.dispose();
            side1.dispose();
            side2.dispose();
        }
    }

    private static void drawRotated(Pixmap target, Pixmap source, int turns) {
        Pixmap current = source;
        Pixmap owned = null;

        for (int i = 0; i < (turns & 3); i++) {
            Pixmap next = new Pixmap(current.height, current.width);

            for (int y = 0; y < current.height; y++) {
                for (int x = 0; x < current.width; x++) {
                    next.set(y, current.width - 1 - x, current.get(x, y));
                }
            }

            if (owned != null) owned.dispose();
            owned = next;
            current = next;
        }

        try {
            target.draw(
                    current,
                    (target.width - current.width) / 2,
                    (target.height - current.height) / 2,
                    true
            );
        } finally {
            if (owned != null) owned.dispose();
        }
    }

    @Override
    public void drawPlanRegion(BuildPlan plan, Eachable<BuildPlan> list) {
        float x = plan.drawx(), y = plan.drawy();
        int output = plan.rotation & 3;
        int input = (output + 2) & 3;

        Draw.rect(bottomRegion, x, y);

        // Как в ванильном Reconstructor: вход сзади, выход вперёд.
        Draw.rect(inRegion, x, y, plan.rotation * 90f);
        Draw.rect(outRegion, x, y, plan.rotation * 90f);

        Draw.rect(region, x, y);
        drawClosedSides(x, y, (1 << input) | (1 << output));
        Draw.rect(topRegion, x, y);
    }

    /** Side-спрайты базово направлены вправо. */
    protected void drawClosedSides(float x, float y, int openMask) {
        for (int direction = 0; direction < 4; direction++) {
            if ((openMask & (1 << direction)) != 0) continue;

            TextureRegion side = direction < 2 ? sideRegion1 : sideRegion2;
            Draw.rect(side, x, y, direction * 90f);
        }
    }

    public class EnclosedReconstructorBuild extends ReconstructorBuild {
        /**
         * Выход открыт по rotation.
         * Входы открыты на сторонах с ванильным payload-подключением.
         * Если подключений нет, остаётся вход сзади, как в vanilla.
         */
        protected int openMask() {
            int output = rotation & 3;
            int mask = 1 << output;
            boolean hasInput = false;

            for (int direction = 0; direction < 4; direction++) {
                if (direction != output && blends(direction)) {
                    mask |= 1 << direction;
                    hasInput = true;
                }
            }

            if (!hasInput) {
                mask |= 1 << ((output + 2) & 3);
            }

            return mask;
        }

        @Override
        public void draw() {
            int output = rotation & 3;
            int mask = openMask();

            Draw.rect(bottomRegion, x, y);

            for (int direction = 0; direction < 4; direction++) {
                if (direction != output && (mask & (1 << direction)) != 0) {
                    Draw.rect(inRegion, x, y, direction * 90f - 180f);
                }
            }

            Draw.rect(outRegion, x, y, rotdeg());

            if (constructing() && hasArrived()) {
                float fraction = Mathf.clamp(fraction());

                Draw.draw(Layer.blockOver, () -> {
                    Draw.alpha(1f - fraction);
                    Draw.rect(payload.unit.type.fullIcon, x, y, payload.rotation() - 90f);
                    Draw.reset();

                    Drawf.construct(this, upgrade(payload.unit.type), payload.rotation() - 90f, fraction, speedScl, time);
                });
            } else {
                Draw.z(Layer.blockOver);
                drawPayload();
            }

            Draw.z(Layer.blockOver + 0.05f);
            Draw.rect(region, x, y);
            drawClosedSides(x, y, mask);

            Draw.z(Layer.blockOver + 0.1f);
            Draw.rect(topRegion, x, y);
        }
    }
}