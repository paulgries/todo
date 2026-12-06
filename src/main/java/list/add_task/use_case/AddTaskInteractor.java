package list.add_task.use_case;

import todo.TodoDataAccess;
import todo.domain.Task;
import todo.domain.TaskFactory;

/**
 * The Interactor for the Add Task Use Case. Builds a fresh task through the
 * injected {@link TaskFactory} — as CAWithBuilder's interactors receive their
 * factories in the constructor — validates the description, and writes the
 * task to the application-layer data access. Failures (blank descriptions)
 * route through the output boundary, never to the view.
 */
public final class AddTaskInteractor implements AddTaskInputBoundary {

    private final AddTaskOutputBoundary presenter;
    private final TaskFactory taskFactory;
    private final TodoDataAccess dataAccess;
    private final String validationMode;

    public AddTaskInteractor(
            AddTaskOutputBoundary presenter,
            TaskFactory taskFactory,
            TodoDataAccess dataAccess) {
        this(presenter, taskFactory, dataAccess, "standard");
    }

    public AddTaskInteractor(
            AddTaskOutputBoundary presenter,
            TaskFactory taskFactory,
            TodoDataAccess dataAccess,
            String validationMode) {
        this.presenter = presenter;
        this.taskFactory = taskFactory;
        this.dataAccess = dataAccess;
        this.validationMode = validationMode;
    }

    @Override
    public void execute(AddTaskInputData inputData) {
        final String raw = inputData.description();
        final String description = raw == null ? "" : raw.trim();
        // ANTI-PATTERN (long conditional): the validation policy is chosen by
        // switching on a mode string, and each branch inlines a whole
        // validation algorithm. Adding a policy means editing this method.
        // Strategy pattern fix: a TaskValidator interface with one class per
        // policy (Lenient/Standard/Strict), injected into the interactor.
        String error = null;
        if (validationMode.equals("lenient")) {
            if (description.isEmpty()) {
                error = "task description cannot be empty";
            }
        } else if (validationMode.equals("standard")) {
            if (description.isEmpty()) {
                error = "task description cannot be empty";
            } else if (description.length() > 200) {
                error = "task description is too long";
            } else if (description.contains("\n") || description.contains("\t")) {
                error = "task description cannot contain tabs or newlines";
            }
        } else if (validationMode.equals("strict")) {
            if (description.isEmpty()) {
                error = "task description cannot be empty";
            } else if (description.length() < 3 || description.length() > 80) {
                error = "task description must be 3 to 80 characters";
            } else if (description.chars().allMatch(Character::isDigit)) {
                error = "task description cannot be only digits";
            } else if (description.equals(description.toUpperCase())
                    && description.chars().anyMatch(Character::isLetter)) {
                error = "task description cannot be all caps";
            } else if (dataAccess.getTasks().stream()
                    .anyMatch(t -> t.description().equalsIgnoreCase(description))) {
                error = "task already exists";
            }
        } else {
            throw new IllegalStateException("unknown validation mode: " + validationMode);
        }
        if (error != null) {
            presenter.prepareFailView(error);
            return;
        }
        final Task task = taskFactory.create(description);
        dataAccess.addTask(task);
        presenter.prepareSuccessView(new AddTaskOutputData(dataAccess.getTasks()));
    }
}