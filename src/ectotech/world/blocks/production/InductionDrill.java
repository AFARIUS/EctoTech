package ectotech.world.blocks.production;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.util.Strings;
import ectotech.world.meta.EctoStatValues;
import ectotech.world.meta.EctoStats;
import mindustry.graphics.Pal;
import mindustry.ui.Bar;
import mindustry.world.blocks.production.Drill;

public class InductionDrill extends Drill {
    /**
     * Минимальная доля запрошенного питания.
     * При power.status < minPowerRequirement добыча останавливается.
     * При равенстве порогу добыча разрешена.
     */
    public float minPowerRequirement = 0.75f;

    public TextureRegion bottomRegion;

    public InductionDrill(String name) {
        super(name);
    }

    @Override
    public void load() {
        super.load();

        bottomRegion = Core.atlas.find(name + "-bottom");
    }

    @Override
    public void init() {
        super.init();

        if (consPower == null || consPower.buffered || consPower.usage <= 0f) {
            throw new IllegalStateException("[EctoTech] " + name + " requires consumePower(>0).");
        }

        if (!Float.isFinite(minPowerRequirement) || minPowerRequirement <= 0f || minPowerRequirement > 1f) {
            throw new IllegalStateException("[EctoTech] " + name + ": minPowerRequirement must be in 0..1 (includes 1)");
        }
    }

    @Override
    public void setStats() {
        super.setStats();

        stats.add(EctoStats.minPowerSatisfaction, EctoStatValues.inductionPower(minPowerRequirement));
    }

    @Override
    public void setBars() {
        super.setBars();

        addBar("induction-power", (InductionDrillBuild build) -> new Bar(
                () -> Core.bundle.format("bar.ectotech-induction-power", Strings.autoFixed(build.power == null ? 0f : build.power.status * 100f, 0)),
                () -> build.power != null && build.power.status >= minPowerRequirement ? Pal.powerBar : Color.scarlet,
                () -> build.power == null ? 0f : Mathf.clamp(build.power.status)
        ));
    }

    @Override
    public TextureRegion[] icons() {
        return new TextureRegion[]{bottomRegion, region, rotatorRegion, topRegion};
    }

    public class InductionDrillBuild extends DrillBuild {
        @Override
        public void updateEfficiencyMultiplier() {
            super.updateEfficiencyMultiplier();

            // Не проверяем efficiency или optionalEfficiency: ускоритель
            // не должен заменять недостаток питания.
            if (!cheating() && (power == null || power.status < minPowerRequirement)) {
                efficiency = 0f;
                optionalEfficiency = 0f;
            }

            // shouldConsumePower и shouldConsume() намеренно не трогаем:
            // сеть продолжает учитывать потребность бура.
        }

        @Override
        public void draw() {

            if (bottomRegion != null && bottomRegion.found()) {
                Draw.rect(bottomRegion, x, y);
            }

            super.draw();
        }
    }
}