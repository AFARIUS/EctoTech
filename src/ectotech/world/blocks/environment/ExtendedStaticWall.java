package ectotech.world.blocks.environment;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.math.geom.Point2;
import arc.struct.Seq;
import arc.util.Log;
import mindustry.world.Tile;
import mindustry.world.blocks.environment.StaticWall;

import static mindustry.Vars.tilesize;
import static mindustry.Vars.world;

/**
 * Статичная стена, у которой спрайты выступают за пределы клетки.
 * Ванильная нарезка -large пополам сдвигает четверти внутрь блока 2×2
 * и оставляет швы между соседними большими блоками. Здесь каждая четверть
 * вырезается по центру своей клетки с полем со всех сторон.
 */
public class ExtendedStaticWall extends StaticWall {
    /** Число вариантов -large. 0 — один ванильный name-large. */
    public int largeVariants = 0;

    /** Нарезки вариантов: [вариант][столбец][строка сверху]. */
    protected TextureRegion[][][] largeSplits;

    public ExtendedStaticWall(String name) {
        super(name);
    }

    @Override
    public void load() {
        super.load();

        Seq<TextureRegion> sources = new Seq<>();

        for (int i = 0; i < largeVariants; i++) {
            TextureRegion found = Core.atlas.find(name + "-large" + (i + 1));
            if (found.found()) sources.add(found);
            else Log.warn("[EctoTech] @: не найден спрайт @-large@.", name, name, i + 1);
        }

        //явных вариантов нет — работаем как раньше, с одним -large
        if (sources.isEmpty() && large.found()) sources.add(large);

        Seq<TextureRegion[][]> splits = new Seq<>();
        for (TextureRegion source : sources) {
            TextureRegion[][] result = splitLarge(source);
            if (result != null && result.length >= 2 && result[0].length >= 2) splits.add(result);
            else Log.warn("[EctoTech] @: large-вариант нарезан некорректно, пропущен.", name);
        }

        if (splits.isEmpty()) {
            largeSplits = null;
            return;
        }

        largeSplits = new TextureRegion[splits.size][][];
        for (int i = 0; i < splits.size; i++) largeSplits[i] = splits.get(i);

        //ванильное поле может читать чужой код: пусть указывает на первый вариант
        split = largeSplits[0];
    }

    /** Нарезка одного large-спрайта на четыре клетки с сохранением выступающих полей. */
    protected TextureRegion[][] splitLarge(TextureRegion source) {
        //клетка в пикселях спрайта: 8 мировых единиц × 4
        int cell = tilesize * 4;
        int extra = source.width - cell * 2;

        if (extra > 0 && source.width == source.height && extra % 2 == 0) {
            int pad = extra / 2, full = cell + pad * 2;
            TextureRegion[][] result = new TextureRegion[2][2];

            for (int cx = 0; cx < 2; cx++) {
                for (int cy = 0; cy < 2; cy++) {
                    //cy = 0 — верхний ряд, как в TextureRegion.split()
                    TextureRegion part = new TextureRegion(source, cx * cell, cy * cell, full, full);
                    part.scale = region.scale;
                    result[cx][cy] = part;
                }
            }

            return result;
        }

        if (extra > 0) {
            Log.warn("[EctoTech] @: ожидался квадратный large с чётным полем, получено @×@.", name, source.width, source.height);
        }

        //полей нет либо размер некорректен — ванильная нарезка пополам
        TextureRegion[][] result = source.split(source.width / 2, source.height / 2);
        if (result == null) return null;

        for (TextureRegion[] column : result) {
            for (TextureRegion part : column) part.scale = region.scale;
        }
        return result;
    }

    @Override
    public void drawBase(Tile tile) {
        //автотайлинг large-спрайты не использует
        if (autotile) {
            super.drawBase(tile);
            return;
        }

        int rx = tile.x / 2 * 2, ry = tile.y / 2 * 2;
        int groupSeed = Point2.pack(rx, ry);

        if (largeSplits != null && sameGroup(rx, ry) && Mathf.randomSeed(groupSeed) < 0.5f) {
            TextureRegion[][] variant = largeSplits.length == 1 ? largeSplits[0] : largeSplits[Mathf.randomSeed(groupSeed + 0x1F3B, 0, largeSplits.length - 1)];
            Draw.rect(variant[tile.x % 2][1 - tile.y % 2], tile.worldx(), tile.worldy());
        } else if (variants > 0) {
            Draw.rect(variantRegions[Mathf.randomSeed(tile.pos(), 0, Math.max(0, variantRegions.length - 1))], tile.worldx(), tile.worldy());
        } else {
            Draw.rect(region, tile.worldx(), tile.worldy());
        }

        if (tile.overlay().wallOre) {
            tile.overlay().drawBase(tile);
        }
    }

    /** Копия StaticWall.eq(): оригинал package-private и из другого пакета недоступен. */
    protected boolean sameGroup(int rx, int ry) {
        return rx < world.width() - 1 && ry < world.height() - 1
                && world.tile(rx, ry).block() == this
                && world.tile(rx + 1, ry).block() == this
                && world.tile(rx, ry + 1).block() == this
                && world.tile(rx + 1, ry + 1).block() == this;
    }
}