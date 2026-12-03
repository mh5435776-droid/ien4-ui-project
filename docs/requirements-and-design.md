# Requirements, Personas, User Stories & Design

## 1. Target Users & Personas

### Persona 1: Lukas Kazlauskas (University Student)
- **Age / Role:** 21, 2nd-year Informatics student
- **Goals:** Track assignments, lab deadlines, and exam preparation in one offline desktop app without browser distractions.
- **Pain Points:** Forgets smaller deadlines when notes are scattered across paper and chat messages; needs quick filtering by due date and priority.

### Persona 2: Emilija Petraitė (Part-Time Courier & Freelancer)
- **Age / Role:** 24, part-time delivery courier and freelance designer
- **Goals:** Organize daily errands, client revisions, and personal tasks with clear priority levels and completion tracking.
- **Pain Points:** Accidentally deletes items if there is no confirmation prompt; gets frustrated when apps lose unsaved data after closing.

---

## 2. User Stories

1. **As a** university student, **I want** to add a new task with a title, category, priority, due date, and notes, **so that** all assignment details stay organized in one place.
2. **As a** university student, **I want** to view all tasks in a structured table, **so that** I can quickly scan upcoming deadlines and statuses.
3. **As a** part-time freelancer, **I want** to edit an existing task's title, priority, due date, or completion status, **so that** my list stays accurate when plans change.
4. **As a** part-time freelancer, **I want** a confirmation dialog before deleting a task, **so that** I do not accidentally remove important work.
5. **As a** university student, **I want** to filter tasks by completion status (All, Pending, Completed) and priority (All, High, Medium, Low), **so that** I can focus on urgent tasks first.
6. **As a** part-time freelancer, **I want** to search tasks by keyword in the title or category, **so that** I can locate any task immediately.
7. **As a** university student, **I want** my tasks to automatically save to a local CSV file and reload when the application restarts, **so that** my data is never lost.
8. **As a** part-time freelancer, **I want** clear inline validation messages next to invalid form fields and keyboard shortcuts for main actions, **so that** I can work fast without input errors or crashes.

---

## 3. Functional & Non-Functional Requirements

### Functional Requirements
- **FR1 (Multi-View Interface):** Provide 3 distinct views: Main Task Dashboard, Add/Edit Task Form, and Summary & Settings View.
- **FR2 (Menu, Toolbar & Shortcuts):** Include a menu bar and toolbar with keyboard shortcuts (`Ctrl+N` New Task, `Ctrl+E` Edit Selected, `Delete` Delete Selected, `Ctrl+S` Save Now, `Ctrl+F` Focus Search).
- **FR3 (UI Controls & Dialogs):** Use text fields, buttons, `JTable`, combo boxes, check boxes, radio buttons, and confirmation/message/file dialogs.
- **FR4 (Full CRUD):** Allow users to Create, Read, Update, and Delete task records.
- **FR5 (Search & Filter):** Filter tasks dynamically by search text, status, and priority.
- **FR6 (Inline Validation):** Validate required fields (non-empty title, valid `YYYY-MM-DD` due date) and display red error text directly beside invalid fields.
- **FR7 (Persistence):** Persist tasks to `tasks.csv` on changes/exit and load them automatically on startup.

### Non-Functional Requirements
- **NFR1 (Response Time):** Search, filter, and CRUD actions update the UI within 200 ms for local task lists.
- **NFR2 (Layout & Resizability):** Use Java Swing layout managers (`BorderLayout`, `GridBagLayout`, `FlowLayout`) so all windows resize cleanly without overlapping or clipped controls.
- **NFR3 (Reliability & Error Handling):** Never crash on invalid input or missing/corrupted CSV files; show user-friendly recovery messages.
- **NFR4 (Visual Consistency & Accessibility):** Maintain consistent fonts, padding, high-contrast labels, keyboard mnemonics/shortcuts, and logical tab order.

---

## 4. Wireframes & Navigation Map

- **View 1 — Main Task Dashboard:**
  - Top: Menu Bar (`File`, `Task`, `View`, `Help`), Toolbar (`New`, `Edit`, `Delete`, `Summary & Settings`), Search text field, Status combo box, Priority combo box.
  - Center: Resizable `JTable` displaying `ID`, `Title`, `Category`, `Priority`, `Due Date`, `Status`.
  - Bottom: Action buttons (`Add Task`, `Edit Task`, `Delete Task`, `Toggle Complete`) and status bar showing total/pending/completed counts.
- **View 2 — Add / Edit Task Form (Modal Dialog / View):**
  - Form rows with labels, input controls, and inline red validation labels:
    - Title (`JTextField`) + inline error label
    - Category (`JComboBox`: Study, Work, Personal, Errands)
    - Priority (`JRadioButton` group: Low, Medium, High)
    - Due Date (`JTextField`, format `YYYY-MM-DD`) + inline error label
    - Completed (`JCheckBox`)
  - Bottom: `Save` and `Cancel` buttons.
- **View 3 — Summary & Settings View (Dialog / View):**
  - Task breakdown statistics (Total, Pending, Completed, High Priority count).
  - Default priority setting (`JComboBox`), show-completed-on-startup (`JCheckBox`), and CSV export/import (`JFileChooser`).
- **Navigation Map:**
  - `Main Task Dashboard` -> (`Add Task` / `Edit Task` button or `Ctrl+N` / `Ctrl+E`) -> `Add / Edit Task Form` -> (`Save` / `Cancel`) -> returns to `Main Task Dashboard`.
  - `Main Task Dashboard` -> (`Summary & Settings` button/menu) -> `Summary & Settings View` -> (`Close`) -> returns to `Main Task Dashboard`.
  - `Main Task Dashboard` -> (`Delete` button or `Delete` key) -> `Confirmation Dialog` -> returns to `Main Task Dashboard`.
