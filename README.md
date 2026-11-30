# Kitchen Fractions

**CP3406 Assessment 3 — Education App**

Kitchen Fractions is an Android learning app for students aged 11–13. It teaches fractions through cooking measurements, recipe scaling and short interactive activities.

## Core features

| Screen | What learners can do |
| --- | --- |
| **Learn** | Browse 20 recipes from seven cuisines, read cooking steps, see dish names in their original languages where applicable, and scale ingredient quantities by ½×, 1×, 1½× or 2×. A beginner guide explains fractions and measuring units. |
| **Practice** | Complete three-question beginner, fraction-scaling or recipe-based activities. Questions include hints, feedback and worked explanations. Unfinished lessons can be resumed. |
| **Progress** | View completed lessons, overall accuracy, results by skill and recent scores. A personalised recommendation suggests what to practise next. |
| **Settings** | Select a practice focus and enable or disable hints. |

## Technical implementation

- **Interface and navigation:** Kotlin, Jetpack Compose, Material 3 and Navigation Compose provide the four main screens and recipe/quiz routes.
- **Architecture:** `KitchenViewModel` manages screen state; `KitchenRepository` separates learning logic from data access. `KitchenApplication` supplies application-scoped dependencies.
- **Internet API:** TheMealDB provides optional HTTPS ingredient updates for four recipes. Responses are validated before being saved; a failed request leaves the offline recipe available.
- **Local database:** Room stores lesson sessions, selected answers, preferences and downloaded recipe data. Progress statistics are calculated from saved answers, and unfinished lessons can be resumed after reopening.
- **Testing:** Tests in `app/src/test/` cover fraction calculations, lesson generation, Room persistence, failed downloads and Compose user journeys using JUnit and Robolectric.

All 20 recipes and their core activities are available without an internet connection.

## Data, sources and AI acknowledgement

Kitchen Fractions does not require an account or access to location, camera or contacts. Learning progress and preferences stay on the device. The internet permission is used for optional recipe updates from [TheMealDB](https://www.themealdb.com/api.php).

Each recipe provides a source link. The **Photo credits** section inside the app lists the Wikimedia Commons image authors, original files and licences.

ChatGPT assisted with planning, code, interface improvements, testing and documentation. The submitted **Declaration of AI-Generated Material** provides further details.
