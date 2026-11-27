package ectotech.content;

import arc.struct.Seq;
import mindustry.content.Items;
import mindustry.content.Liquids;
import mindustry.game.Objectives.*;

import static ectotech.content.EctoBlocks.*;
import static ectotech.content.EctoSectorPresets.*;
import static mindustry.content.TechTree.*;


public class EctorumTechTree {
    public static void load() {
        Seq<Objective> ectorumSector = Seq.with(new OnPlanet(EctoPlanets.ectorum));

        EctoPlanets.ectorum.techTree = nodeRoot("ectorum", coreSpark, true, () -> {

            // Item distribution tree
            node(pneumaticDuct, ectorumSector.copy().add(new Research(powerTransmitter)), () -> {
                node(pneumaticDuctRouter, () -> {
                    node(pneumaticDuctBridge, () -> {
                        node(armoredPneumaticDuct, () -> {

                        });
                    });

                    node(pneumaticOverflowDuct, () -> {
                        node(pneumaticUnderflowDuct);

                        node(improvedContainer, () -> {
                            node(improvedVault, () -> {});
                        });
                    });
                });
            });

            //Drills
            node(impulseBore, ectorumSector.copy().add(new Research(geyserTurbine)), () -> {
                node(rotorDrill, Seq.with(new OnSector(ancientCanyon)), () -> {
                });
            });


            //Power, Production, Liquid distribution tree
            node(geyserTurbine, ectorumSector, () -> {
                node(powerTransmitter, Seq.with(new Research(impulseBore)), () -> {
                    node(zincBattery, () -> {
                        node(zincBatteryLarge, Seq.with(new OnSector(ancientCanyon)), () -> {

                        });
                    });

                    node(regenUnit, Seq.with(new OnSector(ancientCanyon)), () -> {

                    });
                });

                node(cliffShredder, Seq.with(new OnSector(sanded_wasteland)), () -> {
                    node(highPressureSiliconSmelter, () -> {

                    });
                });

                node(compoundAssembler, Seq.with(new OnSector(foothills)), () -> {
                    node(sulfideCrucible, Seq.with(new OnSector(ruins), new Research(mechAssemblyUnit)), () -> {
                        node(steamCompressor, () -> {
                            node(outletValve, () -> {

                            });
                        });
                    });

                    node(pneumaticPump, () -> {
                        node(compositeConduit, () -> {
                            node(compositeLiquidJunction, () -> {
                                node(compositeBridgeConduit, () -> {
                                    node(armoredCompositeConduit, () -> {

                                    });
                                });

                                node(compositeLiquidRouter, () -> {
                                    node(compositeLiquidContainer, () -> {

                                    });
                                });
                            });
                        });
                    });
                });
            });

            //Turrets and walls tree
            node(radarDevice, Seq.with(new Research(powerTransmitter)), () -> {
                node(sentinel, ()  -> {
                    node(bismuthWall, () -> {
                        node(bismuthWallLarge, () -> {

                        });

                        node(darkScrapWall, Seq.with(new OnSector(sanded_wasteland)), () -> {
                            node(darkScrapWallLarge, () -> {});
                        });

                        node(zincCasing, Seq.with (new OnSector(sanded_wasteland)), () -> {
                            node(zincCasingLarge, () -> {

                            });
                        });
                    });

                    node(brazier, Seq.with(new OnSector(ancientCanyon)), () -> {
                        node(cascade, Seq.with(new SectorComplete(ruins)), () -> {

                        });
                    });
                });
            });

            //Cores and imitators tree
            node(coreSparkImitator, Seq.with(new OnSector(elderPlateau)), () -> {
                node(coreSunrise, () -> {

                });
            });

            //Units, unit constructors and unit distribution tree
            node(mechAssemblyUnit, Seq.with(new OnSector(sanded_wasteland)), () -> {
                node(EctoUnitTypes.fist);

                node(groundReassemblyUnit, Seq.with(new OnSector(recyclingFacility)), () -> {
                    node(EctoUnitTypes.sickle);
                    node(EctoUnitTypes.whisper);
                });

                node(spiderAssemblyUnit, Seq.with(new OnSector(ruins)), () -> {
                    node(EctoUnitTypes.echo);
                });

                node(airAssemblyUnit, Seq.with(new OnSector(metalRidge)), () -> {
                    node(EctoUnitTypes.discharge);
                });
            });

            //Sectors tree
            node(theHollow, () -> {
                node(sanded_wasteland, Seq.with(new SectorComplete(theHollow), new Research(impulseBore), new Research(powerTransmitter), new Research(sentinel)), () -> {
                    node(foothills, Seq.with(new SectorComplete(sanded_wasteland), new Research(highPressureSiliconSmelter), new Research(mechAssemblyUnit)), () -> {
                        node(ancientCanyon, Seq.with(new SectorComplete(foothills), new Research(compoundAssembler), new Research(compositeConduit)), () -> {

                            node(ruins, Seq.with(new SectorComplete(ancientCanyon), new Research(brazier), new Research(regenUnit)), () -> {

                                /*
                                 * Верхняя/горная ветка:
                                 * Ruins -> Elder Plateau -> Metal Ridge
                                 */
                                node(elderPlateau, Seq.with(new SectorComplete(ruins), new Research(sulfideCrucible)), () -> {
                                    node(metalRidge, Seq.with(new SectorComplete(elderPlateau), new Research(coreSparkImitator)), () -> {

                                    });
                                });

                                node(driedRiver, Seq.with(new SectorComplete(ruins)

                                        /*
                                         * TODO:
                                         * , new Research(sulfurProcessing)
                                         */
                                ), () -> {

                                    node(sulfuricSwamp, Seq.with(new SectorComplete(driedRiver)

                                            /*
                                             * TODO:
                                             * , new Research()
                                             */
                                    ), () -> {

                                        node(recyclingFacility, Seq.with(new SectorComplete(metalRidge), new SectorComplete(sulfuricSwamp)

                                                /*
                                                 * TODO:
                                                 * , new Research(chromium)
                                                 * , new Research(recyclingTechnology)
                                                 */
                                        ), () -> {
                                            /*
                                             * Финал первого технологического этапа.
                                             */
                                        });
                                    });
                                });
                            });
                        });
                    });
                });
            });

            // Items and liquids tree
            nodeProduce(EctoItems.bismuth, () -> {
                nodeProduce(EctoItems.zinc, () -> {
                });
                nodeProduce(Items.sand, () -> {
                    nodeProduce(Items.scrap, () -> {
                    });
                    nodeProduce(Items.graphite, () -> {
                        nodeProduce(EctoItems.lithium, () -> {

                        });
                    });
                    nodeProduce(Items.silicon, () -> {
                        nodeProduce(EctoItems.hydrodefensiveCompound, () -> {
                        });
                    });
                });
                nodeProduce(Liquids.water, () -> {
                });
                nodeProduce(EctoItems.sulfur, () -> {
                    nodeProduce(EctoLiquids.sulfurSolution, () -> {
                        nodeProduce(EctoLiquids.sulfuricAcid, () -> {
                            nodeProduce(EctoItems.teynorite, () -> {
                                nodeProduce(EctoItems.chromium, () -> {

                                });
                            });
                        });
                    });
                    nodeProduce(EctoItems.sulfide, () -> {
                    });
                });
            });
        });
    }
}