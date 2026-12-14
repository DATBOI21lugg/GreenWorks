package css490.model;

/** One machine placed on the grid. */
public final class Building {
    public final BuildingType type;
    public final int x;
    public final int y;

    public Building(BuildingType type, int x, int y) {
        this.type = type;
        this.x = x;
        this.y = y;
    }

    public int refund() {
        return type.cost / 2;
    }
}
