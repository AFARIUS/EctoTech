package ectotech;

import arc.Events;
import arc.util.Log;
import arc.util.Time;
import ectotech.content.*;
import ectotech.game.EctoFogHandler;
import ectotech.game.EctoTeams;
import ectotech.graphics.EctoIconLoader;
import ectotech.graphics.EctoVanillaSpritesSwapper;
import ectotech.ui.EctoTeamsUI;
import ectotech.ui.dialogs.EctoCampaignRulesDialog;
import ectotech.ui.dialogs.EctoCustomRulesDialog;
import ectotech.world.blocks.defense.utils.CasedWallFactory;
import mindustry.Vars;
import mindustry.content.Items;
import mindustry.game.EventType;
import mindustry.game.Team;
import mindustry.mod.Mod;

public class EctoTech extends Mod {

    public static Team ectorumTeam;

    public EctoTech() {
        Log.info("Loaded EctoTech constructor.");

        Events.on(EventType.ModContentLoadEvent.class, e -> CasedWallFactory.generate());
    }

    @Override
    public void init() {
        EctoTeams.init();

        EctoFogHandler.install();

        Events.on(EventType.ClientLoadEvent.class, e -> {
            Vars.ui.campaignRules = new EctoCampaignRulesDialog();

            EctoIconLoader.install();
            EctoCustomRulesDialog.install();
            EctoTeamsUI.install();

            EctoVanillaSpritesSwapper.register(Items.sand, "sand");
            EctoVanillaSpritesSwapper.register(Items.graphite, "graphite");
            EctoVanillaSpritesSwapper.register(Items.silicon, "silicon");
            EctoVanillaSpritesSwapper.register(Items.thorium, "thorium");
            EctoVanillaSpritesSwapper.register(Items.scrap, "scrap");

            EctoLoadouts.register();

            EctoVanillaSpritesSwapper.updateUI();

            EctoVanillaSpritesSwapper.apply(Vars.state.isPlaying() && Vars.state.rules.planet == EctoPlanets.ectorum);

            Time.runTask(10f, () -> Log.info("EctoTech: Client loaded"));
        });

        Events.on(EventType.WorldLoadEvent.class, e -> {
            EctoVanillaSpritesSwapper.apply(Vars.state.rules.planet == EctoPlanets.ectorum);
        });

        Events.on(EventType.SectorCaptureEvent.class, e -> {

        });

        Events.on(EventType.ResetEvent.class, e -> EctoVanillaSpritesSwapper.apply(false));

        Log.info("EctoTech initialized.");
    }

    @Override
    public void loadContent() {
        Log.info("Loading EctoTech content...");

        EctoAttributes.load();
        EctoSounds.load();
        EctoItems.load();
        EctoLiquids.load();
        EctoStatusEffects.load();
        EctoUnitTypes.load();
        EctoShaders.load();
        EctoBlocks.load();
        EctoLoadouts.load();
        EctoPlanets.load();
        EctoSectorPresets.load();
        EctorumTechTree.load();

        Log.info("EctoTech content loaded successfully.");
    }
}