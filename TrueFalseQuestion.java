/**
 * True/False Question: only two options, "True" and "False".
 */
public class TrueFalseQuestion extends Question {

    private final boolean correctAnswer;

    public TrueFalseQuestion(String text, boolean correctAnswer, int marks) {
        super(text, marks);
        this.correctAnswer = correctAnswer;
    }

    @Override
    public String[] getOptions() {
        return new String[] {"True", "False"};
    }

    @Override
    public String getCorrectAnswer() {
        return correctAnswer ? "True" : "False";
    }

    @Override
    public String getType() {
        return "True/False";
    }

    @Override
    public boolean checkAnswer(String answer) throws InvalidAnswerException {
        validate(answer);   // throws InvalidAnswerException if invalid
        return getCorrectAnswer().equalsIgnoreCase(answer.trim());
    }
}
