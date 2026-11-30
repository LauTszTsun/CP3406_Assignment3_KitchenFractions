# Kitchen Fractions

A Kotlin Android learning app for ages 11–13. Learners double a recipe, halve it, or scale two servings to three. The first mixed lesson continues the original pancake flour, pea soup and pancake milk activity. Later rounds vary the ingredients and quantities.

## Open in Android Studio

1. Extract the project ZIP. In Android Studio, choose **Open** and select the **KitchenFractions** folder containing `settings.gradle.kts`.
2. Let Gradle sync. The project selects JetBrains JDK 21 for its Gradle build. Gradle can download it the first time. Keep your existing Android Studio JVM setting, including Java 25. Install **Android SDK Platform 35** and **Build Tools 35.0.0** if prompted. First-time setup uses the internet.
3. Choose the **app** run configuration, select a phone or emulator with Android 7.0 (API 24) or newer, and press **Run ▶**.

The Gradle daemon selection is recorded in `gradle/gradle-daemon-jvm.properties`. The wrapper uses Gradle 8.13. The Android Gradle plugin is 8.9.2 and the Kotlin version is 2.0.21.

## Try one lesson

Choose **Start practice** on Home. On the first question, double ¾ cup of flour and choose **1½ cups**. Read the explanation and tap **Next question**. Answer the pea soup and pancake milk questions, then tap **See result → View progress**. Choosing a different answer still reveals the correct calculation.

| Screen | Learner action |
| --- | --- |
| Home | Read a worked example, start or resume practice, or load a pancake recipe. |
| Practice | Answer three questions, reveal a hint, review feedback and see the result. Leaving mid-lesson keeps the question, answer and score. |
| Progress | See completed lessons, correct answers by skill and the five latest results. A lesson enters these totals after **See result**. |
| Settings | Choose mixed practice or one skill for the next regular lesson. Turn hints on or off. |

## Recipe data and offline use

**Load pancake recipe** requests the Pancakes record from TheMealDB. The app selects three measurable ingredients from that reviewed recipe. Questions use the quantities in the response. Serving counts are not provided by the service, so the online challenge asks about fractions of a **batch**. The ingredient amounts and lesson snapshot are saved locally. Regular practice works on first launch without internet. After one successful download, the recipe challenge also works offline. A failed refresh keeps the last usable recipe.

Source: [TheMealDB educational API](https://www.themealdb.com/api.php) · [Pancakes record](https://www.themealdb.com/api/json/v1/1/lookup.php?i=52854). This classroom build uses TheMealDB's educational test endpoint. Review its terms before public store distribution.

## Implementation

- **UI and navigation** — Single activity, Jetpack Compose, Material 3 and Navigation Compose. Screens observe a lifecycle-aware ViewModel. Layouts scroll at larger text sizes. Feedback uses words as well as colour.
- **Domain logic** — `model/Lesson.kt` contains exact integer fraction arithmetic, the original exercises, focused lesson generation and recipe challenges.
- **Storage** — Room stores lesson sessions, question snapshots, first answers, settings and the last validated recipe response. Starting and finishing lessons are transactional. Duplicate taps cannot replace a first answer or record another completion.
- **Networking and dependency injection** — An application-scoped container supplies the Room database and an HTTPS recipe service to `KitchenRepository`. Tests inject a deterministic recipe service. No login, ads, analytics, location or contact permissions. Only the recipe lookup contacts the network.
- **Activity scope** — The completion and mastery figures reflect answers on this device. The app keeps the most recent unfinished lesson available until the learner finishes it.

## Test or build from the project root

On Windows, use:

```bat
gradlew.bat :app:testDebugUnitTest
gradlew.bat :app:assembleDebug
```

On macOS or Linux, use `./gradlew` in place of `gradlew.bat`. The debug APK builds to `app/build/outputs/apk/debug/app-debug.apk`. The HTML test report builds to `app/build/reports/tests/testDebugUnitTest/index.html`.

The tests cover fraction arithmetic, the three original answers, focused lessons, use of downloaded quantities, Room persistence and duplicate submissions, failed recipe refreshes, and journeys through the Compose interface. UI and database tests use Robolectric on API 35. The first test run downloads its Android runtime.

## Build verification

The debug APK was built and its signature verified. All 11 tests included in the project passed. An additional live check fetched the pancake recipe and generated three questions from the response. Interface and persistence checks ran under Robolectric on Android API 35. The project wrapper also started from Java 25, downloaded JetBrains JDK 21 and completed a fresh debug build and all 11 tests. On an Android 10 phone emulator with mobile data and Wi-Fi disabled, the APK restored the first answer after a forced stop. Finishing the lesson recorded 3/3, and Progress retained it after a second restart. A physical-device run remains to be checked.

## Development credits

The app builds on the earlier KitchenFractionsLesson prototype. ChatGPT assisted with the implementation, test code and documentation. TheMealDB supplies the optional pancake recipe. The worked examples and illustrations are included in the project.
