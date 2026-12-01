\# TotiMind



\## 1. Idea



TotiMind is an educational Android application designed to help children improve their cognitive skills through fun and interactive mini-games. Guided by its friendly mouse mascot, Toti, children can practise pattern recognition, visual attention, spatial reasoning, and memory.



\## 2. How It Works



The application offers four game categories:



\- \*\*Patterns:\*\* Recognise and complete sequences.

\- \*\*Visual Attention:\*\* Find and identify visual details.

\- \*\*Shapes \& Spatial Reasoning:\*\* Explore shapes and spatial relationships.

\- \*\*Memory:\*\* Improve memory through interactive challenges.



Each category contains 10 questions. Players start each question with 100 points. An incorrect answer reduces the score by 15 points, with a minimum score of 10. The player stays on the same question until answering correctly. After a correct answer, the game moves to the next question.



The dashboard displays the player's progress, including completed games, correct answer percentage, stars, and streak.



\## 3. Architecture



TotiMind is developed using Kotlin and XML layouts.



The application follows the MVVM architecture and Repository pattern.



Main technologies:



\- Kotlin

\- Android SDK (Minimum SDK 24)

\- Material 3

\- Room Database

\- Kotlin Coroutines and Flow

\- ViewModel

\- Repository pattern

\- JUnit

\- Espresso



Room is used for local data persistence. The application separates the user interface, business logic, and data management to improve maintainability and testability.



\## 4. User Flow



1\. The user opens TotiMind and sees the home dashboard.

2\. The user selects one of the four game categories.

3\. The selected game starts.

4\. The user answers the questions.

5\. Incorrect answers reduce the question score and allow another attempt.

6\. Correct answers move the player to the next question.

7\. At the end of the game, the result screen displays the outcome.

8\. The dashboard presents the player's progress.



The application also supports sharing results through Android's Share Intent.



\## 5. Setup



\### Requirements



\- Android Studio

\- Android SDK

\- JDK compatible with the project's Gradle configuration



\### Installation



1\. Clone the repository:



&#x20;  ```bash

&#x20;  git clone https://github.com/stuErenYasar/MobileApps2025-2401321033.git

&#x20;  ```



2\. Open the project in Android Studio.

3\. Allow Gradle to sync.

4\. Connect an Android device or start an emulator.

5\. Run the application using the Run button.



\## 6. Test Accounts



TotiMind does not require user registration or login.



No test account is needed. The application can be used directly after installation.



\## 7. Screenshots



Screenshots of the application will be added here.



<!-- Add application screenshots below. -->



\## 8. APK



The release APK will be available at:



`apk/app-release.apk`





