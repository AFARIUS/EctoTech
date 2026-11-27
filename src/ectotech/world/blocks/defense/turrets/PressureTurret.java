package ectotech.world.blocks.defense.turrets;

import arc.Core;
import arc.math.Mathf;
import arc.struct.ObjectMap;
import arc.util.Nullable;
import arc.util.Strings;
import arc.util.io.Reads;
import arc.util.io.Writes;
import ectotech.EctoVars;
import ectotech.world.modules.PressureModule;
import ectotech.world.pressure.interfaces.Pressurized;
import mindustry.ctype.UnlockableContent;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Building;
import mindustry.gen.Bullet;
import mindustry.logic.LAccess;
import mindustry.type.Item;
import mindustry.type.Liquid;
import mindustry.ui.Bar;
import mindustry.world.blocks.defense.turrets.Turret;
import mindustry.world.meta.Stat;
import mindustry.world.meta.StatValues;

/**
 * Турель на сжатом газе. Боезапас — внутреннее давление.
 * Накапливает chargePressure, затем стреляет без пауз, пока хватает на выстрел.
 * Жидкость необязательна: из ammoTypes выбирается усиленный вариант снаряда.
 */
public class PressureTurret extends Turret {
    /** Сухой залп. Обязателен. */
    public BulletType shootType;
    /** Жидкость → усиленный снаряд. Может быть пустой. */
    public ObjectMap<Liquid, BulletType> ammoTypes = new ObjectMap<>();

    /** Расход давления на выстрел, атм. */
    public float pressurePerShot = 1.2f;
    /** Избыток над атмосферным, при котором начинается залп, атм. */
    public float chargePressure = 6f;
    /** Расход жидкости на усиленный выстрел. */
    public float liquidPerShot = 1.5f;

    public float criticalPressure = 10f;
    public float superCriticalPressure = 14f;
    public float outflowTanhFactor = EctoVars.defaultTanhFactor;
    public float outflowExponentCoefficient = EctoVars.defaultExponentCoefficient;
    public boolean explodesOnSuperCritical = true;

    /** Скорость затухания вспышки окна после выстрела. */
    public float shootHeatFalloff = 1f / 25f;

    public PressureTurret(String name) {
        super(name);
        hasLiquids = true;
        liquidCapacity = 20f;
    }

    /** Формат: [жидкость1, снаряд1, жидкость2, снаряд2...] — как у ItemTurret/LiquidTurret. */
    public void ammo(Object... objects) {
        ammoTypes = ObjectMap.of(objects);
    }

    @Override
    public void init() {
        if (shootType == null) {
            throw new IllegalArgumentException(name + ": shootType is required.");
        }
        if (!(pressurePerShot > 0f) || chargePressure < pressurePerShot) {
            throw new IllegalArgumentException(name + ": need 0 < pressurePerShot <= chargePressure.");
        }
        if (criticalPressure <= EctoVars.defaultPressure || superCriticalPressure <= criticalPressure) {
            throw new IllegalArgumentException(name + ": need default < critical < superCritical.");
        }
        super.init();
    }

    @Override
    public void setStats() {
        super.setStats();

        ObjectMap<UnlockableContent, BulletType> all = new ObjectMap<>();
        all.put(this, shootType);
        for (var entry : ammoTypes) all.put(entry.key, entry.value);

        stats.add(Stat.ammo, StatValues.ammo(all, name));

        stats.remove(Stat.ammoUse);
        stats.add(Stat.ammoUse, table -> table.add(Core.bundle.format("stat.ectotech-pressurepershot", Strings.autoFixed(pressurePerShot, 2))));
    }

    @Override
    public void setBars() {
        super.setBars();
        addBar("pressure", (PressureTurretBuild b) -> new Bar(
                b::pressureBarText, b::pressureBarColor, b::pressureBarFraction));
    }

    public class PressureTurretBuild extends TurretBuild implements Pressurized {
        public PressureModule pressureModule = new PressureModule();

        /** true — идёт залп, false — накопление. Сохраняется. */
        public boolean discharging;
        /** Вспышка окна после выстрела, 0..1. */
        public transient float shootHeat;

        @Override public Building self() { return this; }
        @Override public PressureModule pressureModule() { return pressureModule; }
        @Override public float pressureFlow() { return 0f; }
        @Override public float criticalPressure() { return criticalPressure; }
        @Override public float superCriticalPressure() { return superCriticalPressure; }
        @Override public float outflowTanhFactor() { return outflowTanhFactor; }
        @Override public float outflowExponentCoefficient() { return outflowExponentCoefficient; }
        @Override public boolean explodesOnSuperCritical() { return explodesOnSuperCritical; }

        public float storedPressure() {
            return Math.max(pressure() - EctoVars.defaultPressure, 0f);
        }

        public boolean liquidReady() {
            if (liquidPerShot <= 0f) return false;
            Liquid current = liquids.current();
            return current != null && ammoTypes.containsKey(current) && liquids.get(current) >= liquidPerShot;
        }

        @Override
        public void update() {
            updatePressure();
            super.update();
            keepAwakeIfPressurized();
        }

        @Override
        public void updateTile() {
            if (dead()) return;

            float stored = storedPressure();
            if (discharging) {
                if (stored < pressurePerShot) discharging = false;
            } else if (stored >= chargePressure) {
                discharging = true;
            }

            shootHeat = Mathf.approachDelta(shootHeat, 0f, shootHeatFalloff);

            super.updateTile();
        }

        @Override
        public boolean hasAmmo() {
            return cheating() || (discharging && storedPressure() >= pressurePerShot);
        }

        @Override
        public BulletType peekAmmo() {
            return liquidReady() ? ammoTypes.get(liquids.current()) : shootType;
        }

        @Override
        public BulletType useAmmo() {
            BulletType type = peekAmmo();
            if (cheating()) return type;

            if (tryConsumePressure(pressurePerShot) && type != shootType) {
                liquids.remove(liquids.current(), liquidPerShot);
            }

            return type;
        }

        @Override
        public float getAmmoFraction() {
            return Mathf.clamp(storedPressure() / chargePressure);
        }

        @Override
        public UnlockableContent getAmmoContent() {
            return liquidReady() ? liquids.current() : block;
        }

        @Override
        protected void handleBullet(@Nullable Bullet bullet, float offsetX, float offsetY, float angleOffset) {
            super.handleBullet(bullet, offsetX, offsetY, angleOffset);
            shootHeat = 1f;
        }

        @Override
        public boolean acceptLiquid(Building source, Liquid liquid) {
            if (liquidPerShot <= 0f || !ammoTypes.containsKey(liquid)) return false;
            return liquids.current() == liquid || liquids.currentAmount() < 0.2f;
        }

        @Override
        public boolean acceptItem(Building source, Item item) {
            return false;
        }

        @Override
        public double sense(LAccess sensor) {
            return switch (sensor) {
                case ammo -> storedPressure();
                case ammoCapacity -> chargePressure;
                default -> super.sense(sensor);
            };
        }

        @Override
        public void write(Writes write) {
            super.write(write);
            writePressure(write);
            write.bool(discharging);
        }

        @Override
        public void read(Reads read, byte revision) {
            super.read(read, revision);
            readPressure(read, revision);
            discharging = read.bool();
        }
    }
}