package ectotech.world.blocks.pressure;

import arc.graphics.Color;
import arc.math.Mathf;
import arc.util.io.Reads;
import arc.util.io.Writes;
import ectotech.EctoVars;
import ectotech.content.EctoFx;
import ectotech.world.geometry.BlockContactGeometry;
import ectotech.world.meta.PressureOutFxGeometry;
import ectotech.world.modules.PressureModule;
import ectotech.world.pressure.interfaces.Pressurized;
import ectotech.world.pressure.interfaces.PressurizedGate;
import ectotech.world.pressure.interfaces.PressurizedGenerator;
import mindustry.entities.Effect;
import mindustry.gen.Building;
import mindustry.ui.Bar;
import mindustry.world.blocks.production.GenericCrafter;

public class PressureGateBlock extends GenericCrafter {

    public float pressureFlow = -1f / 60f;
    public float pressureInputModifier = 0.82f;
    public float criticalPressure;
    public float superCriticalPressure;
    public float outflowTanhFactor = EctoVars.defaultTanhFactor;
    public float outflowExponentCoefficient = EctoVars.defaultExponentCoefficient;
    public boolean requireFullInput = true;
    public boolean isOverflowGate;
    public float overflowStartingModifier = 0.9f;
    public boolean explodesOnSuperCritical;

    /** null — без выхлопного эффекта. Не мутировать после init(). */
    public PressureOutFxGeometry pressureOutConfig;
    public Color pressureOutColor = Color.valueOf("d8e0e3");
    /** Интервал между выбросами при полном выхлопе, тики. */
    public float pressureOutInterval = 5f;
    /** Выставляется в init(), а не в инициализаторе поля. */
    public Effect pressureOutEffect;

    public PressureGateBlock(String name) {
        super(name);
        rotate = true;
        drawArrow = true;
        buildType = PressureGateBuild::new;
    }

    @Override
    public void init() {
        if (!Float.isFinite(pressureFlow) || pressureFlow >= 0f) {
            throw new IllegalArgumentException(name + ": pressureFlow must be finite and negative.");
        }
        if (!Float.isFinite(pressureInputModifier) || pressureInputModifier <= 0f) {
            throw new IllegalArgumentException(name + ": pressureInputModifier must be positive.");
        }
        if (!Float.isFinite(criticalPressure) || criticalPressure <= EctoVars.defaultPressure || !Float.isFinite(superCriticalPressure) || superCriticalPressure <= criticalPressure) {
            throw new IllegalArgumentException(name + ": need default < critical < superCritical.");
        }
        if (!Float.isFinite(outflowTanhFactor) || outflowTanhFactor <= 0f || !Float.isFinite(outflowExponentCoefficient) || outflowExponentCoefficient <= 0f) {
            throw new IllegalArgumentException(name + ": invalid leakage parameters.");
        }
        if (isOverflowGate && (!Float.isFinite(overflowStartingModifier) || overflowStartingModifier < 0f || overflowStartingModifier >= 1f)) {
            throw new IllegalArgumentException(name + ": overflowStartingModifier in [0, 1).");
        }
        if (pressureOutConfig != null) {
            if (pressureOutInterval <= 0f) {
                throw new IllegalArgumentException(name + ": pressureOutInterval must be > 0.");
            }
            if (pressureOutEffect == null) {
                pressureOutEffect = EctoFx.pressureOut;
            }
        }
        super.init();
    }

    @Override
    public void setBars() {
        super.setBars();
        addBar("pressure", (PressureGateBuild b) -> new Bar(
                b::pressureBarText, b::pressureBarColor, b::pressureBarFraction
        ));
    }

    public class PressureGateBuild extends GenericCrafterBuild implements PressurizedGate {

        public transient float lastInputPressure;
        public transient float lastExhaustPressure;
        public transient float pressureOutTimer;

        public PressureModule pressureModule = new PressureModule();
        public BlockContactGeometry inputConnections = new BlockContactGeometry();
        public BlockContactGeometry outputConnections = new BlockContactGeometry();

        @Override public Building self() { return this; }
        @Override public PressureModule pressureModule() { return pressureModule; }
        @Override public float pressureFlow() { return pressureFlow; }
        @Override public float pressureInputModifier() { return pressureInputModifier; }
        @Override public float criticalPressure() { return criticalPressure; }
        @Override public float superCriticalPressure() { return superCriticalPressure; }
        @Override public float outflowTanhFactor() { return outflowTanhFactor; }
        @Override public float outflowExponentCoefficient() { return outflowExponentCoefficient; }
        @Override public int pressureInputSide() { return (rotation + 2) & 3; }
        @Override public int pressureOutputSide() { return rotation; }
        @Override public float getOutputAirFraction() { return outputConnections.airFraction; }
        @Override public boolean isOverflowGate() { return isOverflowGate; }
        @Override public float overflowStartingModifier() { return overflowStartingModifier; }

        @Override
        public void onProximityUpdate() {
            super.onProximityUpdate();
            inputConnections.rebuild(this, pressureInputSide());
            outputConnections.rebuild(this, pressureOutputSide());
        }

        @Override
        public boolean shouldConsume() {
            return super.shouldConsume() && !isPayload() && (hasTargets() || (pressure() > EctoVars.defaultPressure && getOutputAirFraction() > 0f));
        }

        @Override
        public void update() {
            lastInputPressure = 0f;
            lastExhaustPressure = 0f;

            // только принудительный сброс, без пассивной утечки
            lastExhaustPressure = computeForcedExhaust();
            updatePressure();
            spawnPressureOut();

            if (dead()) return;
            super.update();
            if (isValid()) keepAwakeIfPressurized();
        }

        @Override
        public void updateTile() {
            super.updateTile();
            if (efficiency > 0f) {
                initiatePressureTransfer(delta());
            }
        }

        /** Интенсивный forced-сброс за тик (атм). Та же логика, что pressureFlowScale. */
        protected float computeForcedExhaust() {
            if (!enabled || isPayload() || efficiency <= 0f || pressureFlow() >= 0f) return 0f;
            if (pressure() <= EctoVars.defaultPressure) return 0f;

            float open = Mathf.clamp(getOutputAirFraction());
            float fullStep = -pressureFlow() * delta();
            if (open <= 0f || fullStep <= 0f) return 0f;

            float excess = pressure() - EctoVars.defaultPressure;
            float scale = Math.min(efficiency * open, excess / fullStep);
            return fullStep * scale;
        }

        protected void spawnPressureOut() {
            if (pressureOutConfig == null || pressureOutEffect == null) return;

            float rate = exhaustFraction();
            if (rate <= 0.001f) {
                pressureOutTimer = 0f;
                return;
            }

            pressureOutTimer += delta() * rate;

            int guard = 0;
            while (pressureOutTimer >= pressureOutInterval && guard++ < 3) {
                pressureOutTimer -= pressureOutInterval;
                pressureOutEffect.at(x, y, rotdeg(), pressureOutColor, pressureOutConfig);
            }
        }

        @Override
        public void initiatePressureTransfer(float delta) {
            if (inputConnections.airFraction >= 1f) return;

            float request = -pressureFlow() * pressureInputModifier() * efficiency * delta;
            if (request <= 0f) return;

            for (int i = 0; i < inputConnections.ports.size; i++) {
                var port = inputConnections.ports.get(i);
                Building neighbour = port.building();

                if (!(neighbour instanceof Pressurized source)
                        || source instanceof PressurizedGate
                        || (source instanceof PressurizedGenerator gen
                        && port.targetSide() != gen.pressureOutputSide())) {
                    continue;
                }

                float coefficient = isOverflowGate() ? calculateOverflowCoefficient(source) : 1f;
                float portRequest = request * port.fraction() * coefficient;
                if (portRequest <= 0f) continue;

                float before = source.pressure();
                float available = Math.max(before - EctoVars.absMinPressure, 0f);
                float amount = Math.min(portRequest,
                        available * neighbour.block.size * neighbour.block.size);
                if (amount <= 0f) continue;

                source.applyExternalPressureChange(-amount);

                float taken = Math.max(before - source.pressure(), 0f) * neighbour.block.size * neighbour.block.size;
                if (taken > 0f) {
                    float beforeSelf = pressure();
                    applyExternalPressureChange(taken);
                    lastInputPressure += Math.max(pressure() - beforeSelf, 0f);
                }
            }
        }

        private float calculateOverflowCoefficient(Pressurized target) {
            float crit = target.criticalPressure();
            if (!Float.isFinite(crit) || crit == Float.MAX_VALUE) return 0f;
            float start = crit * overflowStartingModifier();
            float p = target.pressure();
            if (p <= start) return 0f;
            if (p >= crit) return 1f;
            return (p - start) / (crit - start);
        }

        private boolean hasTargets() {
            if (inputConnections.airFraction >= 1f) return false;

            int contacts = 0;
            boolean hasPressure = false;

            for (int i = 0; i < inputConnections.ports.size; i++) {
                var port = inputConnections.ports.get(i);
                Building neighbour = port.building();

                if (!(neighbour instanceof Pressurized source)
                        || source instanceof PressurizedGate
                        || (source instanceof PressurizedGenerator gen
                        && port.targetSide() != gen.pressureOutputSide())) {
                    continue;
                }

                contacts += port.contactTilesCount();
                if (source.pressure() > EctoVars.absMinPressure
                        && (!isOverflowGate() || calculateOverflowCoefficient(source) > 0f)) {
                    hasPressure = true;
                }
            }
            return hasPressure && (!requireFullInput || contacts >= block.size);
        }

        public float inputFraction() {
            float volume = block.size * block.size;
            float nominal = -pressureFlow() * pressureInputModifier() * efficiency * delta() / volume;
            return nominal <= 0f ? 0f : Mathf.clamp(lastInputPressure / nominal);
        }

        public float exhaustFraction() {
            float nominal = -pressureFlow() * delta();
            return nominal <= 0f ? 0f : Mathf.clamp(lastExhaustPressure / nominal);
        }

        public float flowFraction() {
            return Math.max(inputFraction(), exhaustFraction());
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