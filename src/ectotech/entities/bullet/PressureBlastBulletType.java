package ectotech.entities.bullet;

import arc.graphics.Color;
import arc.util.Nullable;
import mindustry.content.StatusEffects;
import mindustry.entities.Puddles;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.gen.Bullet;
import mindustry.type.Liquid;
import mindustry.world.Tile;

import static mindustry.Vars.world;

/**
 * Залп сжатого газа.
 * liquid == null — сухой залп; иначе цвет, статус и лужа берутся из жидкости.
 * Все поля задаются в init(), во время игры тип не мутирует.
 */
public class PressureBlastBulletType extends BasicBulletType {
    public @Nullable Liquid liquid;
    /** Объём лужи в точке попадания; 0 — не разливать. */
    public float puddleAmount = 10f;

    public PressureBlastBulletType(float speed, float damage) {
        super(speed, damage);
    }

    public PressureBlastBulletType(float speed, float damage, Liquid liquid) {
        super(speed, damage);
        this.liquid = liquid;
    }

    @Override
    public void init() {
        if (liquid != null) {
            backColor = hitColor = trailColor = liquid.color;
            frontColor = liquid.color.cpy().lerp(Color.white, 0.55f);

            // ванильный BulletType сам накладывает status при попадании
            if (status == StatusEffects.none && liquid.effect != StatusEffects.none) {
                status = liquid.effect;
            }
        }
        super.init();
    }

    @Override
    public void hit(Bullet b, float x, float y) {
        super.hit(b, x, y);
        spill(x, y);
    }

    @Override
    public void despawned(Bullet b) {
        super.despawned(b);
        if (!despawnHit) spill(b.x, b.y);
    }

    protected void spill(float x, float y) {
        if (liquid == null || puddleAmount <= 0f) return;

        Tile tile = world.tileWorld(x, y);
        if (tile != null) Puddles.deposit(tile, liquid, puddleAmount);
    }
}