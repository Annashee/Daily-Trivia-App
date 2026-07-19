# Daily-Trivia-App

A mobile trivia game that delivers daily questions with customizable topics, user accounts, quiz history tracking, and daily notifications.

---

## The Problem

Many trivia apps lack personalization and consistent engagement. Users often face:
- Limited control over question topics and difficulty
- No way to track progress or review past answers
- No reminders to keep them coming back daily

Daily-Trivia-App solves this by giving users full control over their trivia experience while tracking their performance over time.

---

## The Solution

A mobile app that:
- Fetches daily trivia questions from the Open Trivia API
- Allows users to customize topics, question count, and answer types (multiple choice or true/false)
- Supports user accounts for saving preferences and quiz history
- Provides a detailed history of past responses with performance tracking
- Sends daily notifications at a user-specified time when new questions are ready

---

## Key Features

- Daily trivia questions sourced from Open Trivia API
- Customizable question topics, count, and answer types
- User account system with saved preferences
- Quiz history with performance tracking and progress insights
- Daily notification scheduling for consistent engagement
- Clean and intuitive XML-based UI layouts

---

## Tech Stack

| Layer | Technology |
|-------|------------|
| Frontend | Android Studio (Kotlin) |
| API | Open Trivia API |
| Database | (planned) Firebase / SQLite |
| Notifications | Android AlarmManager / WorkManager |
| Emulator | Android Virtual Device (AVD) |

---

## UI Layouts

The app features carefully structured XML layouts for key screens:

- Login and Signup screens for user authentication
- Main dashboard with daily quiz access
- Customization screen for topic, count, and answer type selection
- Quiz screen displaying questions with interactive answer options
- History screen showing past responses and performance metrics
- Settings screen for notification time preferences

Each layout prioritizes visual clarity, intuitive navigation, and a seamless user experience.

---

## Future Roadmap

- Leaderboards for competitive play
- Achievement system to reward consistency
- Offline mode with cached questions
- Expanded question categories and difficulty levels

---

## How to Run

1. Clone this repository:
   git clone https://github.com/Annashee/daily-trivia.git

2. Open in Android Studio

3. Set up an Android Virtual Device (AVD)

4. Run the app on the emulator

---


## Acknowledgments

- Open Trivia API for providing quiz data
- HCI course supervisor
- Open-source libraries used
