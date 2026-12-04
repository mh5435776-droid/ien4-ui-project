# To-Do List (ien4-ui-project)

**Demo video:** [https://drive.google.com/PASTE-YOUR-LINK-HERE](https://drive.google.com/file/d/1IYjCF8WcyYl_m4iCzFK_RJjme7qWBvk_/view?usp=sharing)

A desktop to-do list application written in **Java (Swing)** for the IEN4 UI course project.
It follows the full UI process: requirements, wireframes, implementation and usability testing.

> **Demo video:** TODO add the link to your 3 to 5 minute screen recording here.

## Features
- Add, view, edit and delete tasks (full CRUD)
- Title, description, due date, priority (radio buttons), category (combo box), completed (check box)
- Search as you type plus filters by status and priority; sortable columns
- Overdue tasks are marked in text ("(overdue)") and colour
- Input validation with error messages next to the field
- Report view (statistics) and Settings view (default priority, confirm delete, text size)
- Export visible tasks to CSV with a file chooser
- Menu bar, toolbar and keyboard shortcuts
- Data is saved automatically to `data/tasks.csv` and is still there after restart

## Keyboard shortcuts
(Use Cmd instead of Ctrl on macOS)

| Action | Shortcut |
|--------|----------|
| Add task | Ctrl+N |
| Edit task | Ctrl+E (or double-click a row) |
| Delete task | Delete |
| Mark done / undone | Ctrl+D |
| Search | Ctrl+F |
| Report | Ctrl+R |
| Export CSV | Ctrl+S |
| Settings | Ctrl+, |
| Exit | Ctrl+Q |

## Requirements
- Java JDK 11 or newer (no external libraries)

## How to install and run

### Eclipse
1. Clone or download this repository.
2. In Eclipse: **File > Import > General > Existing Projects into Workspace**, select the project folder, **Finish**.
3. Right-click `src/todo/Main.java > Run As > Java Application`.

### Command line
```bash
mkdir bin
javac -d bin $(find src -name "*.java")      # Windows PowerShell: javac -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp bin todo.Main
```
Run it from the project folder: the app stores its data in the `data/` folder of the current directory.

## Project structure
```
src/todo/Main.java              entry point
src/todo/model/                 Task, Priority, Settings, TaskStore (CSV persistence)
src/todo/controller/            TaskController (logic, validation, search/filter, statistics), StatusFilter
src/todo/view/                  MainFrame, TaskDialog, ReportDialog, SettingsDialog, TaskTableModel
docs/                           requirements, wireframes, heuristic evaluation, usability test, screenshots
```
The code is separated as MVC: the view never touches the data directly, it calls the controller.

## Documentation
- [Personas, user stories and requirements](docs/requirements.md)
- [Wireframes and navigation map](docs/wireframes.md)
- [Usability test results](docs/usability-test.md)
- [Nielsen heuristic evaluation](docs/heuristics.md)
- Screenshots: [docs/screenshots](docs/screenshots)

## User stories (summary)
See [docs/requirements.md](docs/requirements.md) for all 14 stories. Examples:
- As a student, I want to add a task with a title, due date and priority, so that I do not forget deadlines.
- As a user, I want to search and filter tasks, so that I can find what matters now.
- As a user, I want clear error messages next to the field, so that I know how to fix my input.

## Usability test summary
One external participant completed all 4 tasks (add a task, filter by priority, change settings, clear filters) in about 1 minute 55 seconds, including a short orientation. He hit only minor friction: a brief hesitation over the date format and uncertainty about whether the text size setting applies immediately. More test sessions are planned. Details: [docs/usability-test.md](docs/usability-test.md).

## Known issues
- Due dates are typed as text (yyyy-MM-dd); there is no date picker.
- No undo for delete (a confirmation dialog is shown instead).
- Data is stored relative to the folder the app is started from.
- Not tested on macOS and Linux.
