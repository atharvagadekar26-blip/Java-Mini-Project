import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Main class: Online Examination System with a Swing GUI.
 * Screens: Start  ->  Exam  ->  Result   (switched using CardLayout)
 */
public class ExamGUI extends JFrame {

    private static final int EXAM_TIME_SECONDS = 5 * 60;   // 5 minutes

    // ---- exam data ----
    private final List<Question> questions = new ArrayList<>();
    private String[] userAnswers;
    private int current = 0;
    private int secondsLeft;
    private String studentName;

    // ---- GUI components ----
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    private JTextField nameField;

    private JLabel timerLabel, infoLabel, questionLabel;
    private JPanel optionsPanel;
    private ButtonGroup group = new ButtonGroup();
    private JButton prevButton, nextButton;
    private Timer timer;

    private JLabel scoreLabel;
    private JTextArea reviewArea;

    public ExamGUI() {
        setTitle("Online Examination System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(720, 520);
        setLocationRelativeTo(null);

        loadQuestions();

        root.add(buildStartPanel(), "start");
        root.add(buildExamPanel(), "exam");
        root.add(buildResultPanel(), "result");
        add(root);

        cards.show(root, "start");
    }

    // ------------------------------------------------------------
    // Question bank: a List<Question> holding both MCQ and True/False
    // objects  ->  POLYMORPHISM (the list type is the parent class).
    // ------------------------------------------------------------
    private void loadQuestions() {
        questions.add(new MCQQuestion("Which keyword is used to inherit a class in Java?",
                new String[] {"implements", "extends", "inherits", "super"}, 1, 2));
        questions.add(new TrueFalseQuestion("Java supports multiple inheritance using classes.", false, 1));
        questions.add(new MCQQuestion("Which of these is NOT a primitive data type in Java?",
                new String[] {"int", "boolean", "String", "char"}, 2, 2));
        questions.add(new TrueFalseQuestion("An abstract class can have constructors.", true, 1));
        questions.add(new MCQQuestion("Which block always executes, whether an exception occurs or not?",
                new String[] {"try", "catch", "finally", "throw"}, 2, 2));
        questions.add(new TrueFalseQuestion("The main() method must be declared static to start a Java program.", true, 1));
        questions.add(new MCQQuestion("Which concept lets one method name behave differently for different objects?",
                new String[] {"Encapsulation", "Polymorphism", "Abstraction", "Compilation"}, 1, 2));
        questions.add(new TrueFalseQuestion("A final class can be extended by other classes.", false, 1));
        questions.add(new MCQQuestion("Which class is the parent of all classes in Java?",
                new String[] {"Main", "System", "Object", "Class"}, 2, 2));
        questions.add(new TrueFalseQuestion("ArrayList can store primitive types like int directly.", false, 1));
    }

    // ------------------------------------------------------------
    // Screen 1: Start
    // ------------------------------------------------------------
    private JPanel buildStartPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Online Examination System");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        int totalMarks = 0;
        for (Question q : questions) {
            totalMarks += q.getMarks();
        }
        JLabel details = new JLabel("<html><div style='text-align:center'>"
                + questions.size() + " questions  |  " + totalMarks + " marks  |  "
                + (EXAM_TIME_SECONDS / 60) + " minutes</div></html>");
        details.setFont(new Font("SansSerif", Font.PLAIN, 15));
        details.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel nameLabel = new JLabel("Enter your name:");
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        nameField = new JTextField(18);
        nameField.setMaximumSize(new Dimension(250, 30));
        nameField.setHorizontalAlignment(JTextField.CENTER);

        JButton startButton = new JButton("Start Exam");
        startButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        startButton.addActionListener(e -> startExam());
        nameField.addActionListener(e -> startExam());   // Enter key also starts

        box.add(title);
        box.add(Box.createVerticalStrut(10));
        box.add(details);
        box.add(Box.createVerticalStrut(30));
        box.add(nameLabel);
        box.add(Box.createVerticalStrut(5));
        box.add(nameField);
        box.add(Box.createVerticalStrut(20));
        box.add(startButton);

        panel.add(box);
        return panel;
    }

    private void startExam() {
        try {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                throw new IllegalArgumentException("Please enter your name to begin.");
            }
            if (!name.matches("[A-Za-z .]+")) {
                throw new IllegalArgumentException("Name can contain only letters, spaces and dots.");
            }
            studentName = name;
        } catch (IllegalArgumentException ex) {          // exception handling for invalid input
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Name", JOptionPane.WARNING_MESSAGE);
            return;
        }

        userAnswers = new String[questions.size()];
        current = 0;
        secondsLeft = EXAM_TIME_SECONDS;

        showQuestion();
        updateTimerLabel();
        timer = new Timer(1000, e -> tick());
        timer.start();
        cards.show(root, "exam");
    }

    // ------------------------------------------------------------
    // Screen 2: Exam
    // ------------------------------------------------------------
    private JPanel buildExamPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // top bar: question info + timer
        JPanel top = new JPanel(new BorderLayout());
        infoLabel = new JLabel();
        infoLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        timerLabel = new JLabel();
        timerLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        top.add(infoLabel, BorderLayout.WEST);
        top.add(timerLabel, BorderLayout.EAST);

        // centre: question text + options
        JPanel centre = new JPanel(new BorderLayout(0, 15));
        questionLabel = new JLabel();
        questionLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        questionLabel.setVerticalAlignment(SwingConstants.TOP);

        optionsPanel = new JPanel();
        optionsPanel.setLayout(new BoxLayout(optionsPanel, BoxLayout.Y_AXIS));

        centre.add(questionLabel, BorderLayout.NORTH);
        centre.add(optionsPanel, BorderLayout.CENTER);

        // bottom: buttons
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        prevButton = new JButton("Previous");
        nextButton = new JButton("Next");
        prevButton.addActionListener(e -> goPrevious());
        nextButton.addActionListener(e -> goNext());
        bottom.add(prevButton);
        bottom.add(nextButton);

        panel.add(top, BorderLayout.NORTH);
        panel.add(centre, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    /** Displays the current question. Option buttons are created from getOptions(). */
    private void showQuestion() {
        Question q = questions.get(current);   // could be MCQ or True/False

        infoLabel.setText("Question " + (current + 1) + " of " + questions.size()
                + "   [" + q.getType() + ", " + q.getMarks() + " mark(s)]");
        questionLabel.setText("<html><body style='width:560px'>" + q.getText() + "</body></html>");

        optionsPanel.removeAll();
        group = new ButtonGroup();
        for (String option : q.getOptions()) {
            JRadioButton rb = new JRadioButton(option);
            rb.setActionCommand(option);
            rb.setFont(new Font("SansSerif", Font.PLAIN, 16));
            if (option.equals(userAnswers[current])) {
                rb.setSelected(true);          // restore earlier answer
            }
            group.add(rb);
            optionsPanel.add(rb);
            optionsPanel.add(Box.createVerticalStrut(8));
        }
        optionsPanel.revalidate();
        optionsPanel.repaint();

        prevButton.setEnabled(current > 0);
        nextButton.setText(current == questions.size() - 1 ? "Submit" : "Next");
    }

    /** Returns the selected option; throws an exception if nothing is selected. */
    private String getSelectedAnswer() throws InvalidAnswerException {
        ButtonModel selected = group.getSelection();
        if (selected == null) {
            throw new InvalidAnswerException("Please select an answer before continuing.");
        }
        return selected.getActionCommand();
    }

    private void goNext() {
        try {
            userAnswers[current] = getSelectedAnswer();
        } catch (InvalidAnswerException ex) {            // exception handling for invalid input
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No Answer Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (current == questions.size() - 1) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "Submit the exam now?", "Confirm Submit", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                finishExam();
            }
        } else {
            current++;
            showQuestion();
        }
    }

    private void goPrevious() {
        if (group.getSelection() != null) {              // save answer if one is chosen
            userAnswers[current] = group.getSelection().getActionCommand();
        }
        current--;
        showQuestion();
    }

    // ------------------------------------------------------------
    // Timer
    // ------------------------------------------------------------
    private void tick() {
        secondsLeft--;
        updateTimerLabel();
        if (secondsLeft <= 0) {
            if (group.getSelection() != null) {
                userAnswers[current] = group.getSelection().getActionCommand();
            }
            JOptionPane.showMessageDialog(this, "Time is up! Your exam will be submitted.");
            finishExam();
        }
    }

    private void updateTimerLabel() {
        timerLabel.setText(String.format("Time left: %02d:%02d", secondsLeft / 60, secondsLeft % 60));
        timerLabel.setForeground(secondsLeft <= 30 ? Color.RED : Color.BLACK);
    }

    // ------------------------------------------------------------
    // Screen 3: Result
    // ------------------------------------------------------------
    private JPanel buildResultPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        scoreLabel = new JLabel("", SwingConstants.CENTER);
        scoreLabel.setFont(new Font("SansSerif", Font.BOLD, 20));

        reviewArea = new JTextArea();
        reviewArea.setEditable(false);
        reviewArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        reviewArea.setLineWrap(true);
        reviewArea.setWrapStyleWord(true);

        JButton retryButton = new JButton("Take Exam Again");
        retryButton.addActionListener(e -> {
            nameField.setText("");
            cards.show(root, "start");
        });

        JPanel bottom = new JPanel();
        bottom.add(retryButton);

        panel.add(scoreLabel, BorderLayout.NORTH);
        panel.add(new JScrollPane(reviewArea), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    /** Evaluates all answers using polymorphism: q.checkAnswer() runs the child class version. */
    private void finishExam() {
        timer.stop();

        int score = 0, totalMarks = 0, correctCount = 0;
        StringBuilder review = new StringBuilder();

        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            totalMarks += q.getMarks();

            String status;
            try {
                if (q.checkAnswer(userAnswers[i])) {     // POLYMORPHIC CALL
                    score += q.getMarks();
                    correctCount++;
                    status = "Correct";
                } else {
                    status = "Wrong";
                }
            } catch (InvalidAnswerException ex) {        // unanswered / invalid answer
                status = "Not answered";
            }

            review.append("Q").append(i + 1).append(". ").append(q.getText()).append("\n");
            review.append("   Your answer   : ")
                  .append(userAnswers[i] == null ? "-" : userAnswers[i]).append("\n");
            review.append("   Correct answer: ").append(q.getCorrectAnswer()).append("\n");
            review.append("   Result        : ").append(status).append("\n\n");
        }

        double percent = (score * 100.0) / totalMarks;
        scoreLabel.setText("<html><div style='text-align:center'>" + studentName + ", you scored "
                + score + " / " + totalMarks + " (" + String.format("%.1f", percent) + "%)<br>"
                + correctCount + " of " + questions.size() + " correct  -  "
                + (percent >= 40 ? "PASS" : "FAIL") + "</div></html>");
        reviewArea.setText(review.toString());
        reviewArea.setCaretPosition(0);

        cards.show(root, "result");
    }

    // ------------------------------------------------------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ExamGUI().setVisible(true));
    }
}
