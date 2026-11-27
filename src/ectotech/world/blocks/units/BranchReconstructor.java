package ectotech.world.blocks.units;

import arc.Events;
import arc.Graphics.Cursor;
import arc.Graphics.Cursor.SystemCursor;
import arc.math.Mathf;
import arc.scene.ui.ButtonGroup;
import arc.scene.ui.ImageButton;
import arc.scene.ui.layout.Table;
import arc.struct.ObjectMap;
import arc.struct.Seq;
import arc.util.Nullable;
import arc.util.io.Reads;
import arc.util.io.Writes;
import ectotech.world.meta.EctoStatValues;
import mindustry.ai.UnitCommand;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.game.EventType;
import mindustry.game.EventType.UnitCreateEvent;
import mindustry.gen.Building;
import mindustry.gen.Icon;
import mindustry.gen.Player;
import mindustry.type.Item;
import mindustry.type.ItemStack;
import mindustry.type.UnitType;
import mindustry.ui.Styles;
import mindustry.world.blocks.ItemSelection;
import mindustry.world.blocks.payloads.Payload;
import mindustry.world.blocks.payloads.UnitPayload;
import mindustry.world.consumers.ConsumeItemDynamic;
import mindustry.world.meta.Stat;

import static mindustry.Vars.*;

/**
 * Реконструктор, у которого один входной юнит может иметь несколько выходных.
 * Конфиги: UnitCommand (унаследован) — стартовая команда; UnitType / Integer — выбор ветки; Object[] — составной для копирования.
 */
public class BranchReconstructor extends EnclosedReconstructor {
    /** Заполняется в контенте через plans.addAll(...). Родительский upgrades синхронизируется в init(). */
    public Seq<UpgradePlan> plans = new Seq<>();

    /** Используется, когда plan.requirements == null. */
    public ItemStack[] defaultRequirements = {};
    /** Разрешать ли выбор стартовой команды. */
    public boolean commandConfigurable = true;

    protected ObjectMap<UnitType, Seq<UpgradePlan>> byInput = new ObjectMap<>();

    public BranchReconstructor(String name) {
        super(name);
        buildType = BranchReconstructorBuild::new;

        config(UnitType.class, BranchReconstructorBuild::selectOutput);
        config(Integer.class, BranchReconstructorBuild::selectPlan);

        config(Object[].class, (BranchReconstructorBuild b, Object[] objs) -> {
            for(Object o : objs){
                if(o instanceof UnitCommand cmd) b.command = cmd;
                else if(o instanceof Integer index) b.selectPlan(index);
            }
        });

        configClear((BranchReconstructorBuild b) -> {
            b.command = null;
            b.selections.clear();
        });
    }

    public void addUpgrade(UpgradePlan plan){
        plans.add(plan);
    }

    @Override
    public void addUpgrade(UnitType from, UnitType to){
        plans.add(new UpgradePlan(from, to));
    }

    @Override
    public void init(){
        byInput.clear();
        upgrades.clear();

        for (var plan : plans) {
            byInput.get(plan.input, Seq::new).add(plan);
            upgrades.add(new UnitType[]{plan.input, plan.output});
        }

        if (!consumeBuilder.contains(c -> c instanceof ConsumeItemDynamic)) {
            consume(new ConsumeItemDynamic(BranchReconstructorBuild::requirements));
        }

        float baseUsage = defaultPowerConsumption();

        if(consPower != null || plans.contains(p -> p.resolvePower(0f) > 0f)) {
            var dynamicPower = consumePowerDynamic((BranchReconstructorBuild b) -> b.shouldConsume() ? b.powerUse() : 0f);
            dynamicPower.usage = baseUsage;
        }

        super.init();
    }

    public float defaultPowerConsumption() {
        return consPower == null ? 0f : consPower.usage;
    }


    @Override
    public void initCapacities(){
        super.initCapacities();

        for(ItemStack stack : defaultRequirements){
            capacities[stack.item.id] = Math.max(capacities[stack.item.id], stack.amount * 2);
            itemCapacity = Math.max(itemCapacity, stack.amount * 2);
        }
        for(var plan : plans){
            if(plan.requirements == null) continue;
            for(ItemStack stack : plan.requirements){
                capacities[stack.item.id] = Math.max(capacities[stack.item.id], stack.amount * 2);
                itemCapacity = Math.max(itemCapacity, stack.amount * 2);
            }
        }
    }

    @Override
    public void setStats(){
        super.setStats();

        stats.remove(Stat.output);
        stats.remove(Stat.productionTime);
        stats.add(Stat.output, EctoStatValues.upgradePlans(plans, constructTime, defaultRequirements, defaultPowerConsumption()));
    }

    public class BranchReconstructorBuild extends EnclosedReconstructorBuild {
        /** Выбранный выход для каждого входного типа. */
        public ObjectMap<UnitType, UnitType> selections = new ObjectMap<>();

        /** Ванильное поле constructing package-private, держим своё. */
        protected boolean constructingCache;

        /** План, под который накоплен progress. При смене плана прогресс сбрасывается. */
        protected transient @Nullable UpgradePlan lastPlan;

        /** Правила контента: баны и исследования. Ресурсы и энергия не учитываются. */
        protected boolean allowedByRules(UpgradePlan plan) {
            return !plan.input.isBanned() && plan.valid(team);
        }

        /** Можно ли выполнить переход в этой постройке. Наследники добавляют свои условия. */
        protected boolean isRecipeAvailable(UpgradePlan plan) {
            return allowedByRules(plan);
        }

        public @Nullable UpgradePlan currentPlan() {
            return payload == null ? null : plan(payload.unit.type);
        }

        /** Выбор игрока, если он доступен; иначе первый доступный план; иначе null. */
        public @Nullable UpgradePlan plan(UnitType input) {
            Seq<UpgradePlan> options = byInput.get(input);
            if (options == null) return null;

            UnitType preferred = selections.get(input);
            UpgradePlan first = null;

            for (UpgradePlan candidate : options) {
                if (!isRecipeAvailable(candidate)) continue;
                if (candidate.output == preferred) return candidate;
                if (first == null) first = candidate;
            }

            return first;
        }

        @Override
        public @Nullable UnitType upgrade(UnitType input) {
            UpgradePlan plan = plan(input);
            return plan == null ? null : plan.output;
        }

        public float constructTime() {
            UpgradePlan plan = currentPlan();
            return plan == null ? constructTime : plan.resolveTime(constructTime);
        }

        public ItemStack[] requirements() {
            UpgradePlan plan = currentPlan();
            return plan == null ? ItemStack.empty : plan.resolveRequirements(defaultRequirements);
        }

        public float powerUse() {
            UpgradePlan plan = currentPlan();
            return plan == null ? 0f : plan.resolvePower(defaultPowerConsumption());
        }

        @Override
        public float fraction() {
            return progress / Math.max(constructTime(), 1f);
        }

        public void selectPlan(int index) {
            if (index < 0 || index >= plans.size) return;

            UpgradePlan selected = plans.get(index);
            if (allowedByRules(selected)) {
                // Прогресс сбросит updateTile(), если фактический план изменится.
                selections.put(selected.input, selected.output);
            }
        }

        public void selectOutput(UnitType output) {
            Seq<UpgradePlan> options = payload == null ? plans : byInput.get(payload.unit.type);
            if (options == null) return;

            UpgradePlan selected = options.find(p -> p.output == output && allowedByRules(p));
            if (selected != null) selectPlan(plans.indexOf(selected, true));
        }

        public boolean canSelectOutput() {
            if (payload == null) return false;

            Seq<UpgradePlan> options = byInput.get(payload.unit.type);
            return options != null && options.contains(this::allowedByRules);
        }

        @Override
        public boolean canSetCommand() {
            UnitType output = unit();
            return commandConfigurable && output != null && output.allowChangeCommands && output.commands.size > 1;
        }

        public boolean hasConfigurationOptions() {
            return payload != null && (canSelectOutput() || canSetCommand());
        }

        @Override
        public boolean shouldShowConfigure(Player player) {
            return player != null && interactable(player.team()) && hasConfigurationOptions();
        }

        @Override
        public Cursor getCursor() {
            return shouldShowConfigure(player) ? SystemCursor.hand : SystemCursor.arrow;
        }

        @Override
        public boolean shouldHideConfigure(Player player) {
            return !shouldShowConfigure(player);
        }

        @Override
        public void buildConfiguration(Table table) {
            if (payload == null) {
                deselect();
                return;
            }

            if (canSelectOutput()) {
                Seq<UnitType> outputs = byInput.get(payload.unit.type).select(this::allowedByRules).map(p -> p.output);

                table.table(sel -> ItemSelection.buildTable(BranchReconstructor.this, sel, outputs,
                        () -> {
                            UpgradePlan plan = currentPlan();
                            return plan == null ? null : plan.output;
                        },
                        out -> {
                            if (out != null) configure(out);
                        },
                        false, selectionRows, selectionColumns
                )).row();
            }

            if (commandConfigurable) {
                table.table(Styles.black6, cmd -> {
                    UnitType[] last = {null};
                    cmd.update(() -> {
                        UnitType cur = unit();
                        if (cur != last[0]) {
                            last[0] = cur;
                            rebuildCommands(cmd, cur);
                            table.pack();
                        }
                    });
                });
            }
        }

        protected void rebuildCommands(Table table, @Nullable UnitType unit) {
            table.clearChildren();
            if (unit == null || unit.commands.size <= 1 || !unit.allowChangeCommands) return;

            var group = new ButtonGroup<ImageButton>();
            group.setMinCheckCount(0);
            int i = 0;

            for (var item : unit.commands) {
                ImageButton button = table.button(item.getIcon(), Styles.clearNoneTogglei, 40f, () -> {
                    configure(item);
                    deselect();
                }).tooltip(item.localized()).group(group).get();

                button.update(() -> button.setChecked(command == item || (command == null && unit.defaultCommand == item)));

                if (++i % 4 == 0) table.row();
            }
        }

        @Override
        public boolean acceptItem(Building source, Item item) {
            if (payload == null) {
                return capacities[item.id] > 0 && items.get(item) < getMaximumAccepted(item);
            }

            for (ItemStack stack : requirements()) {
                if (stack.item == item) return items.get(item) < getMaximumAccepted(item);
            }

            return false;
        }

        /** Ванильные проверки + подсказка, почему юнит не принят. */
        @Override
        public boolean acceptPayload(Building source, Payload incoming) {
            if (super.acceptPayload(source, incoming)) return true;

            if (payload == null && incoming instanceof UnitPayload pay && relativeTo(source) != rotation) {
                showRejectReason(pay);
            }

            return false;
        }

        protected void showRejectReason(UnitPayload pay) {
            Seq<UpgradePlan> options = byInput.get(pay.unit.type);
            if (options == null || options.isEmpty()) return;

            if (pay.unit.type.isBanned() || !options.contains(p -> !p.output.isBanned())) {
                pay.showOverlay(Icon.cancel);
            } else if (!options.contains(this::allowedByRules)) {
                pay.showOverlay(Icon.tree);
                Events.fire(EventType.Trigger.cannotUpgrade);
            }
        }

        @Override
        public boolean shouldConsume() {
            return constructingCache && enabled && team.activateUnitFactories();
        }

        @Override
        public void updateTile() {
            constructingCache = constructing();
            boolean valid = false;

            UpgradePlan plan = currentPlan();
            if (plan != lastPlan) {
                progress = 0f;
                lastPlan = plan;
            }

            if (payload != null) {
                if (plan == null) {
                    moveOutPayload();
                } else if (moveInPayload()) {
                    if (efficiency > 0f) {
                        valid = true;
                        progress += edelta() * state.rules.unitBuildSpeed(team);
                    }

                    if (progress >= constructTime()) {
                        consume();
                        payload.unit = plan.output.create(payload.unit.team());

                        if (payload.unit.isCommandable()) {
                            if (commandPos != null) {
                                payload.unit.command().commandPosition(commandPos);
                            }

                            payload.unit.command().command(command == null && payload.unit.type.defaultCommand != null
                                    ? payload.unit.type.defaultCommand
                                    : command);
                        }

                        createSound.at(this, 1f + Mathf.range(0.06f), createSoundVolume);
                        progress %= 1f;
                        Effect.shake(2f, 3f, this);
                        Fx.producesmoke.at(this);
                        Events.fire(new UnitCreateEvent(payload.unit, this));
                    }
                }
            }

            speedScl = Mathf.lerpDelta(speedScl, Mathf.num(valid), 0.05f);
            time += edelta() * speedScl * state.rules.unitBuildSpeed(team);
        }

        /** Для копирования/схем: [команда?, индексы выбранных планов...]. */
        @Override
        public Object config() {
            Seq<Object> out = new Seq<>();
            if(command != null) out.add(command);
            for (var e : selections) {
                int idx = plans.indexOf(p -> p.input == e.key && p.output == e.value);
                if(idx != -1) out.add(idx);
            }
            return out.isEmpty() ? null : out.toArray(Object.class);
        }

        @Override
        public byte version(){
            return 4;
        }

        @Override
        public void write(Writes write){
            super.write(write);

            write.s(selections.size);
            for (var e : selections) {
                write.s(e.key.id);
                write.s(e.value.id);
            }
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);

            if (revision >= 4) {
                int amount = read.s();
                for (int i = 0; i < amount; i++) {
                    UnitType key = content.unit(read.s());
                    UnitType val = content.unit(read.s());
                    if (key != null && val != null) {
                        var list = byInput.get(key);
                        if (list != null && list.contains(p -> p.output == val)) selections.put(key, val);
                    }
                }
            }
        }
    }
}