package ectotech.world.blocks.environment;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;

import static mindustry.Vars.tilesize;

public class OwnEdgedFloor extends ParticledFloor {
    protected TextureRegion[][] ownEdges;

    public OwnEdgedFloor(String name) {
        super(name);
    }

    public OwnEdgedFloor(String name, int variants) {
        super(name, variants);
    }

    @Override
    public void load() {
        super.load();
        if (Core.atlas.has(name + "-edge")) {
            int cell = (int)(tilesize / Draw.scl);
            ownEdges = Core.atlas.find(name + "-edge").split(cell, cell);
        }
    }

    @Override
    protected TextureRegion[][] edges(int x, int y) {
        return ownEdges != null ? ownEdges : super.edges(x, y);
    }
}
