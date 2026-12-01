package interface_adapter.save;

import java.util.ArrayList;
import java.util.List;

public class LeaderboardViewModel {
    public static final String VIEW_NAME = "save";

    private final List<LeaderboardViewModelListener> listeners = new ArrayList<>();
    private LeaderboardState state = new LeaderboardState();

    public LeaderboardState getState() {
        return state;
    }

    public void setState(LeaderboardState state) {
        this.state = state;
    }

    public String getViewName() {
        return VIEW_NAME;
    }

    public void addListener(LeaderboardViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (LeaderboardViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
