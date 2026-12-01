package use_case.combat.CombatAction;

public class CombatActionInputData {
    public enum Action {
        ATTACK,
        USE_ITEM
    }

    private final Action action;
    private final String itemName;

    public CombatActionInputData(Action action, String itemName) {
        this.action = action;
        this.itemName = itemName;
    }

    public Action getAction() {
        return action;
    }

    public String getItemName() {
        return itemName;
    }
}
