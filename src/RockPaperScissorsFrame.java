import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

public class RockPaperScissorsFrame extends JFrame {
    private JButton btnRock;
    private JButton btnPaper;
    private JButton btnScissors;
    private JButton btnQuit;
    private JTextField tfPlayerWins;
    private JTextField tfComputerWins;
    private JTextField tfTies;
    private JTextArea taResults;

    private int playerWins = 0;
    private int computerWins = 0;
    private int ties = 0;

    private int countR = 0;
    private int countP = 0;
    private int countS = 0;
    private String lastPlayerMove = null;

    private final Strategy cheat = new Cheat();
    private final Strategy randomStrategy = new RandomStrategy();
    private final Strategy leastUsed = new LeastUsed();
    private final Strategy mostUsed = new MostUsed();
    private final Strategy lastUsed = new LastUsed();

    private final Random rng = new Random();

    public RockPaperScissorsFrame() {
        super("Rock Paper Scissors Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel top = new JPanel();
        top.setBorder(new TitledBorder("Choose"));
        btnRock = new JButton("Rock");
        btnRock.setActionCommand("R");
        btnPaper = new JButton("Paper");
        btnPaper.setActionCommand("P");
        btnScissors = new JButton("Scissors");
        btnScissors.setActionCommand("S");
        btnQuit = new JButton("Quit");
        btnQuit.setActionCommand("Q");
        top.add(btnRock);
        top.add(btnPaper);
        top.add(btnScissors);
        top.add(btnQuit);
        add(top, BorderLayout.NORTH);

        JPanel stats = new JPanel(new GridLayout(3, 2, 8, 8));
        stats.setBorder(new TitledBorder("Stats"));
        stats.add(new JLabel("Player Wins"));
        tfPlayerWins = new JTextField("0", 6);
        tfPlayerWins.setEditable(false);
        stats.add(tfPlayerWins);
        stats.add(new JLabel("Computer Wins"));
        tfComputerWins = new JTextField("0", 6);
        tfComputerWins.setEditable(false);
        stats.add(tfComputerWins);
        stats.add(new JLabel("Ties"));
        tfTies = new JTextField("0", 6);
        tfTies.setEditable(false);
        stats.add(tfTies);
        add(stats, BorderLayout.EAST);

        taResults = new JTextArea(12, 40);
        taResults.setEditable(false);
        JScrollPane scroll = new JScrollPane(taResults);
        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(new TitledBorder("Results"));
        center.add(scroll, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        ActionListener listener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent ae) {
                String cmd = ae.getActionCommand();
                if ("Q".equals(cmd)) {
                    dispose();
                    return;
                }
                String playerMove = cmd;
                if ("R".equals(playerMove)) countR++;
                if ("P".equals(playerMove)) countP++;
                if ("S".equals(playerMove)) countS++;

                int p = rng.nextInt(100) + 1;
                Strategy chosen;
                String label;
                if (p <= 10) {
                    chosen = cheat;
                    label = "Cheat";
                } else if (p <= 30) {
                    chosen = leastUsed;
                    label = "Least Used";
                } else if (p <= 50) {
                    chosen = mostUsed;
                    label = "Most Used";
                } else if (p <= 70) {
                    chosen = lastUsed;
                    label = "Last Used";
                } else {
                    chosen = randomStrategy;
                    label = "Random";
                }

                String computerMove = chosen.getMove(playerMove);
                String outcome = decide(playerMove, computerMove);
                taResults.append(resultLine(playerMove, computerMove, outcome, label) + "\n");
                updateStats(outcome);
                lastPlayerMove = playerMove;
            }
        };

        btnRock.addActionListener(listener);
        btnPaper.addActionListener(listener);
        btnScissors.addActionListener(listener);
        btnQuit.addActionListener(listener);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private String decide(String p, String c) {
        if (p.equals(c)) return "TIE";
        if (p.equals("R") && c.equals("S")) return "PLAYER";
        if (p.equals("P") && c.equals("R")) return "PLAYER";
        if (p.equals("S") && c.equals("P")) return "PLAYER";
        return "COMPUTER";
    }

    private String resultLine(String p, String c, String outcome, String strat) {
        String pW = word(p);
        String cW = word(c);
        if ("TIE".equals(outcome)) return pW + " vs " + cW + " (Tie) (Computer: " + strat + ")";
        String phrase;
        if ((p.equals("R") && c.equals("S")) || (c.equals("R") && p.equals("S"))) phrase = "Rock breaks Scissors";
        else if ((p.equals("P") && c.equals("R")) || (c.equals("P") && p.equals("R"))) phrase = "Paper covers Rock";
        else phrase = "Scissors cut Paper";
        String winner = "PLAYER".equals(outcome) ? "Player wins" : "Computer wins";
        return phrase + " (" + winner + ") (Computer: " + strat + ")";
    }

    private String word(String m) {
        if ("R".equals(m)) return "Rock";
        if ("P".equals(m)) return "Paper";
        return "Scissors";
    }

    private void updateStats(String outcome) {
        if ("PLAYER".equals(outcome)) {
            playerWins++;
            tfPlayerWins.setText(Integer.toString(playerWins));
        } else if ("COMPUTER".equals(outcome)) {
            computerWins++;
            tfComputerWins.setText(Integer.toString(computerWins));
        } else {
            ties++;
            tfTies.setText(Integer.toString(ties));
        }
    }

    private class LeastUsed implements Strategy {
        @Override
        public String getMove(String playerMove) {
            int r = countR, p = countP, s = countS;
            if (r <= p && r <= s) return "P";
            if (p <= r && p <= s) return "S";
            return "R";
        }
    }

    private class MostUsed implements Strategy {
        @Override
        public String getMove(String playerMove) {
            int r = countR, p = countP, s = countS;
            if (r >= p && r >= s) return "P";
            if (p >= r && p >= s) return "S";
            return "R";
        }
    }

    private class LastUsed implements Strategy {
        @Override
        public String getMove(String playerMove) {
            if (lastPlayerMove == null) return "R";
            if ("R".equals(lastPlayerMove)) return "P";
            if ("P".equals(lastPlayerMove)) return "S";
            return "R";
        }
    }
}
