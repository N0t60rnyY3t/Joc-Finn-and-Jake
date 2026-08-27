package exception;

/**
 * Aruncată când jucătorul încearcă să folosească un obiect
 * care nu există în inventarul său.
 */
public class InventoryException extends Exception {

    private final String itemName;

    public InventoryException(String itemName) {
        super("Obiectul '" + itemName + "' nu există în inventar!");
        this.itemName = itemName;
    }

    public InventoryException(String itemName, String message) {
        super(message);
        this.itemName = itemName;
    }

    public String getItemName() {
        return itemName;
    }
}