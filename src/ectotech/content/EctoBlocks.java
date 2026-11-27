package ectotech.content;

import arc.Core;
import arc.func.Floatf;
import arc.graphics.Color;
import arc.graphics.g2d.TextureRegion;
import arc.math.Interp;
import arc.struct.Seq;
import arc.util.Eachable;
import ectotech.entities.bullet.PressureBlastBulletType;
import ectotech.graphics.EctoPal;
import ectotech.world.blocks.defense.SelfRegenWallCasing;
import ectotech.world.blocks.defense.UnitSignatureRadar;
import ectotech.world.blocks.defense.WarmuppedRegenProjector;
import ectotech.world.blocks.defense.turrets.AmmoTargetItemTurret;
import ectotech.world.blocks.defense.turrets.PressureTurret;
import ectotech.world.blocks.distribution.*;
import ectotech.world.blocks.environment.*;
import ectotech.world.blocks.liquid.IntegrityConduit;
import ectotech.world.blocks.liquid.IntegrityLiquidBridge;
import ectotech.world.blocks.liquid.IntegrityLiquidJunction;
import ectotech.world.blocks.liquid.IntegrityLiquidRouter;
import ectotech.world.blocks.power.GeyserGenerator;
import ectotech.world.blocks.power.OctoBeamNode;
import ectotech.world.blocks.pressure.PressureGateBlock;
import ectotech.world.blocks.pressure.PressureGeneratorBlock;
import ectotech.world.blocks.production.*;
import ectotech.world.blocks.production.aspects.HeatAspect;
import ectotech.world.blocks.production.aspects.PressureAspect;
import ectotech.world.blocks.storage.MarkedStorageBlock;
import ectotech.world.blocks.units.BranchReconstructor;
import ectotech.world.blocks.units.UpgradePlan;
import ectotech.world.blocks.utility.CoreBlockImitator;
import ectotech.world.draw.*;
import ectotech.world.gen.RegionSlicer;
import ectotech.world.meta.PressureOutFxGeometry;
import mindustry.content.*;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.effect.MultiEffect;
import mindustry.entities.effect.WrapEffect;
import mindustry.entities.part.RegionPart;
import mindustry.entities.pattern.ShootAlternate;
import mindustry.entities.pattern.ShootMulti;
import mindustry.entities.pattern.ShootSpread;
import mindustry.entities.units.BuildPlan;
import mindustry.gen.Building;
import mindustry.gen.Sounds;
import mindustry.graphics.CacheLayer;
import mindustry.graphics.Pal;
import mindustry.type.Category;
import mindustry.type.ItemStack;
import mindustry.type.LiquidStack;
import mindustry.world.Block;
import mindustry.world.blocks.defense.Wall;
import mindustry.world.blocks.defense.turrets.ItemTurret;
import mindustry.world.blocks.environment.*;
import mindustry.world.blocks.liquid.ArmoredConduit;
import mindustry.world.blocks.liquid.Conduit;
import mindustry.world.blocks.payloads.PayloadConveyor;
import mindustry.world.blocks.payloads.PayloadRouter;
import mindustry.world.blocks.power.Battery;
import mindustry.world.blocks.power.ConsumeGenerator;
import mindustry.world.blocks.production.GenericCrafter;
import mindustry.world.blocks.storage.CoreBlock;
import mindustry.world.blocks.units.UnitFactory;
import mindustry.world.consumers.ConsumeLiquid;
import mindustry.world.draw.*;
import mindustry.world.meta.Attribute;
import mindustry.world.meta.BuildVisibility;
import mindustry.world.meta.Env;

import static mindustry.Vars.tilesize;
import static mindustry.type.ItemStack.with;

public class EctoBlocks {

    public static Block

            // natural environment
            malachite,
            charoit, smoothCharoit, charoitCrater, charoitCraterBig,
            ebonite, smoothEbonite,
            smoothClivelite, clivelite, crushedClivelite,
            bluishMoss,
            ectorumSand, ectorumQuicksand, ectorumSandstone, boricSandWater,
            boricWater, deepBoricWater,
            sulfurFloor, smoothSulfurFloor, sulfurCrater, smoothSulfurFloorSubmerged, smoothSulfurFloorWater, sulfurSolution,
            teynoriteFloor, smoothTeynoriteFloor,
            boricIce,
            crackedMarble, smoothMarble,
            crackedLantanite, lantanite, smoothLantanite,
            kyanicStone, kyanicStoneNugget,
            volcanicAsh, ashStone, smoothAshStone, muscovite, thermoplasmaFloor,

            // handmade environment
            polishedMarble,
            metalPlates1, metalPlates2, metalMasonry, labeledMetalMasonry,

            // geysers
            charoitGeyser, eboniteGeyser, cliveliteGeyser, sulfurGeyser, teynoriteGeyser, ashStoneGeyser,

            // envWalls
            malachiteWall, charoitWall, eboniteWall, cliveliteWall, pillaredCliveliteWall, mossyCliveliteWall, mossyPillaredCliveliteWall, bluishMossWall, ectorumSandstoneWall, sulfurWall, pyritedSulfurWall, teynoriteWall, boricIceWall, lantaniteWall, kyanicStoneWall, ashStoneWall,
            polishedMarbleWall, metalMasonryWall, labeledMetalMasonryWall,

            // boulders and custom env decorations
            charoitBoulder, eboniteBoulder, cliveliteBoulder, mossyCliveliteBoulder, ectorumSandBoulder, sulfurBoulder, teynoriteBoulder, ashStoneBoulder,
            clivelitePillar, mossyClivelitePillar,
            bluishMossShoots, bluishMossBush, bluishMossTree,
            sulfurLayering, largeSulfurLayering, pyriteCluster,
            morganiteCrumbs, smallMorganiteFormation, morganiteFormation,
            giantThoriumCrystal,
            kyanicCluster, giantKyanicCluster,

            // colored tiles

            // ores
            oreBismuth, oreZinc, oreEctorumScrap, oreLithium, oreEctorumThorium, oreBorum,

            // wall ores
            wallOreBismuth, wallOreZinc, wallOreLithium, thoriumCrystalWall, kyaniteWall,

            // crafting
            highPressureSiliconSmelter, compoundAssembler, sulfideCrucible, steamCompressor, outletValve, sulfurSolutionMixer, sulfuricAcidExtractor, reliefValve,

            // sandbox
            pressureSource, pressureVoid,

            // walls
            bismuthWall, bismuthWallLarge, darkScrapWall, darkScrapWallLarge, pressurizedWall, pressurizedWallLarge, powersteelWall /*TODO: литий + электросталь*/, powersteelWallLarge, radioactiveWall /*TODO: подумать*/, radioactiveWallLarge,
            zincCasing, zincCasingLarge, chromiumCasing, chromiumCasingLarge, reflectiveCasing, reflectiveCasingLarge,

            // defense utils (regen and etc)
            radarDevice, regenUnit,

            // transport
            pneumaticDuct, armoredPneumaticDuct, pneumaticDuctRouter, pneumaticDuctBridge, pneumaticOverflowDuct, pneumaticUnderflowDuct, pneumaticDuctUnloader,

            // liquid distribution etc.
            pneumaticPump, compositeConduit, armoredCompositeConduit, compositeLiquidRouter, compositeLiquidJunction, compositeBridgeConduit, compositeLiquidContainer, compositeLiquidTank,

            // power
            geyserTurbine, thermochemicalChamber,
            powerTransmitter,
            zincBattery, zincBatteryLarge,

            // production (drills and bores)
            impulseBore, largeImpulseBore, highPrecisionBore, rotorDrill, vacuumDrill, magneticDrill,
            cliffShredder, crusher,
            
            // cores, imitators and storages
            coreSpark, coreSunrise,
            coreSparkImitator, coreSunriseImitator,
            improvedContainer, improvedVault,

            // turrets
            sentinel,
            brazier,
            cascade,

            // unit factories
            mechAssemblyUnit, spiderAssemblyUnit, airAssemblyUnit, navalAssemblyUnit,
            groundReassemblyUnit,

            // payloads
            chromedPayloadConveyor, chromedPayloadRouter

            // logic

            // campaign

            ;

    public static void load() {

        // natural environment

        malachite = new Floor("malachite") {{
            variants = 4;
        }};

        charoit = new Floor("charoit") {{
            variants = 7;
        }};

        smoothCharoit = new Floor("smooth-charoit") {{
            variants = 3;

            blendGroup = charoit;
        }};

        charoitCrater = new Floor("charoit-crater") {{
            variants = 3;

            blendGroup = charoit;
        }};

        charoitCraterBig = new LargeCrater("charoit-crater-big") {{
            variants = 3;

            parent = blendGroup = charoit;
        }};

        ebonite = new Floor("ebonite", 6);

        smoothEbonite = new Floor("smooth-ebonite", 4) {{
            blendGroup = ebonite;
        }};

        smoothClivelite = new OwnEdgedFloor("smooth-clivelite", 3);

        clivelite = new OwnEdgedFloor("clivelite", 3) {{
            blendGroup = smoothClivelite;
        }};

        crushedClivelite = new OwnEdgedFloor("crushed-clivelite", 7) {{
            blendGroup = smoothClivelite;
        }};

        bluishMoss = new Floor("bluish-moss", 4);

        ectorumSand = new Floor("ectorum-sand", 4) {{
            itemDrop = Items.sand;

            playerUnmineable = true;
        }};

        ectorumQuicksand = new EctorumQuicksand("ectorum-quicksand") {{
            speedMultiplier = 0.35f;
            dragMultiplier = 2.25f;

            status = EctoStatusEffects.sanded; // В песке
            statusDuration = 120f;
            buildingDamageTaken = 0.5f;
            damageTaken = 1.25f;
            drownTime = 450f;

            albedo = 0.05f;

            variants = 0;
            cacheLayer = EctoShaders.quicksandHeat;
            supportsOverlay = true;
        }};

        ectorumSandstone = new Floor("ectorum-sandstone") {{
            itemDrop = Items.sand;

            playerUnmineable = true;
        }};

        boricSandWater = new ParticledShallowLiquid("boric-sand-water") {{

            speedMultiplier = 0.7f;
            statusDuration = 70f;
            supportsOverlay = true;

            liquidMultiplier = 0.8f;

            albedo = 0.9f;

            blendGroup = ectorumSand;
        }};

        boricWater = new Floor("boric-water") {{
            variants = 0;

            speedMultiplier = 0.7f;
            status = StatusEffects.wet;
            statusDuration = 90f;
            liquidDrop = Liquids.water;
            isLiquid = true;
            cacheLayer = CacheLayer.water;
            albedo = 0.9f;
            supportsOverlay = true;
        }};

        deepBoricWater = new Floor("deep-boric-water") {{
            variants = 0;

            speedMultiplier = 0.4f;
            drownTime = 6f * 60f;
            status = StatusEffects.wet;
            statusDuration = 90f;
            liquidDrop = Liquids.water;
            liquidMultiplier = 1.2f;

            isLiquid = true;
            cacheLayer = CacheLayer.water;
            albedo = 0.9f;
            supportsOverlay = true;
        }};

        sulfurFloor = new Floor("sulfur-floor", 6) {{

            itemDrop = EctoItems.sulfur;
            playerUnmineable = true;
        }};

        smoothSulfurFloor = new Floor("smooth-sulfur-floor") {{
            itemDrop = EctoItems.sulfur;

            playerUnmineable = true;

            blendGroup = sulfurFloor;
        }};

        sulfurCrater = new Floor("sulfur-crater") {{

            blendGroup = sulfurFloor;
        }};

        smoothSulfurFloorSubmerged = new ParticledShallowLiquid("smooth-sulfur-floor-submerged") {{

            speedMultiplier = 0.6f;
            dragMultiplier = 1.1f;
            statusDuration = 50f;
            supportsOverlay = true;

            albedo = 0.9f;
        }};

        smoothSulfurFloorWater = new ParticledShallowLiquid("smooth-sulfur-floor-water") {{

            speedMultiplier = 0.7f;
            statusDuration = 50f;
            supportsOverlay = true;

            albedo = 0.9f;
        }};

        sulfurSolution = new ParticledFloor("pooled-sulfur-solution") {{
            variants = 0;
            drownTime = (7f * 60f);

            status = StatusEffects.corroded;
            statusDuration = 240f;
            speedMultiplier = 0.4f;

            liquidDrop = EctoLiquids.sulfurSolution;
            isLiquid = true;

            cacheLayer = EctoShaders.sulfurSolution;

            updateEffect = Fx.vaporSmall;
        }};

        teynoriteFloor = new Floor("teynorite-floor", 7) {{
            itemDrop = EctoItems.teynorite;
        }};

        smoothTeynoriteFloor =  new Floor("smooth-teynorite-floor", 4) {{
            itemDrop = EctoItems.teynorite;
        }};

        boricIce = new Floor("boric-ice", 6);

        crackedMarble = new Floor("cracked-marble", 5);

        smoothMarble = new Floor("smooth-marble") {{
            blendGroup = crackedMarble;
        }};

        crackedLantanite = new Floor("cracked-lantanite-floor", 5);

        lantanite = new Floor("lantanite-floor", 4) {{
            blendGroup = crackedLantanite;
        }};

        smoothLantanite = new Floor("smooth-lantanite-floor", 4) {{
            blendGroup = crackedLantanite;
        }};

        kyanicStone = new Floor("kyanic-stone");

        kyanicStoneNugget = new Floor("kyanic-stone-nugget") {{
            blendGroup = kyanicStone;
        }};

        ((ParticledShallowLiquid)boricSandWater).set(Blocks.water, EctoBlocks.ectorumSand);
        ((ParticledShallowLiquid)smoothSulfurFloorWater).set(Blocks.water, EctoBlocks.smoothSulfurFloor);
        ((ParticledShallowLiquid)smoothSulfurFloorSubmerged).set(EctoBlocks.sulfurSolution, EctoBlocks.smoothSulfurFloor);

        volcanicAsh = new Floor("volcanic-ash", 8) {{
            itemDrop = Items.sand;

            playerUnmineable = true;
        }};

        ashStone = new Floor("ash-stone", 7);

        smoothAshStone = new Floor("smooth-ash-stone", 7) {{
            blendGroup = ashStone;
        }};

        // handmade environment

        polishedMarble = new Floor("polished-marble") {
            {
                autotile = true;
                drawEdgeOut = false;
                drawEdgeIn = false;

                autotileMidVariants = 3;
            }

            @Override
            public void load() {
                super.load();
                autotileRegions = RegionSlicer.splitRegion(Core.atlas.find(name + "-autotile"), 32, 32, 0);
            }
        };

        metalPlates1 = new Floor("metal-plates-1") {
            {
                autotile = true;
                drawEdgeOut = false;
                drawEdgeIn = false;
            }

            @Override
            public void load() {
                super.load();
                autotileRegions = RegionSlicer.splitRegion(Core.atlas.find(name + "-autotile"), 32, 32, 0);
            }
        };

        metalPlates2 = new Floor("metal-plates-2") {
            {
                autotile = true;
                drawEdgeOut = false;
                drawEdgeIn = false;

                autotileMidVariants = 13;
            }

            @Override
            public void load() {
                super.load();
                autotileRegions = RegionSlicer.splitRegion(Core.atlas.find(name + "-autotile"), 32, 32, 0);
            }
        };

        metalMasonry = new Floor("metal-masonry", 9);

        labeledMetalMasonry = new Floor("labeled-metal-masonry", 7);

        // geysers

        charoitGeyser = new SteamGeyser("charoit-geyser") {{
            parent = blendGroup = charoit;

            activeTime = 10f * 60f;
            passiveTime = 16f * 60f;

            activeEfficiency = 0.8f;
            passiveEfficiency = 0.4f;
            unitDamageTaken = 1.58f;
        }};

        eboniteGeyser = new SteamGeyser("ebonite-geyser") {{
            parent = blendGroup = ebonite;

            activeTime = 7f * 60f;
            passiveTime = 28f * 60f;

            activeEfficiency = 1.05f;
            passiveEfficiency = 0.1f;
            unitDamageTaken = 1.58f;
        }};

        cliveliteGeyser = new SteamGeyser("clivelite-geyser") {{
            parent = crushedClivelite;
            blendGroup = smoothClivelite;
            variants = 3;
            activeTime = 10f * 60f;
            passiveTime = 24f * 60f;

            activeEfficiency = 1f;
            passiveEfficiency = 0.16f;
            unitDamageTaken = 1.58f;
        }};

        sulfurGeyser = new SteamGeyser("sulfur-geyser") {{
            parent = blendGroup = sulfurFloor;

            activeTime = 8f * 60f;
            passiveTime = 30f * 60f;

            activeEfficiency = 2.95f;
            passiveEfficiency = 0.8f;
            unitDamageTaken = 1.58f;
        }};

        teynoriteGeyser = new SteamGeyser("teynorite-geyser") {{
            parent = blendGroup = teynoriteFloor;

            activeTime = 12f * 60f;
            passiveTime = 32f * 60f;

            activeEfficiency = 1.85f;
            passiveEfficiency = 0.65f;
            unitDamageTaken = 1.58f;
        }};

        ashStoneGeyser = new SteamGeyser("ash-stone-geyser") {{
            parent = blendGroup = ashStone;

            activeTime = 22f * 60f;
            passiveTime = 19f * 60f;

            activeEfficiency = 3.8f;
            passiveEfficiency = 1.2f;
            unitDamageTaken = 1.58f;
        }};

        // envWalls

        malachiteWall = new StaticWall("malachite-wall") {{
            variants = 3;

            malachite.asFloor().wall = this;
        }};

        charoitWall = new StaticWall("charoit-wall") {{
            variants = 3;

            charoit.asFloor().wall = this;
            attributes.set(Attribute.sand, 0.45f);
        }};

        eboniteWall = new StaticWall("ebonite-wall") {{
            variants = 3;

            ebonite.asFloor().wall = this;
            attributes.set(Attribute.sand, 0.1f);
        }};

        cliveliteWall = new StaticWall("clivelite-wall") {{
            variants = 3;

            clivelite.asFloor().wall = smoothClivelite.asFloor().wall = crushedClivelite.asFloor().wall = this;
            attributes.set(Attribute.sand, 0.7f);
        }};

        pillaredCliveliteWall = new ExtendedStaticWall("clivelite-pillar-wall") {{
            variants = 3;

            attributes.set(Attribute.sand, 0.8f);
        }};

        mossyCliveliteWall = new StaticWall("mossy-clivelite-wall") {{
            variants = 3;

            attributes.set(Attribute.sand, 0.55f);
        }};

        mossyPillaredCliveliteWall = new ExtendedStaticWall("mossy-clivelite-pillar-wall") {{
            variants = 3;

            attributes.set(Attribute.sand, 0.65f);
        }};

        bluishMossWall = new StaticWall("bluish-moss-wall") {{
            variants = 3;

            bluishMoss.asFloor().wall = this;
        }};

        ectorumSandstoneWall = new StaticWall("ectorum-sandstone-wall") {{
            variants = 3;

            ectorumSand.asFloor().wall = ectorumQuicksand.asFloor().wall = ectorumSandstone.asFloor().wall = this;
            attributes.set(Attribute.sand, 1.2f);
        }};

        sulfurWall = new StaticWall("sulfur-wall") {{
            variants = 3;

            sulfurFloor.asFloor().wall = smoothSulfurFloor.asFloor().wall = sulfurCrater.asFloor().wall = this;
            attributes.set(EctoAttributes.sulfur, 0.8f);
        }};

        pyritedSulfurWall = new ExtendedStaticWall("pyrited-sulfur-wall") {{
            variants = 3;

            //sulfurFloor.asFloor().wall = smoothSulfurFloor.asFloor().wall = sulfurCrater.asFloor().wall = this;
            attributes.set(EctoAttributes.sulfur, 0.45f);
        }};

        teynoriteWall = new StaticWall("teynorite-wall") {{
            variants = 3;

            attributes.set(EctoAttributes.teynorite, 0.8f);
            teynoriteFloor.asFloor().wall = smoothTeynoriteFloor.asFloor().wall = this;
        }};

        boricIceWall = new  StaticWall("boric-ice-wall") {{
            variants = 3;

            boricIce.asFloor().wall = this;
        }};

        lantaniteWall = new StaticWall("lantanite-wall") {{
            variants = 3;

            lantanite.asFloor().wall = smoothLantanite.asFloor().wall = this;
        }};

        kyanicStoneWall = new StaticWall("kyanic-stone-wall") {{
            variants = 3;

            kyanicStone.asFloor().wall = kyanicStoneNugget.asFloor().wall = this;
        }};

        ashStoneWall = new StaticWall("ash-stone-wall") {{
            variants = 3;

            volcanicAsh.asFloor().wall = ashStone.asFloor().wall = smoothAshStone.asFloor().wall = this;
        }};

        polishedMarbleWall = new StaticWall("polished-marble-wall") {{
            variants = 3;

            polishedMarble.asFloor().wall = this;
        }};

        metalMasonryWall = new ExtendedStaticWall("metal-masonry-wall") {{
            variants = 7;

            metalMasonry.asFloor().wall = this;
        }};

        labeledMetalMasonryWall = new ExtendedStaticWall("labeled-metal-masonry-wall") {{
            variants = 7;

            labeledMetalMasonry.asFloor().wall = this;
        }};


        // boulders etc. decorations
        charoitBoulder = new StaticProp("charoit-boulder") {{
            variants = 3;

            charoit.asFloor().decoration = this;
        }};

        eboniteBoulder = new StaticProp("ebonite-boulder") {{
            variants = 3;

            ebonite.asFloor().decoration = this;
        }};

        cliveliteBoulder = new StaticProp("clivelite-boulder") {{
            variants = 3;

            clivelite.asFloor().decoration = smoothClivelite.asFloor().decoration = crushedClivelite.asFloor().decoration = this;
        }};

        mossyCliveliteBoulder = new StaticProp("mossy-clivelite-boulder") {{
            variants = 3;

            bluishMoss.asFloor().decoration = this;
        }};

        ectorumSandBoulder = new StaticProp("ectorum-sand-boulder") {{
            variants = 3;

            ectorumSand.asFloor().decoration = ectorumSandstone.asFloor().decoration = this;
        }};

        sulfurBoulder = new  StaticProp("sulfur-boulder") {{
            variants = 3;

            sulfurFloor.asFloor().decoration = smoothSulfurFloor.asFloor().decoration = sulfurCrater.asFloor().decoration = this;
        }};

        teynoriteBoulder = new StaticProp("teynorite-boulder") {{
            variants = 3;

            teynoriteFloor.asFloor().decoration = smoothTeynoriteFloor.asFloor().decoration = this;
        }};

        ashStoneBoulder = new StaticProp("ash-stone-boulder") {{
            variants = 3;

            ashStone.asFloor().decoration = smoothAshStone.asFloor().decoration = this;
        }};

        clivelitePillar = new UnshadowedTallBlock("clivelite-pillar") {{
            variants = 3;
            clipSize = 128f;
        }};

        mossyClivelitePillar = new UnshadowedTallBlock("mossy-clivelite-pillar") {{
            variants = 3;
            clipSize = 128f;
        }};

        bluishMossShoots = new OverlayFloor("bluish-moss-shoots") {{
            variants = 4;
        }};

        bluishMossBush = new Prop("bluish-moss-bush") {{
            variants = 3;

            bluishMoss.asFloor().decoration = this;
            breakSound = Sounds.plantBreak;
            //obstructsLight = false;
        }};

        bluishMossTree = new TreeBlock("bluish-moss-tree") {{
            variants = 3;
        }};

        sulfurLayering = new TallBlock("sulfur-layering") {{ // Серное наслоение
            variants = 3;
            clipSize = 128f;
            shadowAlpha = 0.5f;
            shadowOffset = -2.5f;
        }};

        largeSulfurLayering = new TallBlock("sulfur-layering-large") {{
            variants = 3;
            clipSize = 128f;
            shadowAlpha = 0.5f;
            shadowOffset = -2.5f;
        }};

        pyriteCluster = new TallBlock("pyrite-cluster") {{
            variants = 3;
            clipSize = 128f;
            shadowAlpha = 0.5f;
            shadowOffset = -2.5f;
        }};

        morganiteCrumbs = new OverlayFloor("morganite-crumbs") {{
            variants = 4;
        }};

        smallMorganiteFormation = new StaticProp("small-morganite-formation") {{
            variants = 3;
            clipSize = 128f;
        }};

        morganiteFormation = new TallBlock("morganite-formation") {{
            variants = 3;
            clipSize = 128f;
            shadowAlpha = 0.5f;
            shadowOffset = -2.5f;
        }};

        giantThoriumCrystal = new TallBlock("thorium-crystal-giant") {
            {
                variants = 0;
                clipSize = 128f;
            }

            @Override
            public void loadIcon() {
                super.loadIcon();

                TextureRegion menuIcon = Core.atlas.find(name + "-icon");
                if (menuIcon.found()) uiIcon = menuIcon;
            }

            @Override
            public TextureRegion getPlanRegion(BuildPlan plan, Eachable<BuildPlan> list) {
                return region;
            }
        };

        kyanicCluster = new TallBlock("kyanic-cluster") {{
            variants = 3;
            clipSize = 128f;
        }};

        giantKyanicCluster = new TallBlock("kyanic-cluster-giant") {{
            variants = 0;
            clipSize = 128f;
        }};

        // colored tiles

        // ore
        oreBismuth = new OreBlock("ore-bismuth", EctoItems.bismuth);

        oreZinc = new OreBlock("ore-zinc", EctoItems.zinc);

        oreEctorumScrap = new OreBlock("ore-ectorum-scrap", Items.scrap);

        oreLithium = new OreBlock("ore-lithium", EctoItems.lithium);

        oreEctorumThorium = new OreBlock("ore-ectorum-thorium", Items.thorium);

        // wall ore

        wallOreBismuth = new OreBlock("wall-ore-bismuth", EctoItems.bismuth) {{
            wallOre = true;
        }};

        wallOreZinc = new OreBlock("wall-ore-zinc", EctoItems.zinc) {{
            wallOre = true;
        }};

        wallOreLithium = new OreBlock("wall-ore-lithium", EctoItems.lithium) {{
            wallOre = true;
        }};

        thoriumCrystalWall = new StaticWall("thorium-crystal-wall") {{
            itemDrop = Items.thorium;
            variants = 3;
        }};

        kyaniteWall = new StaticWall("kyanite-wall") {{
            itemDrop = EctoItems.kyanite;
            variants = 3;
        }};

        // crafting

        highPressureSiliconSmelter = new PressurizedCrafter("high-pressure-silicon-smelter") {{
            requirements(Category.crafting, with(EctoItems.bismuth, 55, Items.graphite, 35, EctoItems.zinc, 20));

            craftEffect = Fx.none;
            outputItem = new ItemStack(Items.silicon, 2);
            craftTime = 70f;
            size = 3;
            hasPower = true;
            hasLiquids = false;
            envEnabled |= Env.space | Env.underwater;
            envDisabled = Env.none;
            itemCapacity = 30;
            drawer = new DrawMulti(
                    new DrawRegion("-bottom"),
                    new DrawArcSmelt(),
                    new DrawInnerPressure(null, 2f) {{
                        opacity = 0.7f;
                        noiseScale = 80f;

                        activity = b -> b instanceof GenericCrafterBuild crafter ? crafter.warmup : 0f;
                    }},
                    new DrawDefault()
            );

            fogRadius = 3;
            researchCost = with(EctoItems.bismuth, 400, Items.graphite, 250, EctoItems.zinc, 80);
            ambientSound = Sounds.loopSmelter;
            ambientSoundVolume = 0.12f;

            operatingPressure = 1f;
            thresholdPressure = 0.1f;

            isPressureRequired = false;

            minEfficiencyCoeff = 0.93f;
            maxEfficiencyCoeff = 1.8f;

            outflowTanhFactor = 11.2f;
            outflowExponentCoefficient = 100f;

            criticalPressure = 14f;
            superCriticalPressure = 21f;

            consumeItems(with(Items.graphite, 2, Items.sand, 3));
            consumePower(120f / 60f);
        }};

        compoundAssembler = new GenericCrafter("compound-assembler") {{
            requirements(Category.crafting, with(EctoItems.bismuth, 30, Items.graphite, 10, Items.silicon, 45));
            craftEffect = Fx.none;
            outputItem = new ItemStack(EctoItems.hydrodefensiveCompound, 1);
            craftTime = 160f;
            size = fogRadius = 3;
            hasPower = true;
            hasLiquids = false;
            itemCapacity = 30;

            drawer = new DrawMulti(
                    new DrawRegion("-bottom"),
                    new DrawCompoundAssembly() {{
                        coreColor = Color.valueOf("7a9fb5");
                        ringRadius = 7f;
                        ringPulseScl = 2f;
                        ringPulseMag = 0.1f;
                    }},
                    new DrawCrucibleFlame() {{
                        flameColor = Color.valueOf("918279");
                    }},
                    new DrawDefault(),
                    new DrawGlowRegion() {{
                        alpha = 0.8f;
                        color = Color.valueOf("7a9fb5");
                        glowIntensity = 0.3f;
                        glowScale = 0f;
                    }}
            );

            researchCost = with(EctoItems.bismuth, 600, Items.graphite, 120, Items.silicon, 450);

            ambientSound = Sounds.loopMachine2;
            ambientSoundVolume = 0.12f;

            consumeItems(with(EctoItems.bismuth, 3, Items.silicon, 1));
            consumePower(90f / 60f);
        }};

        sulfideCrucible = new BalancedCrafter("sulfide-crucible") {{
            requirements(Category.crafting, with(EctoItems.bismuth, 110, Items.graphite, 70, Items.silicon, 130));

            craftTime = 90f;
            outputItem = new ItemStack(EctoItems.sulfide, 1);

            size = fogRadius = 3;
            hasPower = true;
            itemCapacity = 25;

            aspects.add(
                    new HeatAspect(25f, 0.30f) {{
                        boostStart = 0.8f;
                        maxBoost = 0.2f;
                        boostCurve = Interp.pow2Out;
                    }},
                    new PressureAspect(35f, 0.5f) {{
                        curve = Interp.pow2Out;

                        criticalPressure = 50f;
                        superCriticalPressure = 55f;
                        outflowTanhFactor = 20f;
                        outflowExponentCoefficient = 60f;

                        boostStart = 0.7f;
                        maxBoost = 0.2f;
                        boostCurve = Interp.pow2Out;
                    }}
            );

            drawer = new DrawMulti(
                    new DrawRegion("-bottom"),
                    new DrawCrucibleFlame(),
                    new DrawInnerPressure("-bottom") {{
                        opacity = 0.75f;
                        noiseScale = 72f;
                    }},
                    new DrawDefault(),
                    new DrawHeatInput()
            );

            ambientSound = Sounds.loopSmelter;
            ambientSoundVolume = 0.1f;

            researchCostMultiplier = 0.9f;

            consumeItems(with(EctoItems.sulfur, 3, EctoItems.zinc, 5));
            basePowerDraw = 700f / 60f;
        }};

        steamCompressor = new PressureGeneratorBlock("steam-compressor") {{
            requirements(Category.crafting, with(EctoItems.bismuth, 25, Items.graphite, 40, EctoItems.sulfide, 15));

            size = fogRadius = 2;
            craftTime = 160f;
            rotateDraw = false;
            hasPower = hasLiquids = true;
            squareSprite = false;

            health = 375;
            itemCapacity = 10;

            pressureFlow = 6f / 60f;
            maxPressure = 10f;
            outflowTanhFactor = 80f;
            outflowExponentCoefficient = 12f;

            drawer = new DrawMulti(
                    new DrawRegion("-bottom"),
                    new DrawLiquidTile(Liquids.water, 1.5f),
                    new DrawInnerPressure(null, 1.5f) {{
                        opacity = 0.78f;
                        noiseScale = 64f;

                        activity = b -> b instanceof PressureGeneratorBuild generator && generator.screwActive() ? 1f : 0f;
                    }},
                    new DrawDefault(),
                    new DrawConstSpin("-screw", 2.4f) {{
                        active = b -> b instanceof PressureGeneratorBuild generator && generator.screwActive();

                        spinSprite = false;
                    }},
                    new DrawOutputSide("-output"),
                    new DrawRegion("-top")
            );

            consumeLiquid(Liquids.water, 10f / 60f);
            consumePower(1f);
        }};

        outletValve = new PressureGateBlock("outlet-valve") {{
            requirements(Category.crafting, with(EctoItems.bismuth, 20, EctoItems.sulfide, 10, Items.graphite, 10));

            size = fogRadius = 1;
            health = 180;
            craftTime = 120f;

            pressureFlow = -2f / 60f;
            pressureInputModifier = 0.82f;

            criticalPressure = 7f;
            superCriticalPressure = 12f;

            outflowTanhFactor = 50f;
            outflowExponentCoefficient = 10f;

            requireFullInput = true;
            isOverflowGate = false;

            pressureOutConfig = new PressureOutFxGeometry(5, 1.15f, 4f);
            pressureOutColor = Color.valueOf("d8e0e3");
            pressureOutInterval = 5f;

            consumePower(12f / 60f);

            drawer = new DrawMulti(
                    new DrawRegion("-bottom") {{
                        buildingRotate = true;
                    }},
                    new DrawInnerPressure("-bottom") {{
                        opacity = 0.82f;
                        noiseScale = 40f;

                        activity = b -> b instanceof PressureGateBuild gate ? gate.flowFraction() : 0f;
                    }},
                    new DrawDefault(),
                    new DrawValveKnob("-knob") {{
                        closedOffset = 0f;
                        turnAngle = -90f;

                        open = b -> b instanceof PressureGateBuild gate ? gate.flowFraction() : 0f;
                    }}
            );
        }};

        sulfurSolutionMixer = new GenericCrafter("sulfur-solution-mixer") {{
            requirements(Category.crafting, with(EctoItems.bismuth, 35, Items.graphite, 25, Items.silicon, 20));

            size = fogRadius = 2;
            health = 220;

            craftEffect = Fx.none;
            craftTime = 90f;

            hasItems = true;
            hasLiquids = true;
            hasPower = true;

            itemCapacity = 10;
            liquidCapacity = 50f;

            outputLiquid = new LiquidStack(EctoLiquids.sulfurSolution, 10f / 60f);

            drawer = new DrawMulti(
                    new DrawRegion("-bottom"),
                    new DrawLiquidTile(Liquids.water, 1.5f),
                    new DrawLiquidTile(EctoLiquids.sulfurSolution, 1.5f),
                    new DrawDefault()
            );

            consumeItem(EctoItems.sulfur, 1);
            consumeLiquid(Liquids.water, 12f / 60f);
            consumePower(35f / 60f);

            ambientSound = Sounds.loopExtract;
            ambientSoundVolume = 0.03f;
        }};

        sulfuricAcidExtractor = new PressurizedCrafter("sulfuric-acid-extractor") {{
            requirements(Category.crafting, with(EctoItems.bismuth, 90, Items.graphite, 60, Items.silicon, 75, EctoItems.sulfide, 25));

            size = fogRadius = 3;
            health = 520;

            craftEffect = Fx.none;
            updateEffect = new WrapEffect(Fx.coalSmeltsmoke, EctoLiquids.sulfuricAcid.color.cpy().lerp(Color.lightGray, 0.65f));
            craftTime = 120f;

            hasItems = false;
            hasLiquids = true;
            hasPower = true;

            liquidCapacity = 60f;

            outputLiquid = new LiquidStack(EctoLiquids.sulfuricAcid, 10f / 60f);

            drawer = new DrawMulti(
                    new DrawRegion("-bottom"),
                    new DrawLiquidTile(EctoLiquids.sulfurSolution, 2f),
                    new DrawLiquidTile(EctoLiquids.sulfuricAcid, 2f),
                    new DrawBubbles(EctoLiquids.sulfuricAcid.color.cpy().lerp(Color.white, 0.4f)) {{
                        amount = 8;
                        sides = 8;
                        spread = 5f;
                        radius = 0.8f;
                        timeScl = 50f;
                        recurrence = 3f;
                    }},
                    new DrawInnerPressure(null, 2f) {{
                        opacity = 0.72f;
                        noiseScale = 72f;
                        activity = b -> b instanceof GenericCrafterBuild crafter ? crafter.warmup : 0f;
                    }},
                    new DrawDefault()
            );

            operatingPressure = 7f;
            thresholdPressure = 2.5f;
            isPressureRequired = true;

            minEfficiencyCoeff = 0f;
            maxEfficiencyCoeff = 1.35f;

            criticalPressure = 13f;
            superCriticalPressure = 17f;
            outflowTanhFactor = 9f;
            outflowExponentCoefficient = 200f;

            consumeLiquid(EctoLiquids.sulfurSolution, 15f / 60f);
            consumePower(160f / 60f);

            ambientSound = Sounds.loopMachine2;
            ambientSoundVolume = 0.08f;
        }};

        int wallHealthMultiplier = 4;

        bismuthWall = new Wall("bismuth-wall") {{
            requirements(Category.defense, with(EctoItems.bismuth, 6));
            health = 115 * wallHealthMultiplier;
            armor = 3f;
            buildCostMultiplier = 10f;
        }};

        bismuthWallLarge = new Wall("bismuth-wall-large") {{
            requirements(Category.defense, ItemStack.mult(bismuthWall.requirements, 4));
            health = bismuthWall.health * 4;
            armor = bismuthWall.armor;
            buildCostMultiplier = 6f;
            size = 2;
        }};

        darkScrapWall = new Wall("dark-scrap-wall") {{
            requirements(Category.defense, with(EctoItems.bismuth, 2, Items.scrap, 6));
            health = 90 * wallHealthMultiplier;
            variants = 4;

            armor = 1f;
            buildCostMultiplier = 12f;
            size = 1;
        }};

        darkScrapWallLarge = new Wall("dark-scrap-wall-large") {{
            requirements(Category.defense, ItemStack.mult(darkScrapWall.requirements, 4));
            health = darkScrapWall.health * 4;
            variants = 4;

            armor = darkScrapWall.armor;
            buildCostMultiplier = 9f;
            size = 2;
        }};

        zincCasing = new SelfRegenWallCasing("zinc-casing") {{
            requirements(Category.defense,  with(EctoItems.zinc, 6, Items.silicon, 4));
            health = 50;
            armor = 2f;
            buildCostMultiplier = 4.2f;
            size = 1;

            damageAbsorption = 0.4f;

            healPercent = 2f / 60f;
        }};

        zincCasingLarge = new SelfRegenWallCasing("zinc-casing-large") {{
            requirements(Category.defense,  ItemStack.mult(zincCasing.requirements, 4));
            health = zincCasing.health * 4;
            armor = zincCasing.armor;
            buildCostMultiplier = 2.5f;
            size = 2;

            damageAbsorption = 0.4f;

            healPercent = 2f / 60f;
        }};

        radarDevice = new UnitSignatureRadar("radar-device") {{
            requirements(Category.effect, BuildVisibility.fogOnly, with(EctoItems.bismuth, 30, Items.graphite, 45));
            health = 60;
            outlineColor = Color.valueOf("4a4b53");
            fogRadius = 20;
            extraRadius = 35;

            signatureCycle = 1.2f * 60f;
            signatureStroke = 6f;
            signatureSizeScl = 2f;

            boostedRadiusScl = 1.3f;

            researchCostMultiplier = 0.05f;

            consumePower(0.6f);
            consumeItem(Items.silicon).boost();
        }};

        regenUnit = new WarmuppedRegenProjector("regen-unit") {{
            requirements(Category.effect, with(EctoItems.bismuth, 80, EctoItems.zinc, 50, Items.silicon, 60));

            size = 2;
            health = 420;
            range = 10;
            healPercent = 2.5f / 60f;
            minWarmup = 0.65f;
            warmupSpeed = 1f / 70f;
            cooldownSpeed = 1f / 70f;

            squareSprite = false;

            baseColor = Pal.heal.cpy();
            effect = EctoFx.regenParticleColor;

            boostRange = 4f;
            optionalMultiplier = 1.3f;
            optionalUseTime = 60f * 8f;
            consumeItem(Items.silicon).boost();
            consumePower(72f / 60f);

            Floatf<Building> healing = b -> b instanceof WarmuppedRegenProjectorBuild r ? r.healingIntensity() : 0f;
            Floatf<Building> boosting = b -> b instanceof WarmuppedRegenProjectorBuild r ? r.healingBoost() : 0f;

            drawer = new DrawMulti(
                    new DrawPulseRegion("-bottom") {{
                        idleBrightness = 0.4f;
                        pulseMagnitude = 0.14f;
                        pulsePeriod = 60f;
                        colorProgress = b -> b instanceof WarmuppedRegenProjectorBuild r ? r.readiness() : 0f;
                        activity = healing;
                    }},
                    new DrawFlaps() {{
                        flapOffset = 2f;
                        flapInterp = Interp.pow3;
                    }},
                    new DrawDefault(),
                    new DrawRegenCore() {{
                        color = Pal.heal.cpy();
                        radius = 3.5f;
                        activity = healing;
                        boost = boosting;
                    }}
            ) {{
                iconOverride = new String[]{"-full"};
            }};
        }};

        pneumaticDuct = new PneumaticDuct("pneumatic-duct") {{
            requirements(Category.distribution, with(EctoItems.bismuth, 1));
            health = 80;
            speed = 6f;
            researchCost = with(EctoItems.bismuth, 15);

            operatingPressure = 1f;
            thresholdPressure = 2.8f;

            isPressureRequired = false;

            minEfficiencyCoeff = 0.3f;
            maxEfficiencyCoeff = 1.33f;
            outflowTanhFactor = 25f;
            outflowExponentCoefficient = 6f;
            criticalPressure = 7f;
            superCriticalPressure = 12f;

        }};

        armoredPneumaticDuct = new PneumaticDuct("armored-pneumatic-duct") {{
            requirements(Category.distribution, with(EctoItems.bismuth, 2, EctoItems.chromium, 1));
            health = 250;
            speed = 6f;
            armored = true;
            researchCost = with(EctoItems.bismuth, 150, EctoItems.chromium, 70);

            operatingPressure = 1f;
            thresholdPressure = 2.8f;

            isPressureRequired = false;

            minEfficiencyCoeff = 0.3f;
            maxEfficiencyCoeff = 1.33f;
            outflowTanhFactor = 25f;
            outflowExponentCoefficient = 6f;
            criticalPressure = 12f;
            superCriticalPressure = 18f;
        }};

        pneumaticDuctRouter = new PneumaticDuctRouter("pneumatic-duct-router") {{
            requirements(Category.distribution, with(EctoItems.bismuth, 4));
            health = 60;
            speed = 3f;
            researchCost = with(EctoItems.bismuth, 30);

            operatingPressure = 1f;
            thresholdPressure = 2.8f;

            isPressureRequired = false;

            minEfficiencyCoeff = 0.3f;
            maxEfficiencyCoeff = 1.33f;
            outflowTanhFactor = 25f;
            outflowExponentCoefficient = 6f;
            criticalPressure = 7f;
            superCriticalPressure = 12f;
        }};

        pneumaticDuctBridge = new PneumaticDuctBridge("pneumatic-duct-bridge") {{
            requirements(Category.distribution, with(EctoItems.bismuth, 8, Items.graphite, 2));
            health = 60;
            speed = 3f;
            buildCostMultiplier = 2f;
            researchCost = with(EctoItems.bismuth, 50, Items.graphite, 25);

            operatingPressure = 1f;
            thresholdPressure = 2.8f;

            isPressureRequired = false;

            minEfficiencyCoeff = 0.3f;
            maxEfficiencyCoeff = 1.33f;
            outflowTanhFactor = 25f;
            outflowExponentCoefficient = 6f;
            criticalPressure = 7f;
            superCriticalPressure = 12f;
        }};

        pneumaticOverflowDuct = new PneumaticOverflowDuct("pneumatic-overflow-duct") {{
            requirements(Category.distribution, with(EctoItems.bismuth, 2, Items.graphite, 1));
            health = 60;
            speed = 3f;
            researchCost = with(EctoItems.bismuth, 100, Items.graphite, 80);

            operatingPressure = 1f;
            thresholdPressure = 2.8f;

            isPressureRequired = false;

            minEfficiencyCoeff = 0.3f;
            maxEfficiencyCoeff = 1.33f;
            outflowTanhFactor = 25f;
            outflowExponentCoefficient = 6f;
            criticalPressure = 7f;
            superCriticalPressure = 12f;
        }};

        pneumaticUnderflowDuct = new PneumaticOverflowDuct("pneumatic-underflow-duct") {{
            requirements(Category.distribution, ItemStack.copy(pneumaticOverflowDuct.requirements));
            health = 60;
            speed = 3f;
            invert = true;
            researchCost = ItemStack.copy(pneumaticOverflowDuct.researchCost);

            operatingPressure = 1f;
            thresholdPressure = 2.8f;

            isPressureRequired = false;

            minEfficiencyCoeff = 0.3f;
            maxEfficiencyCoeff = 1.33f;
            outflowTanhFactor = 25f;
            outflowExponentCoefficient = 6f;
            criticalPressure = 7f;
            superCriticalPressure = 12f;
        }};

        pneumaticDuctUnloader = new PneumaticDuctUnloader("pneumatic-duct-unloader") {{
            requirements(Category.distribution, with(EctoItems.chromium, 10, Items.graphite, 20, Items.silicon, 15));

            health = 95;
            speed = 3f;
            researchCostMultiplier = 0.7f;

            operatingPressure = 1f;
            thresholdPressure = 2.8f;

            isPressureRequired = false;

            minEfficiencyCoeff = 0.3f;
            maxEfficiencyCoeff = 1.33f;
            outflowTanhFactor = 25f;
            outflowExponentCoefficient = 6f;
            criticalPressure = 7f;
            superCriticalPressure = 12f;
        }};

        // Liquid distribution

        pneumaticPump = new PressurizedPump("pneumatic-pump") {{
            requirements(Category.liquid, with(EctoItems.bismuth, 70, EctoItems.hydrodefensiveCompound, 40, Items.silicon, 25));
            squareSprite = false;

            pumpAmount = 0.15f;
            liquidCapacity = 80f;
            hasPower = true;
            size = 2;

            operatingPressure = 1f;
            thresholdPressure = 2.156f;
            isPressureRequired = false;
            minEfficiencyCoeff = 0.35f;
            maxEfficiencyCoeff = 1.45f;

            outflowTanhFactor = 17.33f;
            outflowExponentCoefficient = 14f;

            criticalPressure = 9f;
            superCriticalPressure = 13f;

            researchCost = with(EctoItems.bismuth, 700, Items.silicon, 225, EctoItems.hydrodefensiveCompound, 25);
            consumePower(50f / 60f);
        }};

        compositeConduit = new IntegrityConduit("composite-conduit") {{
            requirements(Category.liquid, ItemStack.with(EctoItems.hydrodefensiveCompound, 1));
            health = 180;
            liquidCapacity = 30f;

            leaks = true;
            underBullets = true;

            leakThreshold = 0.8f;
            leakFraction = 0.2f;

            leakDamages = true;
            leakDamageThreshold = 0.1f;
            leakDamagePerUnit = 0.02f;

            researchCostMultiplier = 3f;
            researchCost = with(EctoItems.hydrodefensiveCompound, 10);

            explosivenessScale = flammabilityScale = 12f/50f;
        }};

        armoredCompositeConduit = new ArmoredConduit("armored-composite-conduit") {{
            requirements(Category.liquid, ItemStack.with(EctoItems.hydrodefensiveCompound, 2, EctoItems.chromium, 1));
            health = 320;
            liquidCapacity = 50f;

            leaks = false;
            underBullets = true;

            researchCostMultiplier = 3f;

            explosivenessScale = flammabilityScale = 18f/50f;

        }};

        compositeLiquidRouter = new IntegrityLiquidRouter("composite-liquid-router") {{
            requirements(Category.liquid, ItemStack.with(EctoItems.hydrodefensiveCompound, 4, Items.graphite, 1));
            health = 200;

            researchCostMultiplier = 0.1f;

            liquidCapacity = 150f;
            liquidPadding = 3f/4f;

            leakThreshold = 0.75f;
            leakFraction = 0.2f;

            leakDamages = true;
            leakDamageThreshold = 0.1f;
            leakDamagePerUnit = 0.02f;

            underBullets = true;
            solid = false;
            squareSprite = false;

            explosivenessScale = flammabilityScale = 14f/50f;
        }};

        compositeLiquidJunction = new IntegrityLiquidJunction("composite-liquid-junction") {{
            requirements(Category.liquid, ItemStack.with(EctoItems.hydrodefensiveCompound, 6, Items.graphite, 2));
            buildCostMultiplier = 3f;

            health = 180;

            ((Conduit)compositeConduit).junctionReplacement = ((Conduit)armoredCompositeConduit).junctionReplacement = this;
            researchCostMultiplier = 0.1f;

            leakThreshold = 0.8f;
            leakFraction = 0.2f;

            leakDamages = true;
            leakDamageThreshold = 0.1f;
            leakDamagePerUnit = 0.02f;

            solid = false;
            underBullets = true;
            squareSprite = false;
        }};

        compositeBridgeConduit = new IntegrityLiquidBridge("composite-bridge-conduit") {{
            requirements(Category.liquid, ItemStack.with(EctoItems.hydrodefensiveCompound, 6, Items.graphite, 2));
            range = 4;

            hasPower = false;

            liquidCapacity = 120f;
            researchCostMultiplier = 0.5f;
            underBullets = true;
            health = 220;

            explosivenessScale = flammabilityScale = 16f/120f;
            floating = true;
            squareSprite = false;

            leakThreshold = 0.65f;
            leakFraction = 0.15f;

            leakDamages = true;
            leakDamageThreshold = 0.1f;
            leakDamagePerUnit = 0.02f;

            ((Conduit)compositeConduit).rotBridgeReplacement = ((Conduit)armoredCompositeConduit).junctionReplacement = this;
        }};

        compositeLiquidContainer = new IntegrityLiquidRouter("composite-liquid-container") {{
            requirements(Category.liquid, ItemStack.with(EctoItems.hydrodefensiveCompound, 20, Items.graphite, 15, EctoItems.chromium, 5));
            size = 2;
            health = 380;
            liquidPadding = 6f/4f;
            researchCostMultiplier = 2;
            solid = true;
            squareSprite = false;

            leakThreshold = 0.7f;
            leakFraction = 0.15f;
            liquidCapacity = 850f;

            leakDamages = true;
            leakDamageThreshold = 0.12f;
            leakDamagePerUnit = 0.04f;

            explosivenessScale = flammabilityScale = 25f/150f;
        }};

        // Power

        geyserTurbine = new GeyserGenerator("geyser-turbine") {{
            requirements(Category.power, with(EctoItems.bismuth, 40, Items.graphite, 15));
            size = 3;
            attribute = EctoAttributes.geyser;
            powerProduction = 165f / 60f;

            researchCost = with(EctoItems.bismuth, 25, Items.graphite, 15);

            productionChangeSpeed = 0.007f;

            displayEfficiency = false;
            generateEffect = Fx.ventSteam;
            effectChance = 0.009f;

            ambientSound = Sounds.loopHum;
            ambientSoundVolume = 0.06f;

            drawer = new DrawMulti(
                    new DrawRegion("-bottom"),
                    new DrawBlurSpin("-rotator", 11f) {{
                        blurThresh = 0.54f;
                    }},
                    new DrawDefault()
            );

            fogRadius = size;
        }};

        thermochemicalChamber = new ConsumeGenerator("thermochemical-chamber") {{
            requirements(Category.power, with(EctoItems.bismuth, 120, EctoItems.zinc, 90, Items.silicon, 110, EctoItems.sulfide, 35));

            size = fogRadius = 3;
            health = 620;
            squareSprite = false;

            hasItems = true;
            hasLiquids = true;
            itemCapacity = 20;
            liquidCapacity = 30f;

            itemDuration = 120f;
            powerProduction = 840f / 60f;
            warmupSpeed = 0.04f;

            outputLiquid = new LiquidStack(EctoLiquids.sulfurSolution, 5f / 60f);
            explodeOnFull = true;

            explosionRadius = 11;
            explosionDamage = 350;
            explodeEffect = new MultiEffect(Fx.explosion, Fx.titanExplosionSmall);
            explodeSound = Sounds.explosionReactor2;

            explosionPuddles = 18;
            explosionPuddleLiquid = EctoLiquids.sulfurSolution;
            explosionPuddleAmount = 70f;
            explosionPuddleRange = tilesize * 5f;

            explosionShake = 4f;
            explosionShakeDuration = 20f;

            generateEffect = Fx.generatespark;
            effectChance = 0.03f;
            generateEffectRange = 3f;

            consumeEffect = new WrapEffect(Fx.heatReactorSmoke, EctoLiquids.sulfurSolution.color.cpy().lerp(Color.white, 0.5f));

            drawer = new DrawMulti(
                    new DrawRegion("-bottom"),
                    new DrawLiquidRegion(Liquids.water),
                    new DrawLiquidRegion(EctoLiquids.sulfuricAcid) {{
                        suffix = "-liquid1";
                    }},
                    new DrawLiquidRegion(EctoLiquids.sulfurSolution) {{
                        suffix = "-liquid2";
                    }},
                    new DrawBubbles(EctoLiquids.sulfuricAcid.color.cpy().lerp(Pal.water, 0.2f)) {{
                        amount = 10;
                        sides = 8;
                        spread = 6f;
                        radius = 1.1f;
                        timeScl = 35f;
                        recurrence = 3f;
                    }},
                    new DrawRegion("-rotator", 7f, true),
                    new DrawDefault()
                );

                consumeLiquids(LiquidStack.with(Liquids.water, 12f / 60f, EctoLiquids.sulfuricAcid, 15f / 60f));

                ambientSound = Sounds.loopSmelter;
                ambientSoundVolume = 0.09f;
        }};

        powerTransmitter = new OctoBeamNode("power-transmitter") {{
            requirements(Category.power, with(EctoItems.bismuth, 4, Items.graphite, 1));
            consumesPower = outputsPower = true;
            health = 90;
            range = 8;
            fogRadius = 1;
            researchCost = with(EctoItems.bismuth, 10, Items.graphite, 5);
            crushFragile = true;
        }};

        zincBattery = new Battery("zinc-battery") {{
            requirements(Category.power, with(EctoItems.zinc, 15, Items.graphite, 10));
            health = 90;
            consumePowerBuffered(800f);
            researchCostMultiplier = 0.25f;

            baseExplosiveness = 1f;
            breakSound = Sounds.blockExplodeElectric;
        }};

        zincBatteryLarge = new Battery("zinc-battery-large") {{
            requirements(Category.power, with(EctoItems.zinc, 30, Items.graphite, 25, Items.silicon, 10));
            health = 250;
            size = 2;
            consumePowerBuffered(5500f);

            baseExplosiveness = 3f;
            breakSound = Sounds.blockExplodeElectricBig;
        }};

        impulseBore = new BurstBeamDrill("impulse-bore") {{
            requirements(Category.production, with(EctoItems.bismuth, 25, Items.graphite, 10));
            consumePower(20 / 60f);

            drillTime = 10f * 60f;
            optionalBoostIntensity = 1.3f;

            tier = 3;
            size = 2;
            range = 5;
            fogRadius = size;
            itemCapacity = 40;
            blockedItem = EctoItems.lithium;

            burstMultiplier = 5;

            researchCost = with(EctoItems.bismuth, 25);

            boostItemUseTime = 200f;
            consumeItem(EctoItems.lithium).boost();
        }};

        rotorDrill = new InductionDrill("rotor-drill") {{ //TODO: Умеет добывать литий
            requirements(Category.production, with(EctoItems.bismuth, 40, Items.silicon, 35, EctoItems.zinc, 25, Items.graphite, 15));
            researchCostMultiplier = 0.6f;

            drillTime = 280;
            size = 3;
            hasPower = true;
            tier = 3;
            updateEffect = Fx.pulverize;
            updateEffectChance = 0.01f;
            drillEffect = Fx.mineSmall;
            rotateSpeed = 4f;
            warmupSpeed = 0.01f;
            itemCapacity = 20;

            liquidBoostIntensity = 1.4f;
            blockedItems = Seq.with(EctoItems.sulfur, EctoItems.teynorite, Items.sand);
            
            consumePower(100f / 60f);
            consumeLiquid(Liquids.water, 20f / 60f).boost();
        }};

        cliffShredder = new MultipleWallCrafter("cliff-shredder") {{
            requirements(Category.production, with(EctoItems.bismuth, 20, EctoItems.zinc, 8));
            consumePower(15 / 60f);

            drillTime = 120f;
            size = 2;
            health = 90;
            fogRadius = size;
            ambientSound = Sounds.loopDrill;
            ambientSoundVolume = 0.04f;

            wallAttributes.add(
                    new AttributeWall(Attribute.sand, Items.sand),
                    new AttributeWall(EctoAttributes.sulfur, EctoItems.sulfur),
                    new AttributeWall(EctoAttributes.teynorite, EctoItems.teynorite)
            );
        }};

        coreSpark = new CoreBlock("core-spark") {{
            requirements(Category.effect, with(EctoItems.bismuth, 1800, EctoItems.zinc, 1000, Items.graphite, 1200));
            alwaysUnlocked = true;

            isFirstTier = true;
            unitType = EctoUnitTypes.glare;
            health = 2800;
            itemCapacity = 3800;
            size = 3;

            squareSprite = false;

            unitCapModifier = 15;
            buildCostMultiplier = 0.8f;
        }};

        coreSunrise = new CoreBlock("core-sunrise") {{
            requirements(Category.effect, with(EctoItems.bismuth, 7200, Items.silicon, 6000, EctoItems.chromium, 6000, EctoItems.sulfide, 600));

            health = 5300;
            itemCapacity = 7500;
            size = 4;

            squareSprite = false;

            unitCapModifier = 14;
            buildCostMultiplier = 1.1f;
            researchCostMultiplier = 1.3f;
        }};

        coreSparkImitator = new CoreBlockImitator("core-spark-imitator", (CoreBlock) coreSpark) {{
            requirements(Category.effect, with(EctoItems.bismuth, 900, EctoItems.zinc, 450, Items.graphite, 450));

            health = 1300;
            itemCapacity = 500;

        }};

        improvedContainer = new MarkedStorageBlock("improved-container") {{
            requirements(Category.effect, with(EctoItems.chromium, 40, EctoItems.zinc, 65));
            size = 2;
            itemCapacity = 400;
            scaledHealth = 110;

        }};

        improvedVault = new MarkedStorageBlock("improved-vault") {{
            requirements(Category.effect, with(Items.thorium, 100, EctoItems.chromium, 110, Items.silicon, 45));
            size = 3;
            itemCapacity = 1100;
            scaledHealth = 110;

        }};

        sentinel = new AmmoTargetItemTurret("sentinel") {{
            requirements(Category.turret, with(EctoItems.bismuth, 120, Items.graphite, 100));
            Effect sfe = EctoFx.shootTurretBigColor;

            ammo(
                    EctoItems.bismuth, new BasicBulletType(16, 35) {{
                        width = 14f;
                        height = 15f;
                        lifetime = 10;
                        hitSize = 10f;
                        shootEffect = sfe;
                        smokeEffect = Fx.none;
                        ammoMultiplier = 1;

                        pierce = false;
                        pierceBuilding = false;

                        collidesAir = false;

                        buildingDamageMultiplier = 0.3f;

                        hitColor = backColor = trailColor = Pal.darkMetal;
                        frontColor = EctoPal.darkGreenShot;
                        trailWidth = 2.1f;
                        trailLength = 5;
                        hitEffect = Fx.blastExplosion;
                        despawnEffect = Fx.hitBulletColor;

                        splashDamageRadius = 1.2f * 8f;
                        splashDamage = 55f;
                        scaledSplashDamage = true;

                        knockback = 0.6f;
                    }},

                    Items.graphite, new BasicBulletType(16.6666666f, 55) {{
                        width = 16f;
                        height = 17f;
                        lifetime = 12;

                        hitSize = 8f;
                        shootEffect = sfe;
                        smokeEffect = Fx.none;
                        ammoMultiplier = 2;
                        rangeChange = 5f * 8f;

                        collidesGround = false;

                        hitColor = backColor = trailColor = Pal.graphiteAmmoBack;
                        frontColor = Pal.graphiteAmmoFront;
                        trailWidth = 1.4f;
                        trailLength = 4;
                        hitEffect = despawnEffect = Fx.hitBulletColor;

                        fragBullets = 4;
                        fragSpread = 30f;
                        fragRandomSpread = 3f;
                        fragVelocityMin = 1f;

                        knockback = 0.4f;

                        fragBullet = new BasicBulletType(6.4f, 15) {{
                            lifetime = 11f;

                            width = 6f;
                            height = 8f;

                            hitSize = 5f;

                            targetGround = false;
                            homingPower = 0.2f;

                            hitColor = backColor = trailColor = Pal.graphiteAmmoBack;
                            frontColor = Pal.graphiteAmmoFront;
                            trailWidth = 0.9f;
                            trailLength = 2;
                            hitEffect = despawnEffect = Fx.hitBulletColor;
                        }};
                    }}
            );

            shootSound = Sounds.shootScepter;

            targetUnderBlocks = false;
            shake = 2.85f;
            ammoPerShot = 2;
            drawer = new DrawTurret("ectorum-") {{
                parts.add(new RegionPart("-barrel") {{
                    progress = PartProgress.recoil.curve(Interp.pow2Out);
                    moveY = -3.2f;
                    under = true;
                    recoilTime = 40f;
                    heatColor = new Color(Pal.turretHeat).a(0.6f);
                }});
            }};

            cooldownTime = 35;

            shootY = 7f;
            outlineColor = Color.valueOf("1a2317");

            size = 2;
            itemCapacity = 15;
            envEnabled |= Env.space;
            reload = 50f;
            recoil = 0.3f;
            range = 20f * 8f;
            shootCone = 3f;
            scaledHealth = 200;
            rotateSpeed = 1.5f;
            researchCost = with(EctoItems.bismuth, 450, Items.graphite, 300);

            coolantMultiplier = 2f;
            coolant = consume(new ConsumeLiquid(Liquids.water, 15f / 60f));
            limitRange(12f);
        }};

        brazier = new ItemTurret("brazier") {{
            requirements(Category.turret, with(EctoItems.bismuth, 300, Items.silicon, 150, Items.graphite, 80));
            researchCostMultiplier = 0.8f;

            drawer = new DrawTurret("ectorum-") {{
                parts.addAll(
                        new RegionPart("-barrel") {{
                            progress = PartProgress.recoil.curve(Interp.pow2Out);
                            moveY = -1.2f;
                            under = true;
                            recoilTime = 8f;
                        }},
                        new RegionPart("-overlay") {{
                            drawRegion = false;
                            heatColor = Color.valueOf("ffaf54").a(0.6f);
                            heatProgress = PartProgress.warmup;
                        }},
                        new RegionPart("-flap") {{
                            progress = PartProgress.recoil.blend(PartProgress.warmup.curve(Interp.pow2), 0.35f);
                            moveY = -3.2f;
                            recoilTime = 8f;
                            heatColor = new Color(Pal.turretHeat).a(0.6f);
                        }},

                        new RegionPart("-top"),

                        new RegionPart("-blade") {{
                            heatProgress = PartProgress.warmup;
                            heatColor = Color.sky.cpy().a(0.9f);
                            mirror = true;
                            under = true;
                            moveY = -1f;
                            moveX = 0.15f;
                            moveRot = -8;
                        }}
                );
            }};

            ammo(
                    EctoItems.zinc, new BasicBulletType(10f, 130, "circle-bullet") {{
                        width = height = 11;
                        shrinkY = 0;
                        velocityRnd = 0.11f;
                        collidesGround = collidesAir = true;
                        collidesTiles = false;
                        shootEffect = Fx.shootBig2;
                        smokeEffect = Fx.shootSmokeDisperse;
                        frontColor = Color.valueOf("ffe6c9");
                        backColor = trailColor = hitColor = Color.valueOf("f7a677");
                        ammoMultiplier = 3f;
                        trailEffect = EctoFx.trailBulletSparks;
                        trailChance = 0.6f;
                        lifetime = 30f;
                        trailRotation = true;

                        status = EctoStatusEffects.zinced;
                        statusDuration = 2.8f * 60f;

                        hitEffect = despawnEffect = new MultiEffect(Fx.hitBulletColor, EctoFx.bulletDespawnSparks);

                        weaveScale = 6;
                        weaveMag = 0.9f;
                    }}
            );

            range = 35f * 8f;
            trackingRange = 1.1f * range;
            rotateSpeed = 3.2f;

            reload = 15;
            size = 3;
            scaledHealth = 130;
            inaccuracy = 4;
            outlineColor = Color.valueOf("2f2b2d");
            shootWarmupSpeed = 0.04f;
            minWarmup = 0.98f;
            warmupMaintainTime = 60f;
            squareSprite = false;

            consumePower(120f / 60f);
        }};

        cascade = new PressureTurret("cascade") {{
            requirements(Category.turret, with(EctoItems.bismuth, 150, Items.graphite, 120, Items.silicon, 90, EctoItems.sulfide, 45));
            researchCostMultiplier = 0.9f;

            drawer = new DrawPressureTurret("ectorum-") {{
                for (int i = 0; i < 2; i++) {
                    int index = i;
                    parts.add(new RegionPart("-barrel-" + (i == 0 ? "l" : "r")) {{
                        progress = PartProgress.recoil.curve(Interp.pow3In);
                        heatProgress = PartProgress.recoil.blend(PartProgress.heat, 0.45f);
                        recoilIndex = index;
                        recoilTime = 22f;
                        cooldownTime = 32f;
                        under = true;
                        moveY = -1.5f;
                        heatColor = new Color(Pal.turretHeat).a(0.6f);
                    }});
                }

                pressureWindow.opacity = 0.8f;
                pressureWindow.noiseScale = 40f;
                pressureWindow.activity = b -> b instanceof PressureTurretBuild t ? t.shootHeat : 0f;
            }};

            float spd = 8f, lft = 19.25f, damage = 32f;

            // сухой залп
            shootType = new PressureBlastBulletType(spd, damage) {{
                lifetime = lft;
                width = 14f;
                height = 20f;
                hitSize = 8f;
                knockback = 6f;
                pierceCap = 2;
                buildingDamageMultiplier = 0.25f;
                backColor = hitColor = trailColor = Color.valueOf("d8e0e3");
                frontColor = Color.white;
                trailWidth = 5f;
                trailLength = 4;
                shootEffect = Fx.shootBigColor;
                smokeEffect = Fx.shootSmokeSquareSparse;
                hitEffect = despawnEffect = Fx.hitSquaresColor;
                puddleAmount = 0f;
            }};

            ammo(
                    Liquids.water, new PressureBlastBulletType(spd, damage, Liquids.water) {{
                        lifetime = lft;
                        width = 14f;
                        height = 20f;
                        hitSize = 8f;
                        knockback = 8f;
                        pierceCap = 2;
                        buildingDamageMultiplier = 0.25f;
                        trailWidth = 5f;
                        trailLength = 4;
                        statusDuration = 60f * 5f;
                        puddleAmount = 10f;
                        shootEffect = Fx.shootBigColor;
                        smokeEffect = Fx.shootSmokeSquareSparse;
                        hitEffect = despawnEffect = Fx.hitSquaresColor;
                    }},

                    EctoLiquids.sulfurSolution, new PressureBlastBulletType(spd, damage, EctoLiquids.sulfurSolution) {{
                        lifetime = lft;
                        width = 14f;
                        height = 20f;
                        hitSize = 8f;
                        knockback = 6f;
                        pierceCap = 2;
                        buildingDamageMultiplier = 0.3f;
                        trailWidth = 5f;
                        trailLength = 4;
                        status = StatusEffects.corroded;
                        statusDuration = 60f * 3f;
                        puddleAmount = 10f;
                        shootEffect = Fx.shootBigColor;
                        smokeEffect = Fx.shootSmokeSquareSparse;
                        hitEffect = despawnEffect = Fx.hitSquaresColor;
                    }},

                    EctoLiquids.sulfuricAcid, new PressureBlastBulletType(spd, damage, EctoLiquids.sulfuricAcid) {{
                        lifetime = lft;
                        width = 14f;
                        height = 20f;
                        hitSize = 8f;
                        knockback = 4f;
                        pierceCap = 2;
                        buildingDamageMultiplier = 0.3f;
                        trailWidth = 5f;
                        trailLength = 4;
                        status = StatusEffects.corroded;
                        statusDuration = 60f * 7f;
                        puddleAmount = 12f;
                        shootEffect = Fx.shootBigColor;
                        smokeEffect = Fx.shootSmokeSquareSparse;
                        hitEffect = despawnEffect = Fx.hitSquaresColor;
                    }}
                    /*
                    EctoLiquids.boricAcid, new PressureBlastBulletType(7f, 54f, EctoLiquids.boricAcid) {{
                        lifetime = 22f;
                        width = 14f;
                        height = 20f;
                        hitSize = 8f;
                        knockback = 6f;
                        pierceCap = 2;
                        buildingDamageMultiplier = 0.25f;
                        trailWidth = 5f;
                        trailLength = 4;
                        status = StatusEffects.sapped;
                        statusDuration = 60f * 6f;
                        puddleAmount = 10f;
                        shootEffect = Fx.shootBigColor;
                        smokeEffect = Fx.shootSmokeSquareSparse;
                        hitEffect = despawnEffect = Fx.hitSquaresColor;
                    }},
                    EctoLiquids.thermoplasma, new PressureBlastBulletType(7f, 80f, EctoLiquids.thermoplasma) {{
                        lifetime = 22f;
                        width = 14f;
                        height = 20f;
                        hitSize = 8f;
                        knockback = 5f;
                        pierceCap = 2;
                        buildingDamageMultiplier = 0.4f;
                        trailWidth = 5f;
                        trailLength = 4;
                        status = StatusEffects.melting;
                        statusDuration = 60f * 4f;
                        makeFire = true;
                        incendAmount = 1;
                        incendChance = 0.3f;
                        puddleAmount = 0f;
                        shootEffect = Fx.shootBigColor;
                        smokeEffect = Fx.shootSmokeSquareSparse;
                        hitEffect = despawnEffect = Fx.hitSquaresColor;
                    }}
                    */
            );

            shoot = new ShootMulti(
                    new ShootAlternate(4f),
                    new ShootSpread(8, 3f) {{
                        shotDelay = 0.2f;
                    }}
            ) {{
                shots = 8;
            }};

            shootY = 12f;
            recoils = 2;
            recoil = 2f;
            inaccuracy = 2f;
            velocityRnd = 0.12f;
            shake = 1.5f;
            shootSound = Sounds.shootDiffuse;

            range = 140f;
            rotateSpeed = 2.5f;
            shootCone = 25f;
            reload = 16f;
            size = 3;
            scaledHealth = 190;
            outlineColor = Color.valueOf("2f2b2d");
            squareSprite = false;

            pressurePerShot = 1.8f;
            chargePressure = 1.9f;
            criticalPressure = 15f;
            superCriticalPressure = 18f;
            outflowTanhFactor = 66f;
            outflowExponentCoefficient = 14f;
            explodesOnSuperCritical = true;

            liquidCapacity = 30f;
            liquidPerShot = 1.5f;
        }};

        mechAssemblyUnit = new UnitFactory("mech-assembly-unit") {{
            requirements(Category.units, with(EctoItems.bismuth, 200, Items.silicon, 130));

            size = 3;
            configurable = true;
            plans.add(new UnitPlan(EctoUnitTypes.fist, 35f * 60f, with(EctoItems.bismuth, 30, Items.silicon, 45)));
            regionSuffix = "-awake";
            fogRadius = size;
            researchCost = with(EctoItems.bismuth, 600, Items.silicon, 150);
            consumePower(100f / 60f);
        }};

        spiderAssemblyUnit = new UnitFactory("spider-assembly-unit") {{
            requirements(Category.units, with(EctoItems.bismuth, 110, Items.silicon, 180, EctoItems.zinc, 100));

            size = 3;
            configurable = true;
            plans.add(new UnitPlan(EctoUnitTypes.echo, 40f * 60f, with(EctoItems.bismuth, 30, Items.silicon, 65, EctoItems.zinc, 45)));
            regionSuffix = "-awake";
            fogRadius = size;
            researchCostMultiplier = 0.85f;
            consumePower(100f / 60f);
        }};

        airAssemblyUnit = new UnitFactory("air-assembly-unit") {{
            requirements(Category.units, with(EctoItems.bismuth, 110, Items.silicon, 180, Items.graphite, 50));

            size = 3;
            configurable = true;
            plans.add(new UnitPlan(EctoUnitTypes.discharge, 35f * 60f, with(EctoItems.bismuth, 45, Items.silicon, 65, Items.graphite, 40)));
            regionSuffix = "-awake";
            fogRadius = size;
            researchCostMultiplier = 1.4f;
            consumePower(90f / 60f);
        }};

        groundReassemblyUnit = new BranchReconstructor("ground-reassembly-unit") {{
            requirements(Category.units, with(EctoItems.bismuth, 120, Items.silicon, 100, EctoItems.chromium, 60));

            size = 3;
            configurable = true;
            plans.addAll(
                    new UpgradePlan(EctoUnitTypes.fist, EctoUnitTypes.sickle, 40f * 60f),
                    new UpgradePlan(EctoUnitTypes.echo, EctoUnitTypes.whisper, 50f * 60f)
            );
            regionSuffix = "-awake";
            fogRadius = size;
            researchCostMultiplier = 1.4f;

            defaultRequirements = with(EctoItems.bismuth, 80, Items.silicon, 110, EctoItems.chromium, 60);
            constructTime = 60f * 60f;
            consumePower(250f / 60f);
        }};

        chromedPayloadConveyor = new PayloadConveyor("chromed-payload-conveyor") {{
            requirements(Category.units, with(EctoItems.chromium, 15));
            moveTime = 35f;
            canOverdrive = false;
            health = 800;
            researchCostMultiplier = 4f;
            underBullets = true;
        }};

        chromedPayloadRouter = new PayloadRouter("chromed-payload-router") {{
            requirements(Category.units, with(EctoItems.chromium, 20));
            moveTime = 35f;
            health = 800;
            canOverdrive = false;
            researchCostMultiplier = 4f;
            underBullets = true;
        }};
    }
}