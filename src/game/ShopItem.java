package game;
// Implementat Tautul Danil
public class ShopItem {

    public enum Type {
        HEALING_POTION,
        FINN_BOOST
    }

    private final Type   type;
    private final String name;
    private final String description;
    private final int    cost;

    public ShopItem(Type type, String name, String description, int cost) {
        this.type        = type;
        this.name        = name;
        this.description = description;
        this.cost        = cost;
    }

    public Type   getType()        { return type; }
    public String getName()        { return name; }
    public String getDescription() { return description; }
    public int    getCost()        { return cost; }
}