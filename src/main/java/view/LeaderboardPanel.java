package view;

import interface_adapter.save.LeaderboardViewModel;
import interface_adapter.save.LeaderboardViewModelListener;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;

/**
 * Shows the leaderboard next to the login and sign-up screens.
 */
public class LeaderboardPanel extends JPanel implements LeaderboardViewModelListener {
    private final LeaderboardViewModel viewModel;
    private final JTextArea leaderboardArea = new JTextArea(10, 18);

    public LeaderboardPanel(LeaderboardViewModel viewModel) {
        this.viewModel = viewModel;
        viewModel.addListener(this);

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(new JLabel("Leaderboard"), BorderLayout.NORTH);

        leaderboardArea.setEditable(false);
        add(new JScrollPane(leaderboardArea), BorderLayout.CENTER);
    }

    /** Called by the view model whenever the leaderboard presenter updates it. */
    @Override
    public void stateChanged() {
        leaderboardArea.setText(String.join("\n", viewModel.getState().getLeaderboardLines()));
    }
}