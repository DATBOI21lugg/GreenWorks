package css490.model;

/** Edit names and prices here. Sprite filenames match the enum names. */
public enum BuildingType {
    RECYCLER("Recycler", 150),
    SMELTER("Ore Smelter", 250),
    PULPER("Pulper", 170),
    MILL("Paper mill", 300),
    SCRUBBER("Air scrubber", 240);

    public final String label;
    public final int cost;

    BuildingType(String label, int cost) {
        this.label = label;
        this.cost = cost;
    }
}
