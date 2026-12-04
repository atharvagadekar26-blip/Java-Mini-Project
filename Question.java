/**
 * Abstract base class for every type of question.
 * Child classes (MCQQuestion, TrueFalseQuestion) must provide their own
 * options, correct answer and evaluation logic  ->  INHERITANCE + POLYMORPHISM.
 */
public abstract class Question {

    private final String text;   // the question itself
    private final int marks;     // marks for a correct answer

    public Question(String text, int marks) {
        this.text = text;
        this.marks = marks;
    }

    public String getText() {
        return text;
    }

    public int getMarks() {
        return marks;
    }

    /** The choices shown to the user (4 options for MCQ, 2 for True/False). */
    public abstract String[] getOptions();

    /** The correct answer as text (used on the result screen). */
    public abstract String getCorrectAnswer();

    /** Name of the question type, e.g. "MCQ" or "True/False". */
    public abstract String getType();

    /**
     * Checks the answer. Every child class evaluates in its own way.
     *
     * @return true if the answer is correct
     * @throws InvalidAnswerException if the answer is empty or not a valid option
     */
    public abstract boolean checkAnswer(String answer) throws InvalidAnswerException;

    /**
     * Shared helper: makes sure the answer is not empty and is one of the options.
     * Child classes call this before comparing with the correct answer.
     */
    protected void validate(String answer) throws InvalidAnswerException {
        if (answer == null || answer.trim().isEmpty()) {
            throw new InvalidAnswerException("No answer was given.");
        }
        for (String option : getOptions()) {
            if (option.equalsIgnoreCase(answer.trim())) {
                return; // valid
            }
        }
        throw new InvalidAnswerException("'" + answer + "' is not a valid option.");
    }
}
