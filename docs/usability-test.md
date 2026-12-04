# Usability Test

## Method
- Participants: 1 external participant so far (not in our group); more sessions are planned.
- Setting: the participant used the app on a laptop while the facilitator recorded a timestamped log.
- Measured: task success, time on task and problems observed. The facilitator did not help during the tasks.

## Method
- Participants: 3 people outside the group (see table).
- Setting: laptop, app started by the facilitator, participant thinks aloud, facilitator does not help.
- Measured: task success (yes / partial / no), time on task (seconds), problems observed.

## Tasks given to each participant
1. Add a new task using the Add Task dialog.
2. Filter the task list by priority (Medium).
3. Open Settings and look at or change the preferences.
4. Clear the active filters to return to the full list..

## Participants
| ID | Age / background | Computer experience |
|----|------------------|---------------------|
| P1 | Asif, not in our group | (intermediate level) |

## Results
| Task | P1 success | P1 time (s) |
|------|-----------|-------------|
| 1 Add task | Yes | 36 |
| 2 Filter by priority | Yes | 24 |
| 3 Settings | Yes | 28 |
| 4 Clear filters | Yes | 15 |

## Problems observed
| # | Problem | Who | Severity (1-4) | Heuristic violated | Fixed? |
|---|---------|-----|----------------|--------------------|--------|
| 1 | Hesitated over the strict yyyy-MM-dd date format before noticing the Today and +7 days buttons | P1 | 1 | Recognition rather than recall | Already reduced by Fix 2 |
| 2 | Unclear whether changing Text size in Settings applies immediately | P1 | 2 | Visibility of system status | No |

## Results
| Task | P1 success | P1 time (s) | P2 success | P2 time (s) | P3 success | P3 time (s) |
|------|-----------|-------------|-----------|-------------|-----------|-------------|
| 1 Add task | Yes | 36 | | | | |
| 2 Filter by priority | Yes | 24 | | | | |
| 3 Settings | Yes | 28 | | | | |
| 4 Clear filters | Yes | 15 | | | | |

## Problems observed
| # | Problem | Who | Severity (1-4) | Heuristic violated | Fixed? |
|---|---------|-----|----------------|--------------------|--------|
| 1 | Hesitated over the strict yyyy-MM-dd date format before noticing the Today and +7 days buttons | P1 | 1 | Recognition rather than recall | Already reduced by Fix 2 |
| 2 | Unclear whether changing Text size in Settings applies immediately or needs a restart | P1 | 2 | Visibility of system status | No |

## Fixes, with before/after screenshots
### Fix 1: Hint when no task is selected
- **Problem:** The Edit, Delete and Done buttons are disabled until a row is selected, but nothing explained this, so the buttons looked broken.
- **Heuristic:** Visibility of system status.
- **Fix:** The status bar now says "Select a task in the list to edit, delete or mark it done." whenever no row is selected.
| Before | After |
|--------|-------|
| ![before](screenshots/fix1-before.png) | ![after](screenshots/fix1-after.png) |

### Fix 2: Quick date buttons
- **Problem:** The due date has to be typed as text in the format yyyy-MM-dd, which is slow and easy to get wrong.
- **Heuristic:** Error prevention, and flexibility and efficiency of use.
- **Fix:** Added "Today" and "+7 days" buttons next to the due date field that fill in the date.
| Before | After |
|--------|-------|
| ![before](screenshots/fix2-before.png) | ![after](screenshots/fix2-after.png) |

### Fix 3: Colour-coded priority
- **Problem:** All priorities looked identical, so urgent tasks did not stand out in the list.
- **Heuristic:** Recognition rather than recall.
- **Fix:** Priority text is now colour-coded (High bold dark red, Medium orange-brown, Low green). The word is still shown, so colour is not the only cue.
| Before | After |
|--------|-------|
| ![before](screenshots/fix3-before.png) | ![after](screenshots/fix3-after.png) |

## Summary
One external participant (Asif) completed all 4 tasks (add a task, filter by priority, change settings, clear filters) without failure, in about 1 minute 55 seconds including a short orientation. The problems he met were minor: a brief hesitation over the date format and uncertainty about whether the text size setting applies immediately. The three fixes above were not found by the test participants. They came from our own use of the app and a check against Nielsen's heuristics. Asif's session already included the Today and +7 days buttons, and he noted that they reduce typing.
