package css490.model;

/** One machine placed on the grid. */
public final class Building {
    public final BuildingType type;
    public final int x;
    public final int y;
    private boolean upgraded = false;
    private double productionSecondsPassed = 0;

    public Building(BuildingType type, int x, int y) {
        this.type = type;
        this.x = x;
        this.y = y;
    }

    public boolean upgraded() {
        return upgraded;
    }

    /** Each placed machine can receive one pollution upgrade. */
    public boolean upgrade() {
        if (upgraded) {
            return false;
        }
        upgraded = true;
        return true;
    }

    /** Returns how many new units this machine made since the last frame. */
    public int produce(float seconds) {
        if (type.productionSeconds <= 0) {
            return 0;
        }
        if (!Float.isFinite(seconds) || seconds <= 0) {
            return 0;
        }
        productionSecondsPassed += seconds;
        int produced = 0;
        while (productionSecondsPassed >= type.productionSeconds) {
            productionSecondsPassed -= type.productionSeconds;
            produced++;
        }
        return produced;
    }

    public double secondsUntilProduction() {
        if (type.productionSeconds <= 0) {
            return 0;
        }
        return type.productionSeconds - productionSecondsPassed;
    }

    public int refund() {
        int investment = type.cost;
        if (upgraded) {
            investment = investment + type.upgradeCost;
        }
        return investment / 2;
    }
}
