package ectotech.world.blocks.pressure;

import arc.util.io.Reads;
import arc.util.io.Writes;
import ectotech.EctoVars;
import ectotech.world.geometry.BlockContactGeometry;
import ectotech.world.modules.PressureModule;
import ectotech.world.pressure.interfaces.Pressurized;
import ectotech.world.pressure.interfaces.PressurizedGate;
import ectotech.world.pressure.interfaces.PressurizedGenerator;
import mindustry.gen.Building;
import mindustry.ui.Bar;
import mindustry.world.blocks.production.GenericCrafter;

public class PressureGeneratorBlock extends GenericCrafter {
    public float pressureFlow = 1f / 60f;
    public float maxPressure = 5f;

    public float outflowTanhFactor;
    public float outflowExponentCoefficient;

    /** Минимальный чистый прирост внутреннего давления за тик для вращения винта. */
    public float minPressureGainToSpin = 0.005f;

    /** Минимальная фактическая передача давления за тик для вращения винта. */
    public float minPressureTransferToSpin = 0.005f;

    public PressureGeneratorBlock(String name) {
        super(name);
        rotate = true;
        drawArrow = true;
    }

    @Override
    public void init() {
        if (pressureFlow <= 0f || maxPressure <= EctoVars.absMinPressure) {
            throw new IllegalArgumentException(name + ": uncorrected pressure parameters.");
        }
        super.init();
    }

    @Override
    public void setBars() {
        super.setBars();
        addBar("pressure", (PressureGeneratorBuild b) -> new Bar(b::pressureBarText, b::pressureBarColor, b::pressureBarFraction));
    }


    public class PressureGeneratorBuild extends GenericCrafterBuild implements PressurizedGenerator {

        public transient float netPressureRate;
        public transient float transferredLastTick;

        @Override
        public Building self() {
            return this;
        }

        public PressureModule pressureModule = new PressureModule();
        public BlockContactGeometry outputConnections = new BlockContactGeometry();

        @Override
        public PressureModule pressureModule() {
            return pressureModule;
        }

        @Override
        public float pressureFlow() {
            return pressureFlow;
        }

        @Override
        public float maxPressure() {
            return maxPressure;
        }

        @Override
        public float outflowTanhFactor() {
            return outflowTanhFactor;
        }

        @Override
        public float outflowExponentCoefficient() {
            return outflowExponentCoefficient;
        }

        @Override
        public int pressureOutputSide() {
            return rotation;
        }

        @Override
        public void onProximityUpdate() {
            super.onProximityUpdate();
            outputConnections.rebuild(this, pressureOutputSide());
        }

        @Override
        public void applyExternalPressureChange(float change) {
            PressurizedGenerator.super.applyExternalPressureChange(change);
            if (change < 0f) transferredLastTick -= change;
        }

        @Override
        public void update() {
            netPressureRate = 0f;
            transferredLastTick = 0f;

            float before = pressure();
            updatePressure();
            if (dead()) return;

            super.update(); // consumption + updateTile → transfer
            if (dead()) return;

            if (delta() > 0f) {
                netPressureRate = (pressure() - before) / delta();
            }
            keepAwakeIfPressurized();
        }

        @Override
        public void updateTile() {
            super.updateTile();
            initiatePressureTransfer(delta());
        }

        @Override
        public boolean shouldConsume() {
            return super.shouldConsume() && !isPressureFull();
        }

        public void initiatePressureTransfer(float delta) {
            if (outputConnections.airFraction >= 1f) return;

            float available = pressure() - EctoVars.absMinPressure;
            if (available <= 0f) return;

            float desired = pressureFlow() * pressureFlowScale() * delta;
            float budget = Math.min(available, desired);
            if (budget <= 0f) return;

            for (int i = 0; i < outputConnections.ports.size; i++) {
                var port = outputConnections.ports.get(i);
                Building neighbour = port.building();

                if (!(neighbour instanceof Pressurized target) || target instanceof PressurizedGate || target instanceof PressurizedGenerator) {
                    continue;
                }

                float portShare = budget * port.fraction();
                if (portShare <= 0f) continue;

                target.applyExternalPressureChange(portShare);
                pressureModule().applyPressureChange(-portShare);

                transferredLastTick += portShare;
            }
        }

        @Override
        public boolean shouldAmbientSound() {
            return efficiency > 0f;
        }

        public boolean screwActive() {
            return enabled && (netPressureRate >= PressureGeneratorBlock.this.minPressureGainToSpin || transferredPressureRate() >= PressureGeneratorBlock.this.minPressureTransferToSpin);
        }

        public float transferredPressureRate() {
            float d = delta();
            return d <= 0f ? 0f : transferredLastTick / d;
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
