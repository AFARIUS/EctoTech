package ectotech.world.blocks.distribution;

import arc.util.io.Reads;
import arc.util.io.Writes;
import ectotech.world.modules.PressureModule;
import ectotech.world.pressure.interfaces.PressureConsumer;
import ectotech.world.pressure.interfaces.PressurizedNetworkMember;
import ectotech.world.pressure.utils.PressureNetworkTypes;
import mindustry.gen.Building;
import mindustry.ui.Bar;
import mindustry.world.blocks.distribution.DirectionalUnloader;

/**
 * DirectionalUnloader с поддержкой давления.
 * Логика разгрузки ванильная; скорость умножается на pressureEfficiency().
 * В сети давления — концевое звено: давление выводится только вперёд.
 */
public class PneumaticDuctUnloader extends DirectionalUnloader {

    public float operatingPressure = 1f;
    public float thresholdPressure = 2.8f;

    public boolean isPressureRequired = false;

    public float minEfficiencyCoeff = 1f;
    public float maxEfficiencyCoeff = 1f;

    public float outflowTanhFactor = 1000f;
    public float outflowExponentCoefficient = 1f;

    public float criticalPressure = Float.MAX_VALUE;
    public float superCriticalPressure = Float.MAX_VALUE;

    public final float pressureFlow = 0f;

    public boolean explodesOnSuperCritical = true;

    public PneumaticDuctUnloader(String name) {
        super(name);
        sync = true;
    }

    @Override
    public void setBars() {
        super.setBars();
        addBar("pressure", (PneumaticDuctUnloaderBuild b) -> new Bar(
                b::pressureBarText,
                b::pressureBarColor,
                b::pressureBarFraction
        ));
    }

    public class PneumaticDuctUnloaderBuild extends DirectionalUnloaderBuild implements PressureConsumer, PressurizedNetworkMember {

        public PressureModule pressureModule = new PressureModule();

        @Override public Building self() { return this; }
        @Override public PressureModule pressureModule() { return pressureModule; }

        @Override public float operatingPressure() { return operatingPressure; }
        @Override public float thresholdPressure() { return thresholdPressure; }
        @Override public boolean isPressureRequired() { return isPressureRequired; }
        @Override public float minEfficiencyCoeff() { return minEfficiencyCoeff; }
        @Override public float maxEfficiencyCoeff() { return maxEfficiencyCoeff; }

        @Override public float outflowTanhFactor() { return outflowTanhFactor; }
        @Override public float outflowExponentCoefficient() { return outflowExponentCoefficient; }

        @Override public float criticalPressure() { return criticalPressure; }
        @Override public float superCriticalPressure() { return superCriticalPressure; }

        @Override public float pressureFlow() { return pressureFlow; }
        @Override public boolean explodesOnSuperCritical() { return explodesOnSuperCritical; }

        @Override public String pressureNetworkType() { return PressureNetworkTypes.PneumaticDuctsNetwork; }

        @Override
        public boolean canPressureOutputTo(Building target, int side) {
            return side == rotation;
        }

        @Override
        public boolean canPressureInputFrom(Building source, int side) {
            return false;
        }

        @Override
        public void update() {
            updatePressure();
            super.update();
            keepAwakeIfPressurized();
        }

        @Override
        public boolean shouldConsume() {
            return super.shouldConsume() && (!isPressureRequired() || pressureEfficiency() > 0f);
        }

        @Override
        public float efficiencyScale() {
            return super.efficiencyScale() * pressureEfficiency();
        }

        @Override
        public void onProximityUpdate() {
            super.onProximityUpdate();
            rebuildNetwork();
        }

        @Override
        public void onRemoved() {
            super.onRemoved();
            disconnectNetwork();
        }

        @Override
        public void write(Writes write) {
            super.write(write);
            writePressure(write);
        }

        @Override
        public void read(Reads read, byte revision) {
            super.read(read, revision);
            readPressure(read, revision);
        }
    }
}