# Smart Study Planner

An Android application that helps students organise assignments,
understand deadline urgency, and estimate how much study time they
should spend each day.

## Problem, Target User & Overview
- **Problem:** Students may have several assignments with different deadlines,
difficulty levels, and estimated workloads. Without a simple planning
tool, it can be difficult to identify urgent assignments and decide how
much time to allocate each day. Smart Study Planner provides a simple way to enter assignment details
and receive a study recommendation based on the deadline and difficulty.
- **Target User:** University/college students managing multiple subjects, deadlines, and daily study schedules.
- **Core Rule-Based Processing:** Evaluates assignment inputs (name, subject, deadline, study hours `1–24`, and difficulty level) to produce actionable outputs such as remaining time/days, urgency status, priority level, and recommended daily study hours.

## Key Features & Rubric Alignment
- **Main Calculator Screen (`MainActivity`):** Accepts meaningful user inputs using text inputs (`EditText`) and selection (`Spinner`), applies explicit study/urgency/priority rules, and displays clear calculated outputs.
- **Input Validation & Error Handling:** Rejects blank assignment names or invalid/out-of-range study hours with clear guidance without crashing the app.
- **Multi-Screen Navigation:** Supports navigation across **Main**, **History**, and **About** screens.
- **Local Persistence (`HistoryActivity`):** Saves calculated records locally using `SharedPreferences` (`JSONArray`) so users can retrieve saved entries and remove the latest record.
- **Share Intent:** Shares a concise calculated study plan/recommendation via Android share intent without exposing personal data by default.
- **About Screen (`AboutActivity`):** Displays student name, student number, group, programme code, copyright statement, and a clickable GitHub repository URL.

## Tech Stack
- **Language:** Kotlin
- **UI & Layout:** Android XML layouts (`LinearLayout`, `ScrollView`, `EditText`, `Spinner`, `Button`, `TextView`)
- **Local Storage:** `SharedPreferences` with `JSONArray`
- **IDE & Build:** Android Studio, Gradle (`Kotlin DSL`)

## Setup & Running Instructions
1. Install [Android Studio](https://developer.android.com/studio/).
2. Clone the repository:
   ```bash
   git clone https://github.com/faridimran2005/SmartStudyPlanner.git
   
3. Open **Android Studio** and select **File > Open**.
4. Choose the **`SmartStudyPlanner`** project folder and wait for **Gradle Sync** to finish.
5. Run the application on an Android emulator or physical device (or generate the final APK via **Build > Build Bundle(s) / APK(s) > Build APK(s)**).
6. Ensure no passwords, API tokens, signing keys, or sensitive secrets are included in the repository or submission files.

## Processing Rules & Testing Evidence

### Core Processing & Validation Rules
- **Input Validation Rule:** Rejects blank assignment names or missing deadlines, and checks that **Study Hours** is a valid integer within **`1–24`**; shows specific guidance without crashing the app or saving invalid entries.
- **Remaining Days / Time Rule:** Calculates remaining days between the current date and the chosen deadline date so workload is measured against actual time left.
- **Urgency & Priority Rule:** Combines remaining days before the deadline with the selected difficulty level (`Easy`, `Medium`, `Hard`) to classify urgency and priority level.
- **Recommended Daily Study Hours Rule:** Distributes planned study hours across the available study days to produce a practical daily study recommendation.
- **Persistence & Share Rule:** Saves valid calculated results locally (`SharedPreferences` / `JSONArray`) for retrieval in `HistoryActivity`, and formats a concise summary for Android Share Intent without personal data by default.

## Testing Evidence (8 Test Cases)
All 8 test cases (4 normal, 2 boundary, and 2 invalid input cases) were executed on the running application:

| TC ID | Type | Input | Expected Result | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC01** | Normal | Assignment: `Proposal Draft`, Subject: `ICT602`, Deadline: `+10 days from today`, Study Hours: `5`, Difficulty: `Easy` | Remaining Days: `10`, Urgency: `Planned`, Priority: `Low`, Recommended Time: `0.5 hours/day`. Results displayed and saved to `SharedPreferences`. | Displayed accurate calculation results (`10` days, `Planned`, `Low`, `0.5 hours/day`) and saved record to `SharedPreferences`. | Pass |
| **TC02** | Normal | Assignment: `Lab Report 2`, Subject: `CSC520`, Deadline: `+5 days from today`, Study Hours: `5`, Difficulty: `Medium` | Remaining Days: `5`, Urgency: `Upcoming`, Priority: `Medium`, Recommended Time: `1.0 hours/day`. Results displayed and saved to `SharedPreferences`. | Displayed accurate calculation results (`5` days, `Upcoming`, `Medium`, `1.0 hours/day`) and saved record to `SharedPreferences`. | Pass |
| **TC03** | Normal | Assignment: `Matrix Exercise`, Subject: `MAT433`, Deadline: `+4 days from today`, Study Hours: `8`, Difficulty: `Hard` | Remaining Days: `4`, Urgency: `Upcoming`, Priority: `High`, Recommended Time: `2.0 hours/day`. Results displayed and saved to `SharedPreferences`. | Displayed accurate calculation results (`4` days, `Upcoming`, `High`, `2.0 hours/day`) and saved record to `SharedPreferences`. | Pass |
| **TC04** | Normal | Assignment: `Case Study`, Subject: `LCC401`, Deadline: `+2 days from today`, Study Hours: `4`, Difficulty: `Easy` | Remaining Days: `2`, Urgency: `Urgent`, Priority: `High`, Recommended Time: `2.0 hours/day`. Results displayed and saved to `SharedPreferences`. | Displayed accurate calculation results (`2` days, `Urgent`, `High`, `2.0 hours/day`) and saved record to `SharedPreferences`. | Pass |
| **TC05** | Boundary | Assignment: `Final Quiz Prep`, Subject: `ICT504`, Deadline: `Today (0 days remaining)`, Study Hours: `1`, Difficulty: `Medium` | Remaining Days: `0`, Urgency: `Due Today`, Priority: `High`, Recommended Time: `1.0 hours/day` (minimum `1.0` hour & `0` days boundary). No crash and record saved. | Input accepted without crash; calculated `0` days, `Due Today`, `High`, `1.0 hours/day` and saved record. | Pass |
| **TC06** | Boundary | Assignment: `System Prototype`, Subject: `ICT602`, Deadline: `+1 day from today`, Study Hours: `24`, Difficulty: `Hard` | Remaining Days: `1`, Urgency: `Urgent`, Priority: `High`, Recommended Time: `24.0 hours/day` (maximum `24` hours boundary). No crash and record saved. | Input accepted without crash; calculated `1` day, `Urgent`, `High`, `24.0 hours/day` and saved record. | Pass |
| **TC07** | Invalid | Assignment: `""` (blank), Subject: `ICT602`, Deadline: `+3 days`, Study Hours: `4`, Difficulty: `Easy` | App does not crash; displays error message `"Please enter assignment name"` on `etAssignmentName`, focuses on the field, and no new record is saved. | App remained stable without crashing; displayed `"Please enter assignment name"` on `etAssignmentName`, focused the field, and saved no new record. | Pass |
| **TC08** | Invalid | Assignment: `SQL Lab`, Subject: `ICT504`, Deadline: `+3 days`, Study Hours: `0` or `25` (or blank), Difficulty: `Medium` | App does not crash; displays error message `"Study hours must be between 1 and 24"` on `etStudyHours`, and no new record is saved. | App remained stable without crashing; displayed `"Study hours must be between 1 and 24"` on `etStudyHours` and saved no new record. | Pass |

## Screenshots Phone
- <img width="420" height="767" alt="Screenshot 2026-12-02 072825" src="https://github.com/user-attachments/assets/a4c35bf9-f9d3-4ca5-b21c-ee2db48527f2" />
- <img width="400" height="776" alt="Screenshot 2026-12-02 073049" src="https://github.com/user-attachments/assets/47d495e8-0989-420a-a105-cede4fcfce50" />

- <img width="390" height="762" alt="Screenshot 2026-12-02 073116" src="https://github.com/user-attachments/assets/dcab1c3e-6e15-4858-973c-a106526df6b9" />

## Screenshots Tablet
- <img width="1292" height="818" alt="Screenshot 2026-12-02 090645" src="https://github.com/user-attachments/assets/28e3c967-570d-4cbe-a96c-05112fa38aff" />
- <img width="1298" height="805" alt="Screenshot 2026-12-02 090738" src="https://github.com/user-attachments/assets/1b225a41-14ae-4cb9-baa1-3f5f3d54ca70" />
- <img width="1261" height="795" alt="Screenshot 2026-12-02 090814" src="https://github.com/user-attachments/assets/1cb7669c-5bba-4335-b14b-c672208180a1" />

## Known Limitations
- Records are stored locally on the device via `SharedPreferences` rather than a cloud database or multi-device sync.
- History deletion currently removes the latest record rather than allowing arbitrary selection of older entries.
- Time-until-deadline calculations rely on the current date and time set on the device.

## Student & Submission Links
- **Student Name:** MUHAMMAD FARID IMRAN BIN ABDUL AZIZ
- **Student Number:** 2025227566
- **Group & Programme Code:** CS2703B1 / CS270
- **GitHub Repository:** https://github.com/faridimran2005/SmartStudyPlanner
- **Copyright:** © 2026 Smart Study Planner. Developed for academic purposes. All rights reserved.
