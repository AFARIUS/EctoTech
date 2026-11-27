package ectotech.world.blocks.environment;

import arc.graphics.g2d.Draw;
import arc.math.Mathf;
import mindustry.world.Tile;
import mindustry.world.blocks.environment.TallBlock;

public class UnshadowedTallBlock extends TallBlock {

    public UnshadowedTallBlock(String name) {
        super(name);
        hasShadow = customShadow = false;
    }

    @Override
    public void init(){
        super.init();
        hasShadow = false;
    }

    @Override
    public void drawBase(Tile tile){
        float rot = Mathf.randomSeedRange(tile.pos() + 1, rotationRand);
        Draw.color();

        Draw.z(layer);
        Draw.rect(variants > 0 ? variantRegions[Mathf.randomSeed(tile.pos(), 0, Math.max(0, variantRegions.length - 1))] : region, tile.worldx(), tile.worldy(), rot);
    }
}
