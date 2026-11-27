package ectotech.world.pressure.interfaces;

import arc.math.Mathf;
import ectotech.EctoVars;
import mindustry.gen.Building;

public interface PressurizedGate extends Pressurized {
    int pressureInputSide();
    int pressureOutputSide();
    float pressureInputModifier();
    float getOutputAirFraction();
    boolean isOverflowGate();
    float overflowStartingModifier();
    void initiatePressureTransfer(float delta);

    @Override
    default boolean explodesOnSuperCritical() {
        return false;
    }

    @Override
    default float pressureFlowScale() {
        Building build = self();

        if (!build.enabled || build.isPayload() || build.efficiency <= 0f || pressureFlow() >= 0f || pressure() <= EctoVars.defaultPressure) {
            return 0f;
        }

        float open = Mathf.clamp(getOutputAirFraction());
        float fullStep = -pressureFlow() * build.delta();
        if (open <= 0f || fullStep <= 0f) return 0f;

        float excess = pressure() - EctoVars.defaultPressure;
        return Math.min(build.efficiency * open, excess / fullStep);
    }

    @Override
    default boolean isPressureInputSide(int side) {
        return (side & 3) == pressureInputSide();
    }

    @Override
    default boolean isPressureOutputSide(int side) {
        return (side & 3) == pressureOutputSide();
    }

    @Override
    default void applyExternalPressureChange(float amount) {
        if (amount <= 0f) return;
        Building build = self();
        build.noSleep();
        float volume = build.block.size * build.block.size;
        pressureModule().applyPressureChange(amount / volume);
    }
}