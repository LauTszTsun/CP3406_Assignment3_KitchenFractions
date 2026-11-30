# Kitchen Fractions

A Kotlin Android learning app for ages 11–13. Kitchen Fractions teaches fractions through real cooking measurements. Learners can explore 20 dishes across seven cuisines, see original-language dish names alongside English titles, read measured recipes, change batch sizes and practise with three-question activities. The app also includes introductory measuring examples, explanations and saved progress.

## Open in Android Studio

1. Extract the project ZIP. In Android Studio, choose **Open** and select the **KitchenFractions** folder containing `settings.gradle.kts`.
2. Let Gradle sync. The project selects JetBrains JDK 21 for its Gradle build. Gradle can download it the first time. Keep your existing Android Studio JVM setting, including Java 25. Install **Android SDK Platform 35** and **Build Tools 35.0.0** if prompted. First-time setup uses the internet.
3. Choose the **app** run configuration, select a phone or emulator with Android 7.0 (API 24) or newer, and press **Run ▶**.

The Gradle daemon selection is recorded in `gradle/gradle-daemon-jvm.properties`. The wrapper uses Gradle 8.13. The Android Gradle plugin is 8.9.2 and the Kotlin version is 2.0.21.

## Try the app

1. Open **Learn**, then tap **Beginner guide** to review a visual fraction example, cups, spoons and worked batch-scaling calculations.
2. Choose a cuisine and open a dish. Compare its English and original-language names, then read the ingredients and cooking steps; select **½×**, **1×**, **1½×** or **2×** to see the measurements change.
3. Tap **Practise this dish**, or open **Practice** to choose Level 1 measuring, Level 2 scaling or Level 3 dish-specific practice.
4. Answer three questions. Optional hints appear before an answer; a highlighted explanation appears after every answer. Select **See result → View progress** to see the saved score.

| Screen | Learner action |
| --- | --- |
| Learn | Browse dishes by cuisine, read illustrated recipes, see worked examples and scale ingredient measurements. |
| Practice | Choose a dish or skill set, answer three questions, reveal hints, review feedback and resume an unfinished lesson from the highlighted Continue learning card. |
| Progress | See a visual lesson count, overall accuracy, correct answers by skill and the five latest results. A lesson enters these totals after **See result**. A personalised next-step card suggests an untried or weaker skill and starts a focused three-question lesson without changing Settings. |
| Settings | Choose mixed practice or a focused skill using clear selection cards. Turn hints on or off and review on-device data information. |

## Recipe data and offline use

All 20 dishes have local ingredient quantities, cooking instructions and fraction activities, so learners can use the app offline. The four supported online recipes (pancakes, pizza, congee and brownies) can also refresh selected ingredients from TheMealDB. Successful downloads are cached in Room, and failed refreshes preserve the last usable recipe. The source button on each recipe leads to its reference; the expandable **Photo credits** section names the authors, original photographs and licences of the Wikimedia Commons images.

Source: [TheMealDB educational API](https://www.themealdb.com/api.php) · [Pancakes record](https://www.themealdb.com/api/json/v1/1/lookup.php?i=52854). This classroom build uses TheMealDB's educational test endpoint. Review its terms before public store distribution.

## Implementation

- **UI and navigation** — Single activity, Jetpack Compose, Material 3 and Navigation Compose. Screens observe a lifecycle-aware ViewModel. Layouts scroll at larger text sizes. Feedback uses words as well as colour.
- **Domain logic** — `model/Lesson.kt`, `model/KitchenProblem.kt` and the dish models contain exact fraction arithmetic, introductory exercises, focused lesson generation and cooking challenges.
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

The tests cover fraction arithmetic, introductory and dish questions, focused lessons, downloaded quantities, Room persistence and duplicate submissions, failed recipe refreshes, individual skill recommendations and journeys through the Compose interface. UI and database tests use Robolectric on API 35. The first test run downloads its Android runtime.

The dish display tests also check local-language names and compact recipe-card titles. British and American dishes already have English names, so their cards do not repeat an identical translation.

## Build verification

Run the commands above after each update and inspect their reports. Earlier versions were exercised with Robolectric UI and database tests and an offline Android emulator. The current visual redesign should be built and tested again in Android Studio before the next GitHub commit. A physical-device run remains to be checked.

## Development credits

The app builds on the earlier KitchenFractionsLesson prototype. ChatGPT assisted with the implementation, test code and documentation. TheMealDB supplies the optional pancake recipe. The worked examples and illustrations are included in the project.
