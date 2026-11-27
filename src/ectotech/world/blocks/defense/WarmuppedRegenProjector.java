package ectotech.world.blocks.defense;

import arc.math.Mathf;
import arc.util.Eachable;
import arc.util.Tmp;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.entities.units.BuildPlan;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.graphics.Drawf;
import mindustry.logic.Ranged;
import mindustry.world.blocks.defense.RegenProjector;
import mindustry.world.consumers.Consume;
import mindustry.world.consumers.ConsumeItems;
import mindustry.world.meta.Stat;
import mindustry.world.meta.StatUnit;
import mindustry.world.meta.StatValues;

import static mindustry.Vars.*;

public class WarmuppedRegenProjector extends RegenProjector {
    public float minWarmup = 0.6f;
    public float warmupSpeed = 1f / 70f, cooldownSpeed = 1f / 70f;
    public float boostRange = 0f;
    public float boostRangeWarmupSpeed = 0.1f;

    public WarmuppedRegenProjector(String name) {
        super(name);
        buildType = WarmuppedRegenProjectorBuild::new;
    }

    @Override
    public void init() {
        if (range <= 0) throw new IllegalArgumentException(name + ": range must be > 0.");
        if (!Float.isFinite(minWarmup) || minWarmup < 0f || minWarmup > 1f) throw new IllegalArgumentException(name + ": minWarmup must be in [0, 1].");
        if (warmupSpeed <= 0f || cooldownSpeed <= 0f) throw new IllegalArgumentException(name + ": invalid warmup/cooldown speed.");
        if (!Float.isFinite(boostRange) || boostRange < 0f || !Float.isFinite(boostRangeWarmupSpeed) || boostRangeWarmupSpeed <= 0f || boostRangeWarmupSpeed > 1f) throw new IllegalArgumentException(name + ": invalid radius extension.");
        super.init();
    }

    public float radiusWorld() {
        return range * tilesize;
    }

    public float radiusWorld(float phaseHeat) {
        return (range + boostRange * Mathf.clamp(phaseHeat)) * tilesize;
    }

    @Override
    public void setStats() {
        super.setStats();
        stats.remove(Stat.range);
        stats.add(Stat.range, range, StatUnit.blocks);

        if (boostRange > 0f && findConsumer(c -> c instanceof ConsumeItems && c.booster) instanceof ConsumeItems cons) {
            stats.remove(Stat.booster);
            stats.add(Stat.booster, StatValues.itemBoosters("{0}" + StatUnit.timesSpeed.localized(), optionalUseTime, optionalMultiplier, boostRange * tilesize, cons.items));
        }
    }

    protected void drawHealArea(Team team, float x, float y, float worldRadius) {
        Drawf.dashCircle(x, y, worldRadius, baseColor);
        indexer.eachBlock(team, x, y, worldRadius, other -> true, other -> Drawf.selected(other, Tmp.c1.set(baseColor).a(Mathf.absin(4f, 1f))));
    }

    protected void drawHealArea(Team team, float x, float y) {
        Drawf.dashCircle(x, y, radiusWorld(boostRange), baseColor);
        indexer.eachBlock(team, x, y, radiusWorld(), other -> true, other -> Drawf.selected(other, Tmp.c1.set(baseColor).a(Mathf.absin(4f, 1f))));
    }

    @Override
    public void drawPlace(int x, int y, int rotation, boolean valid) {
        drawPotentialLinks(x, y);
        drawOverlay(x * tilesize + offset, y * tilesize + offset, rotation);
        drawHealArea(player.team(), x * tilesize + offset, y * tilesize + offset, radiusWorld());
    }

    @Override
    public void drawPlanRegion(BuildPlan plan, Eachable<BuildPlan> list) {
        //готовый -full уже существует; слои drawer в предпросмотре не накладываем
        drawDefaultPlanRegion(plan, list);
    }

    public class WarmuppedRegenProjectorBuild extends RegenProjectorBuild implements Ranged {
        private Team targetsTeam;
        private float targetsX, targetsY;
        private int targetsRange = -1;
        private float cachedMaxRadius = -1f;

        private float activeBoost;
        public float phaseHeat;

        public float effectiveRadiusWorld() {
            return WarmuppedRegenProjector.this.radiusWorld(phaseHeat);
        }

        @Override
        public float range() {
            return WarmuppedRegenProjector.this.radiusWorld();
        }

        @Override
        public void updateTargets() {
            targets.clear();

            float maxRadius = radiusWorld(1f);
            indexer.eachBlock(team, x, y, maxRadius, other -> true, targets::add);

            lastChange = world.tileChanges;
            targetsTeam = team;
            targetsX = x;
            targetsY = y;
            targetsRange = range;
            cachedMaxRadius = maxRadius;
        }

        protected float potentialBoost() {
            if (optionalConsumers.length == 0) return 0f;
            if (cheating()) return 1f;

            float value = 1f;
            for (Consume consumer : optionalConsumers) {
                value = Math.min(value, consumer.efficiency(this));
            }
            return Mathf.clamp(value);
        }

        protected boolean canHealTarget(Building target, float radius) {
            return target != null && target.isValid() && target.team == team && target.damaged() && !target.isHealSuppressed() && target.within(x, y, radius + target.hitSize() / 2f);
        }

        protected float boosterEfficiency() {
            return optionalConsumers.length == 0 ? 0f : Mathf.clamp(optionalEfficiency);
        }

        @Override
        public boolean shouldConsume() {
            return enabled && anyTargets && !isPayload() && !isHealSuppressed();
        }

        @Override
        public void updateTile() {
            didRegen = false;
            activeBoost = 0f;

            if (isPayload()) {
                anyTargets = false;
                phaseHeat = Mathf.lerpDelta(phaseHeat, 0f, boostRangeWarmupSpeed);
                warmup = Mathf.approachDelta(warmup, 0f, cooldownSpeed);
                return;
            }

            float maxRadius = radiusWorld(1f);
            if (lastChange != world.tileChanges || targetsTeam != team || targetsX != x || targetsY != y || targetsRange != range || cachedMaxRadius != maxRadius) {
                updateTargets();
            }

            boolean suppressed = checkSuppression();

            float rangeBoost = enabled ? (shouldConsume() ? boosterEfficiency() : potentialBoost()) : 0f;

            phaseHeat = Mathf.lerpDelta(phaseHeat, rangeBoost, boostRangeWarmupSpeed);

            float currentRadius = effectiveRadiusWorld();
            float detectionRadius = Math.max(currentRadius, radiusWorld(potentialBoost()));

            anyTargets = false;

            if (enabled && !suppressed) {
                for (int i = 0; i < targets.size; i++) {
                    if (canHealTarget(targets.get(i), detectionRadius)) {
                        anyTargets = true;
                        break;
                    }
                }
            }

            boolean preparing = enabled && !suppressed && anyTargets && efficiency > 0f;

            warmup = Mathf.approachDelta(warmup, preparing ? 1f : 0f, preparing ? warmupSpeed : cooldownSpeed);

            if (!preparing || warmup < minWarmup) return;

            float boost = boosterEfficiency();
            float multiplier = Mathf.lerp(1f, optionalMultiplier, boost);
            float amountPerHealth = healPercent / 100f * edelta() * multiplier;

            for (int i = 0; i < targets.size; i++) {
                Building target = targets.get(i);
                if (!canHealTarget(target, currentRadius)) continue;

                float before = target.health;
                target.heal(amountPerHealth * target.block.health);
                if (target.health <= before) continue;

                target.recentlyHealed();
                didRegen = true;

                if (Mathf.chanceDelta(effectChance * target.block.size * target.block.size)) {
                    float spread = Math.max(target.block.size * tilesize / 2f - 1f, 0f);
                    effect.at(target.x + Mathf.range(spread), target.y + Mathf.range(spread), baseColor);
                }
            }

            if (didRegen) {
                activeBoost = boost;
                totalTime += edelta() * multiplier;

                if (boost > 0f && (optionalTimer += edelta() * boost) >= optionalUseTime) {
                    consume();
                    optionalTimer %= optionalUseTime;
                }
            }
        }

        public float healingIntensity() {
            return didRegen ? Mathf.clamp(efficiency) : 0f;
        }

        public float healingBoost() {
            return didRegen ? activeBoost : 0f;
        }

        public float readiness() {
            if (warmup <= 0f) return 0f;
            return minWarmup <= 0f ? 1f : Mathf.clamp(warmup / minWarmup);
        }

        @Override
        public boolean shouldAmbientSound() {
            return healingIntensity() > 0f;
        }

        @Override
        public float ambientVolume() {
            return healingIntensity();
        }

        @Override
        public void drawSelect() {
            block.drawOverlay(x, y, rotation);
            drawHealArea(team, x, y, effectiveRadiusWorld());
        }

        @Override
        public byte version() {
            return 2;
        }

        @Override
        public void write(Writes write) {
            super.write(write);
            write.f(warmup);
            write.f(optionalTimer);
            write.f(totalTime);
            write.f(phaseHeat);
        }

        @Override
        public void read(Reads read, byte revision) {
            super.read(read, revision);
            if (revision >= 1) {
                warmup = read.f();
                optionalTimer = read.f();
                totalTime = read.f();
            }
            if (revision >= 2) {
                phaseHeat = read.f();
            }
        }
    }
}
