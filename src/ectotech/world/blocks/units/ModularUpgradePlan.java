package ectotech.world.blocks.units;

import arc.struct.Seq;
import arc.util.Nullable;
import mindustry.type.ItemStack;
import mindustry.type.LiquidStack;
import mindustry.type.PayloadStack;
import mindustry.type.UnitType;
import mindustry.world.Block;

/**
 * Один переход модульного реконструктора: input -> output.
 * moduleTier:
 * 0 — модули не требуются;
 * 1 — для перехода нужен действующий модуль T4;
 * 2 — нужны действующие модули T4 и T5.
 * requirements — предметы, которые расходует центральный реконструктор при завершении перехода.
 * liquidRequirements — непрерывно потребляемые жидкости центрального реконструктора.
 * payloadRequirements — грузы-постройки, которые потребляет центральный реконструктор при завершении перехода. UnitPayload в требования не входит.
 */
public class ModularUpgradePlan extends UpgradePlan {
    /** Жидкостные требования центрального реконструктора, единиц за тик. */
    public LiquidStack[] liquidRequirements = LiquidStack.empty;

    /** Требования к грузам-постройкам центрального реконструктора. */
    public Seq<PayloadStack> payloadRequirements = new Seq<>();

    /** 0 — без модуля; 1 — T4; 2 — T4 + T5. */
    public int moduleTier;

    public ModularUpgradePlan(UnitType input, UnitType output) {
        super(input, output);
    }

    public ModularUpgradePlan(UnitType input, UnitType output, @Nullable ItemStack[] requirements) {
        super(input, output, requirements);
    }

    public ModularUpgradePlan(UnitType input, UnitType output, float time) {
        super(input, output, time);
    }

    public ModularUpgradePlan(UnitType input, UnitType output, float time, @Nullable ItemStack[] requirements) {
        super(input, output, time, requirements);
    }

    public ModularUpgradePlan(UnitType input, UnitType output, float time, @Nullable ItemStack[] requirements, float power) {
        super(input, output, time, requirements, power);
    }

    @Override
    public ModularUpgradePlan requirements(ItemStack... requirements) {
        super.requirements(requirements);
        return this;
    }

    @Override
    public ModularUpgradePlan time(float time) {
        super.time(time);
        return this;
    }

    @Override
    public ModularUpgradePlan power(float power) {
        super.power(power);
        return this;
    }

    /** Жидкости, которые потребляет сам центральный реконструктор. */
    public ModularUpgradePlan liquids(LiquidStack... requirements) {
        liquidRequirements = requirements == null
                ? LiquidStack.empty
                : requirements.clone();
        return this;
    }

    /** Грузы-постройки, которые потребляет центральный реконструктор. */
    public ModularUpgradePlan payloads(PayloadStack... requirements) {
        payloadRequirements.clear();

        if (requirements != null) {
            payloadRequirements.addAll(requirements);
        }

        return this;
    }

    public ModularUpgradePlan moduleTier(int tier) {
        moduleTier = tier;
        return this;
    }

    public boolean requiresModule(int tier) {
        return tier > 0 && moduleTier >= tier;
    }

    public void validate(String blockName) {
        if (moduleTier < 0 || moduleTier > 2) {
            throw new IllegalArgumentException(
                    blockName + ": moduleTier must be between 0 and 2: " + this
            );
        }

        if (liquidRequirements == null) {
            liquidRequirements = LiquidStack.empty;
        }

        for (LiquidStack stack : liquidRequirements) {
            if (stack == null || stack.liquid == null || !Float.isFinite(stack.amount) || stack.amount <= 0f) {
                throw new IllegalArgumentException(blockName + ": invalid liquid requirement in " + this);
            }
        }

        for (PayloadStack stack : payloadRequirements) {
            if (stack == null || !(stack.item instanceof Block) || stack.amount <= 0) {
                throw new IllegalArgumentException(blockName + ": payload requirements must be blocks " + "with positive amounts in " + this);
            }
        }
    }

    @Override
    public String toString() {
        return "ModularUpgradePlan{"
                + input.name
                + " -> "
                + output.name
                + ", moduleTier="
                + moduleTier
                + "}";
    }
}