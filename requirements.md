# Requirements, Personas and User Stories

**Product:** To-Do List desktop application (Java Swing)

## 1. Target users

Students and busy professionals who want a fast, offline place to keep track of tasks and deadlines
without creating an account or learning a complex tool. They use a desktop or laptop, often alongside
other work, so the app must be quick to open and quick to use with the keyboard.

### Persona 1: Selin, university student (21)
- **Goals:** remember assignment deadlines, see what is urgent, tick things off.
- **Frustrations:** big project-management tools feel like overkill; phone apps are distracting.
- **Behaviour:** uses a laptop, likes keyboard shortcuts, adds many short tasks per day.
- **Needs from the app:** quick add, priorities, due dates with overdue highlighting, search.

### Persona 2: Mark, office worker (42)
- **Goals:** keep a small list of work and personal errands in one place.
- **Frustrations:** is not very technical, dislikes tiny buttons and unclear error messages.
- **Behaviour:** mostly uses the mouse, reviews the list once or twice a day.
- **Needs from the app:** obvious buttons, readable text (adjustable size), confirmation before deleting,
  clear messages when something is entered wrong.

## 2. User stories

| ID | Story |
|----|-------|
| US1 | As a student, I want to add a task with a title, due date and priority, so that I do not forget deadlines. |
| US2 | As a user, I want to see all my tasks in one sortable table, so that I can quickly see what is next. |
| US3 | As a user, I want to edit a task, so that I can fix mistakes or change a deadline. |
| US4 | As a user, I want to delete a task after a confirmation, so that I do not remove one by accident. |
| US5 | As a user, I want to mark a task as done with one click, so that I can track my progress. |
| US6 | As a user, I want to search tasks by text, so that I can find one quickly in a long list. |
| US7 | As a user, I want to filter by status and priority, so that I can focus on what matters now. |
| US8 | As a user, I want overdue tasks to be clearly marked, so that I notice missed deadlines. |
| US9 | As a user, I want my tasks to still be there when I restart the app, so that I never lose data. |
| US10 | As a user, I want clear error messages next to the field when I enter something invalid, so that I know how to fix it. |
| US11 | As a busy user, I want keyboard shortcuts for the main actions, so that I can work without the mouse. |
| US12 | As a user, I want a report with statistics, so that I can see how much I have completed. |
| US13 | As a user with weaker eyesight, I want to change the text size, so that the list is comfortable to read. |
| US14 | As a user, I want to export my tasks to a CSV file, so that I can keep a copy or open them in a spreadsheet. |

## 3. Functional requirements

| ID | Requirement |
|----|-------------|
| FR1 | The system shall let the user create a task with title, description, due date (optional), priority, category and completed state. |
| FR2 | The system shall display all tasks in a table with columns Done, Title, Due, Priority and Category. |
| FR3 | The system shall let the user edit any task (toolbar, menu, shortcut or double-click). |
| FR4 | The system shall let the user delete a task, asking for confirmation unless disabled in Settings. |
| FR5 | The system shall let the user toggle completion by the checkbox in the table, a toolbar button or Ctrl+D. |
| FR6 | The system shall search title, description and category as the user types. |
| FR7 | The system shall filter by status (all/active/completed) and by priority; filters combine with search. |
| FR8 | The system shall sort the table by clicking a column header (priority sorts High > Medium > Low). |
| FR9 | The system shall validate input: title required (max 80 characters), description max 500 characters, due date must be a real date in yyyy-MM-dd. |
| FR10 | The system shall show validation messages next to the affected field and shall not close the form until the input is valid. |
| FR11 | The system shall save every change to `data/tasks.csv` and load it at start-up. |
| FR12 | The system shall provide a report view with totals, completed, active, overdue, due today and a priority breakdown. |
| FR13 | The system shall provide a settings view (default priority, confirm-on-delete, text size) saved between runs. |
| FR14 | The system shall export the currently visible tasks to a CSV file chosen in a file chooser. |
| FR15 | The system shall offer a menu bar and toolbar with keyboard shortcuts (see README). |

## 4. Non-functional requirements

| ID | Category | Requirement |
|----|----------|-------------|
| NFR1 | Performance | Adding, editing, searching and filtering respond in under 200 ms for lists of up to 1,000 tasks. |
| NFR2 | Usability | A new user can add their first task in under 30 seconds without instructions. |
| NFR3 | Accessibility | Every control is reachable by keyboard (Tab order, mnemonics, shortcuts); fields have labels; text size is adjustable; overdue state is shown in text, not by colour alone. |
| NFR4 | Error handling | Invalid input or an unreadable/damaged data file never crashes the app; the user gets a message. Damaged CSV rows are skipped. |
| NFR5 | Reliability | The data file is written to a temporary file first and then moved, so a crash during saving does not corrupt it. |
| NFR6 | Portability | Runs on Windows, macOS and Linux with Java 11 or newer and no external libraries. |
| NFR7 | Maintainability | Code follows MVC: `model` (data and CSV), `controller` (logic, validation), `view` (Swing). |
| NFR8 | Layout | The window resizes correctly (layout managers only, no fixed pixel positions). |
| NFR9 | Consistency | One font family, one error colour, consistent spacing and button order (Save, Cancel) in all windows. |
