package ectotech.content;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.Rand;
import arc.math.geom.Vec2;
import ectotech.utilities.EctoMathf;
import ectotech.world.meta.PressureOutFxGeometry;
import mindustry.entities.Effect;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;

import static arc.graphics.g2d.Draw.color;
import static arc.graphics.g2d.Lines.stroke;
import static arc.math.Angles.randLenVectors;

public class EctoFx {
    public static final Rand rand = new Rand();
    public static final Vec2 v = new Vec2();

    public static final Effect

    quicksandPulverizeSmall = new Effect(30, e -> {
        randLenVectors(e.id, 3, e.fin() * 5f, (x, y) -> {
            color(e.color);
            Fill.square(e.x + x, e.y + y, e.fout() + 0.5f, 45);
        });
    }),

    regenParticleColor = new Effect(100f, e -> {
        color(e.color);

        Fill.square(e.x, e.y, e.fslope() * 1.5f + 0.14f, 45f);
    }),

    shootTurretBigColor = new Effect(9, e-> {
        float offset = e.fin() * 16 + 2;
        float offsetX = Mathf.cosDeg(e.rotation) * offset, offsetY = Mathf.sinDeg(e.rotation) * offset;
        color(e.color);
        Drawf.tri(e.x + offsetX, e.y + offsetY, 5 * e.fout() + 1, 9 * e.fout() + 3, e.rotation);
        Drawf.tri(e.x + offsetX, e.y + offsetY, 5 * e.fout() + 1,  9 * e.fin() + 3, e.rotation + 180);
        stroke(e.fout() * 2.75f);
        Lines.ellipse(e.x + (offsetX / 3), e.y + (offsetY / 3), 1.45f * e.fin() + 0.75f, 1.5f, 3, e.rotation);
    }),

    geyserBurst = new Effect(60, e-> {
        for (int i = 0; i < Mathf.round(Mathf.randomSeed(e.id, 3)); i++){
            // Дальность частички воды
            float range = Mathf.randomSeed(e.id + i, 2 * 8f, 5 * 8f);
            // Высота частицы
            float height = Mathf.randomSeed(e.id * 2L + i, 6, 24);
            // Направление частицы
            float rotation = Mathf.randomSeed(e.id + 3, 360);

            //Скаляр увеличения размера
            float growFactor = 0.05f;
            //Скаляр увеличения размера тени
            float shadowGrowFactor = 0.25f;

            float pX = EctoMathf.getOffsetVec(e.x, e.y, range * e.fin(), rotation).x, pY = EctoMathf.getOffsetVec(e.x, e.y, range * e.fin(), rotation).y;

            Vec2 pos = EctoMathf.toIsometric(height * Mathf.sinDeg(e.fin() * 180), pX, pY);

            Draw.z(Layer.effect);
            color(e.color);
            Fill.circle(pos.x, pos.y, (1 + 2 * e.fout() + height * Mathf.sinDeg(e.fin() * 180) * growFactor));

            Draw.z(Layer.darkness);
            color(Color.valueOf("000000").a((1- Mathf.sinDeg(e.fin() * 180) * 0.75f) * 0.5f));
            Fill.circle(pX, pY,  2 + Mathf.sinDeg(e.fin() * 180) * shadowGrowFactor);
        }
    }),

    trailBulletSparks = new Effect(45, e->{
        color(Color.white, e.color, e.fin());
        rand.setSeed(e.id);
        randLenVectors(e.id, 1, 3 + e.fin() * 3.75f, (x, y) -> {
            float height = rand.random(15, 19);
            Fill.square(e.x + x, EctoMathf.toIsometric(height * e.fin(), e.x + x, e.y + y).y, e.fout() + rand.random(0.15f, 0.2f), 45 + rand.nextFloat(45));
        });
    }),

    bulletDespawnSparks = new Effect(50, e->{
        color(Color.white, e.color, e.fin());
        rand.setSeed(e.id);
        randLenVectors(e.id, 9, 4 + e.fin() * 29, (x, y) -> {
            float height = rand.random(25, 35);
            Fill.square(e.x + x, EctoMathf.toIsometric(height * e.fin(), e.x + x, e.y + y).y, e.fout(Interp.circleOut) * rand.random(0.55f, 0.8f), 45 + rand.nextFloat(45));
        });
    }),

    pressureOut = new Effect(60f, 48f, e -> {
        if (!(e.data instanceof PressureOutFxGeometry g)) return;

        float ang = e.rotation;
        float bx = e.x + Angles.trnsx(ang, g.forwardOffset);
        float by = e.y + Angles.trnsy(ang, g.forwardOffset);

        Draw.color(e.color);

        for (int i = 0; i < g.nozzles; i++) {
            float side = (i - (g.nozzles - 1) / 2f) * g.spacing;
            float nx = bx + Angles.trnsx(ang + 90f, side);
            float ny = by + Angles.trnsy(ang + 90f, side);

            Draw.alpha(e.fout() / 5f);
            Angles.randLenVectors(e.id + i * 31L, 1, g.travelDistance * e.fin(), ang, 10f, (x, y) -> {
                Fill.circle(nx + x, ny + y, 3f * e.fin() * g.sizeScl);
            });

            Draw.alpha(e.fout() / 7f);
            Angles.randLenVectors(e.id + i * 31L + 3, 1, g.travelDistance * e.fin(), ang, 20f, (x, y) -> {
                Fill.rect(nx + x, ny + y, 5f * e.fin() * g.sizeScl, e.fin() * g.sizeScl, Mathf.angle(x, y));
            });
        }

        Draw.color();
    });
}
