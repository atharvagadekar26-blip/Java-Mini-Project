# Online Examination System (Java Swing)

A simple online test with MCQ and True/False questions, a timer, and a result review screen.

## Files
| File | Purpose |
|---|---|
| `Question.java` | Abstract parent class (inheritance + polymorphism) |
| `MCQQuestion.java` | Child class: multiple choice |
| `TrueFalseQuestion.java` | Child class: true/false |
| `InvalidAnswerException.java` | Custom exception for invalid/missing answers |
| `ExamGUI.java` | Swing GUI + `main()` |

## How to run on Windows

### Option 1: VS Code
1. Install the **Extension Pack for Java** in VS Code.
2. Put all 5 `.java` files in one folder and open it with **File > Open Folder**.
3. Open `ExamGUI.java` and click **Run** above `main`.

### Option 2: Command Prompt
Open Command Prompt inside the folder and run:

```
javac *.java
java ExamGUI
```

(Requires JDK 11 or newer. Check with `java -version` and `javac -version`.)

## OOP concepts used
- **Inheritance**: `MCQQuestion` and `TrueFalseQuestion` extend `Question`.
- **Polymorphism**: a `List<Question>` holds both types; `q.checkAnswer()` runs the right version.
- **Abstraction**: `Question` is abstract, with abstract methods the children must implement.
- **Exception handling**: `InvalidAnswerException` (nothing selected / invalid option) and `IllegalArgumentException` (invalid name).

## Adding your own questions
In `ExamGUI.loadQuestions()`:
```java
questions.add(new MCQQuestion("Your question?", new String[] {"A", "B", "C", "D"}, 2, 2)); // 2 = index of correct option (C), 2 marks
questions.add(new TrueFalseQuestion("Your statement.", true, 1));
```
