package ectotech.world.meta;

/**
 * Раскладка сопел выхлопа. Передаётся как data в Effect.at().
 * Координаты считаются относительно центра постройки и направления выхлопа.
 * После первого выброса не мутировать: живые эффекты читают тот же объект.
 */
public class PressureOutFxGeometry {
    /** Число сопел в ряду поперёк направления выхлопа. */
    public int nozzles = 5;
    /** Шаг между соплами, мировые единицы. */
    public float spacing = 1.15f;
    /** Вынос ряда вперёд от центра постройки вдоль выхлопа. */
    public float forwardOffset = 4f;
    /** Дальность разлёта, мировые единицы. */
    public float travelDistance = 16f;
    /** Общий масштаб частиц. */
    public float sizeScl = 1f;

    public PressureOutFxGeometry() {}

    public PressureOutFxGeometry(int nozzles, float spacing, float forwardOffset) {
        this.nozzles = nozzles;
        this.spacing = spacing;
        this.forwardOffset = forwardOffset;
    }
}