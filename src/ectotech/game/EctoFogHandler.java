package ectotech.game;

import arc.Core;
import arc.Events;
import mindustry.game.EventType.GameOverEvent;
import mindustry.game.EventType.SectorCaptureEvent;
import mindustry.game.EventType.SectorLoseEvent;
import mindustry.game.Gamemode;
import mindustry.game.Team;
import mindustry.gen.Call;
import mindustry.type.Sector;

import static mindustry.Vars.net;
import static mindustry.Vars.state;

public final class EctoFogHandler {
    private static boolean installed;

    private EctoFogHandler(){}

    public static void install() {
        if (installed) return;
        installed = true;

        Events.on(SectorCaptureEvent.class, e -> {
            if (net.client() || e.sector != state.getSector() || !shouldClear()) return;

            setFogCleaned(e.sector, true);
            clearFog();
        });

        Events.on(SectorLoseEvent.class, e -> {
            if (net.client()) return;
            setFogCleaned(e.sector, false);
        });

        Events.on(GameOverEvent.class, e -> {
            if (net.client()) return;

            if (state.isCampaign()) {
                Sector sector = state.getSector();
                if (sector != null && e.winner != null && e.winner != state.rules.defaultTeam) {
                    setFogCleaned(sector, false);
                }
                return;
            }

            if (e.winner == null || e.winner == Team.derelict || !shouldClear()) return;
            clearFog();
        });
    }

    public static boolean shouldApply(Sector sector) {
        if (sector == null) return false;

        if (!sector.hasBase()) {
            setFogCleaned(sector, false);
            return false;
        }

        return isFogCleaned(sector) || sector.isCaptured();
    }

    public static boolean isFogCleaned(Sector sector) {
        return Core.settings.getBool(key(sector), false);
    }

    public static void setFogCleaned(Sector sector, boolean value) {
        if (sector == null) return;

        if (value) {
            Core.settings.put(key(sector), true);
        } else {
            Core.settings.remove(key(sector));
        }
    }

    private static String key(Sector sector) {
        return "ectotech-fog-cleared-" + sector.planet.name + "-" + sector.id;
    }

    private static boolean shouldClear() {
        return !state.isEditor() && state.rules.mode() != Gamemode.sandbox && EctoRules.of(state.rules).clearFogOnCapture;
    }

    private static void clearFog() {
        if (!state.rules.fog && !state.rules.staticFog) return;

        state.rules.fog = false;
        state.rules.staticFog = false;

        Call.setRules(state.rules);
    }
}