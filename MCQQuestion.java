/**
 * Multiple Choice Question: 4 options, exactly one is correct.
 */
public class MCQQuestion extends Question {

    private final String[] options;
    private final int correctIndex;   // 0 to 3

    public MCQQuestion(String text, String[] options, int correctIndex, int marks) {
        super(text, marks);
        this.options = options;
        this.correctIndex = correctIndex;
    }

    @Override
    public String[] getOptions() {
        return options;
    }

    @Override
    public String getCorrectAnswer() {
        return options[correctIndex];
    }

    @Override
    public String getType() {
        return "MCQ";
    }

    @Override
    public boolean checkAnswer(String answer) throws InvalidAnswerException {
        validate(answer);   // throws InvalidAnswerException if invalid
        return options[correctIndex].equalsIgnoreCase(answer.trim());
    }
}
