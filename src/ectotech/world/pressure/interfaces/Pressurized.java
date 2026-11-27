package ectotech.world.pressure.interfaces;

import arc.graphics.Color;
import arc.math.Mathf;
import arc.util.Strings;
import arc.util.io.Reads;
import arc.util.io.Writes;
import ectotech.EctoVars;
import ectotech.world.modules.PressureModule;
import mindustry.content.Fx;
import mindustry.entities.Damage;
import mindustry.gen.Building;
import mindustry.graphics.Pal;

import static arc.Core.bundle;

public interface Pressurized {

    Building self();

    PressureModule pressureModule();

    default float pressure(){
        return pressureModule().pressure;
    }

    float outflowTanhFactor();
    float outflowExponentCoefficient();

    float criticalPressure();
    float superCriticalPressure();

    float pressureFlow();

    boolean explodesOnSuperCritical();

    /** Главный метод тика - вызывать из updateTile() */
    default void updatePressure() {
        pressureModule().update(this);
    }

    default void keepAwakeIfPressurized() {
        if (!Mathf.equal(pressureModule().pressure, EctoVars.defaultPressure, 0.001f)) self().noSleep();
    }

    /** for turrets: amount — расход сверх атмосферного */
    default boolean tryConsumePressure(float amount) {
        if (pressure() - EctoVars.defaultPressure >= amount) {
            pressureModule().applyPressureChange(-amount);
            self().noSleep();
            return true;
        }
        return false;
    }

    /** Текущая эффективность от давления */
    default float pressureEfficiency() {
        return pressureModule().efficiency;
    }

    default float pressureFlowScale() {
        return self().efficiency;
    }

    /** Внешнее изменение давления (от нагнетателя/клапана) */
    default void applyExternalPressureChange(float pressureChange) {
        self().noSleep();
        pressureModule().applyPressureChange(pressureChange / (self().block.size * self().block.size));
    }

    /** Является ли ключевой стороной для подвода давления */
    default boolean isPressureInputSide(int side) { return true; }

    /** Является ли ключевой стороной для отвода давления */
    default boolean isPressureOutputSide(int side) {
        return true;
    }

    /** Вызывается при критическом давлении */
    default void onPressureCritical() {}

    /** Вызывается при сверхкритическом давлении */
    default void onPressureSuperCritical() {
        Building self = self();
        if (explodesOnSuperCritical()) {
            Damage.damage(self.x, self.y, 80f, 500f);
            Fx.explosion.at(self.x, self.y);
        }
        self.kill();
    }

    // СЕРИАЛИЗАЦИЯ

    default void writePressure(Writes write) {
        write.f(pressureModule().pressure);
    }

    default void readPressure(Reads read, byte revision) {
        pressureModule().pressure = read.f();
    }

    //UI

    /** Текст для бара давления */
    default String pressureBarText() {
        return bundle.format("bar.ectotech-pressurepercent", Strings.fixed(pressure(), pressure() >= 1f ? 1 : 3), Strings.fixed(pressureBarFraction() * 100f, 0));
    }

    /** Заполненность бара (0..1) */
    default float pressureBarFraction() {
        return Math.min(pressure() / superCriticalPressure(), 1.0f);
    }

    /** Цвет бара */
    default Color pressureBarColor() {
        if (pressure() >= superCriticalPressure() * 0.9f) return Color.scarlet;
        if (pressure() >= criticalPressure()) return Color.orange;
        if (Math.abs(pressure() - 1.0f) < 0.2f) return Pal.darkerGray;
        return EctoVars.defaultPressureBarColor;
    }
}