package ectotech.world.geometry;

import arc.math.Mathf;
import arc.math.geom.Point2;
import arc.struct.Seq;
import mindustry.Vars;
import mindustry.content.Blocks;
import mindustry.gen.Building;
import mindustry.world.Tile;

public class BlockContactGeometry {

    private final Point2 scanPoint = new Point2();

    public Building source;
    public int side;


    public final Seq<Port> ports = new Seq<>();

    public int sideScale;
    public int contactTilesCount;
    public int airTilesCount;

    public float airFraction;

    public record Port(Building building, int targetSide, int contactTilesCount, float fraction) {
    }

    public void clear() {
        source = null;
        side = -1;
        ports.clear();
        sideScale = 0;
        contactTilesCount = 0;
        airTilesCount = 0;
        airFraction = 0f;
    }

    public static int opposite(int side) {
        return (side + 2) & 3;
    }

    public static int calculateContactTiles(Building source, Building other, int side) {
        side &= 3;

        float sourceHalf = source.block.size * Vars.tilesize / 2f;
        float otherHalf = other.block.size * Vars.tilesize / 2f;

        float sourceLeft = source.x - sourceHalf;
        float sourceRight = source.x + sourceHalf;
        float sourceBottom = source.y - sourceHalf;
        float sourceTop = source.y + sourceHalf;

        float otherLeft = other.x - otherHalf;
        float otherRight = other.x + otherHalf;
        float otherBottom = other.y - otherHalf;
        float otherTop = other.y + otherHalf;

        float epsilon = 0.01f;

        float overlap;

        switch (side) {
            case 0 -> { // right
                if (Math.abs(otherLeft - sourceRight) > epsilon) return 0;
                overlap = Math.min(sourceTop, otherTop) - Math.max(sourceBottom, otherBottom);
            }
            case 1 -> { // top
                if (Math.abs(otherBottom - sourceTop) > epsilon) return 0;
                overlap = Math.min(sourceRight, otherRight) - Math.max(sourceLeft, otherLeft);
            }
            case 2 -> { // left
                if (Math.abs(otherRight - sourceLeft) > epsilon) return 0;
                overlap = Math.min(sourceTop, otherTop) - Math.max(sourceBottom, otherBottom);
            }
            case 3 -> { // bottom
                if (Math.abs(otherTop - sourceBottom) > epsilon) return 0;
                overlap = Math.min(sourceRight, otherRight) - Math.max(sourceLeft, otherLeft);
            }
            default -> {
                return 0;
            }
        }

        if (overlap <= 0f) return 0;

        int tiles = Mathf.round(overlap / Vars.tilesize);
        return Math.max(tiles, 0);
    }

    public void rebuild(Building source, int side) {
        clear();

        this.source = source;
        this.side = side & 3;
        sideScale = source.block.size;

        if (source.isPayload()) return;

        for (int i = 0; i < sideScale; i++) {
            source.block.nearbySide(source.tile.x, source.tile.y, this.side, i, scanPoint);

            Tile tile = Vars.world.tile(scanPoint.x, scanPoint.y);

            if (tile == null) continue;

            if (tile.block() == Blocks.air) {
                airTilesCount++;
                continue;
            }

            Building other = tile.build;
            if (other == null || other == source || other.team != source.team) continue;

            boolean alreadyAdded = false;
            for (int j = 0; j < ports.size; j++) {
                if (ports.get(j).building() == other) {
                    alreadyAdded = true;
                    break;
                }
            }
            if (alreadyAdded) continue;

            int contact = calculateContactTiles(source, other, this.side);
            if (contact <= 0) continue;

            ports.add(new Port(other, opposite(this.side), contact, contact / (float)sideScale));
            contactTilesCount += contact;
        }

        contactTilesCount = Math.min(contactTilesCount, sideScale);
        airFraction = sideScale == 0 ? 0f : airTilesCount / (float)sideScale;
    }

    public static boolean hasEdgeContact(Building a, Building b) {
        for (int side = 0; side < 4; side++) {
            if (calculateContactTiles(a, b, side) > 0) {
                return true;
            }
        }
        return false;
    }
}
