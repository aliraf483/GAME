import javax.swing.*;
import java.awt.*;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class WordScrambleGame extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainPanel;

    private JTextField usernameField;
    private JLabel scrambledWordLabel;
    private JTextField answerField;
    private JLabel scoreLabel;
    private JLabel timerLabel;
    private JLabel hintLabel;

    private String currentWord;
    private int score = 0;
    private int wordIndex = 0;
    private int timeLeft = 60;

    private javax.swing.Timer timer;

    private ArrayList<String> easyWords = new ArrayList<>(
            Arrays.asList("JAVA", "CODE", "GAME", "BOOK", "TREE"));

    private ArrayList<String> mediumWords = new ArrayList<>(
            Arrays.asList("OBJECT", "STRING", "SWING", "METHOD", "CLASS"));

    private ArrayList<String> hardWords = new ArrayList<>(
            Arrays.asList("POLYMORPHISM", "ENCAPSULATION",
                    "ABSTRACTION", "INHERITANCE", "CONSTRUCTOR"));

    private ArrayList<String> selectedWords;

    public WordScrambleGame() {

        setTitle("Word Scramble Game");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(createLoginPanel(), "Login");
        mainPanel.add(createDifficultyPanel(), "Difficulty");
        mainPanel.add(createGamePanel(), "Game");

        add(mainPanel);

        cardLayout.show(mainPanel, "Login");
    }

    private JPanel createLoginPanel() {

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(5, 1, 10, 10));

        JLabel title = new JLabel("WORD SCRAMBLE GAME", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));

        usernameField = new JTextField();

        JButton loginBtn = new JButton("Login");

        loginBtn.addActionListener(e -> {

            String name = usernameField.getText().trim();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please Enter Username");
            } else {
                cardLayout.show(mainPanel, "Difficulty");
            }
        });

        panel.add(title);
        panel.add(new JLabel("Enter Username:"));
        panel.add(usernameField);
        panel.add(loginBtn);

        return panel;
    }

    private JPanel createDifficultyPanel() {

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(5, 1, 15, 15));

        JLabel label = new JLabel("Select Difficulty",
                SwingConstants.CENTER);

        label.setFont(new Font("Arial", Font.BOLD, 22));

        JButton easyBtn = new JButton("Easy");
        JButton mediumBtn = new JButton("Medium");
        JButton hardBtn = new JButton("Hard");

        easyBtn.addActionListener(e -> {
            selectedWords = easyWords;
            startGame();
        });

        mediumBtn.addActionListener(e -> {
            selectedWords = mediumWords;
            startGame();
        });

        hardBtn.addActionListener(e -> {
            selectedWords = hardWords;
            startGame();
        });

        panel.add(label);
        panel.add(easyBtn);
        panel.add(mediumBtn);
        panel.add(hardBtn);

        return panel;
    }

    private JPanel createGamePanel() {

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(9, 1, 10, 10));

        scrambledWordLabel = new JLabel("", SwingConstants.CENTER);
        scrambledWordLabel.setFont(new Font("Arial", Font.BOLD, 24));

        answerField = new JTextField();

        JButton submitBtn = new JButton("Submit Answer");
        JButton hintBtn = new JButton("Get Hint");

        scoreLabel = new JLabel("Score: 0", SwingConstants.CENTER);
        timerLabel = new JLabel("Time: 30", SwingConstants.CENTER);
        hintLabel = new JLabel("", SwingConstants.CENTER);

        submitBtn.addActionListener(e -> checkAnswer());

        hintBtn.addActionListener(e ->
                hintLabel.setText("Hint: Starts with "
                        + currentWord.charAt(0)));

        panel.add(new JLabel("Unscramble the Word",
                SwingConstants.CENTER));
        panel.add(scrambledWordLabel);
        panel.add(answerField);
        panel.add(submitBtn);
        panel.add(hintBtn);
        panel.add(hintLabel);
        panel.add(scoreLabel);
        panel.add(timerLabel);

        return panel;
    }

    private void startGame() {

        score = 0;
        wordIndex = 0;

        cardLayout.show(mainPanel, "Game");

        loadNextWord();

        startTimer();
    }

    private void loadNextWord() {

        if (wordIndex >= selectedWords.size()) {
            endGame();
            return;
        }

        currentWord = selectedWords.get(wordIndex);

        scrambledWordLabel.setText(scrambleWord(currentWord));

        answerField.setText("");
        hintLabel.setText("");
    }

    private String scrambleWord(String word) {

        List<Character> chars = new ArrayList<>();

        for (char c : word.toCharArray()) {
            chars.add(c);
        }

        Collections.shuffle(chars);

        StringBuilder sb = new StringBuilder();

        for (char c : chars) {
            sb.append(c);
        }

        return sb.toString();
    }

    private void checkAnswer() {

        String answer = answerField.getText()
                .trim()
                .toUpperCase();

        if (answer.equals(currentWord)) {

            score += 10;

            JOptionPane.showMessageDialog(this,
                    "Correct Answer!");

        } else {

            JOptionPane.showMessageDialog(this,
                    "Wrong Answer!");
        }

        scoreLabel.setText("Score: " + score);

        wordIndex++;

        loadNextWord();
    }

    private void startTimer() {

        timeLeft = 30;

        timerLabel.setText("Time: " + timeLeft);

        if (timer != null) {
            timer.stop();
        }

        timer = new javax.swing.Timer(1000, e -> {

            timeLeft--;

            timerLabel.setText("Time: " + timeLeft);

            if (timeLeft <= 0) {

                timer.stop();

                endGame();
            }
        });

        timer.start();
    }

    private void saveScore() {

        try {

            FileWriter writer = new FileWriter("scores.txt", true);

            String username = usernameField.getText();

            writer.write(username + " - " + score + "\n");

            writer.close();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this,
                    "Error Saving Score!");
        }
    }

    private void endGame() {

        if (timer != null) {
            timer.stop();
        }

        saveScore();

        JOptionPane.showMessageDialog(this,
                "Game Over!\nFinal Score: " + score);

        int option = JOptionPane.showConfirmDialog(
                this,
                "Play Again?",
                "Result",
                JOptionPane.YES_NO_OPTION);

        if (option == JOptionPane.YES_OPTION) {

            cardLayout.show(mainPanel, "Difficulty");

        } else {

            System.exit(0);
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
                new WordScrambleGame().setVisible(true));
    }
}