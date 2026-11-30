package com.example.kitchenfractions.ui

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.cancel
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.kitchenfractions.*
import com.example.kitchenfractions.data.*
import com.example.kitchenfractions.model.Dish
import org.junit.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w393dp-h800dp")
class JourneyTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()
    private lateinit var db: KitchenDb
    private lateinit var vm: KitchenViewModel
    private var available = true

    @Before fun setup() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), KitchenDb::class.java)
            .allowMainThreadQueries().build()
        vm = KitchenViewModel(KitchenRepository(db, RecipeService { dish ->
            if (!available) throw java.io.IOException("Offline fixture")
            recipeFixture(dish)
        }))
        ui.setContent { KitchenTheme { KitchenApp(vm) } }
    }
    @After fun close() {
        ui.activityRule.scenario.close()
        vm.viewModelScope.cancel()
        db.close()
    }

    private fun see(text: String): SemanticsNodeInteraction {
        ui.waitUntil(12000) { ui.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
        return ui.onNodeWithText(text)
    }
    private fun tap(text: String) {
        see(text).performScrollTo().performSemanticsAction(SemanticsActions.OnClick)
    }

    @Test fun unfinishedQuizHasEasyToFindContinueCard() {
        see("Practice").performClick()
        tap("Beginner quiz")
        see("Practice").performClick()
        see("UNFINISHED LESSON").assertExists()
        tap("Continue learning")
        see("Show hint").assertExists()
    }

    @Test fun bothDishPickersShowOfflinePhotoCredits() {
        available = false
        for (quiz in listOf(false, true)) {
            if (quiz) see("Practice").performClick()
            tap("Photo credits")
            see("Hide photo credits").assertExists()
            ui.onNodeWithText("Ella Olsson", substring = true).assertExists()
            ui.onAllNodesWithText("CC BY-SA 2.0", substring = true).onFirst().assertExists()
            tap("Hide photo credits")
        }
    }

    @Test fun wrongAnswerThenTwoCorrectAppearInProgress() {
        see("Practice").performClick()
        tap("Skills practice")
        tap("Show hint")
        see("Four people need two batches. Add the original amount to itself.").assertExists()
        tap("¾ cup")
        see("Let's work it out").assertExists()
        tap("Next question")
        tap("¾ cup")
        tap("Next question")
        tap("¾ cup")
        tap("See result")
        see("2 of 3 correct").assertExists()
        tap("View progress")
        see("2 of 3 answers correct").assertExists()
        see("YOUR NEXT STEP").assertExists()
        tap("Start this practice")
        see("Show hint").assertExists()
    }

    @Test fun failedDownloadLeavesChosenDishPlayable() {
        available = false
        tap("Raspberry brownies")
        tap("Refresh ingredients")
        see("Couldn't refresh. You can still use the ingredients shown.").assertExists()
        tap("Practise this dish")
        see("One batch uses 50 g of cocoa. How much would you use for two batches?").assertExists()
    }

    @Test fun onlinePancakesStillEnterPractice() {
        tap("Pancakes")
        tap("Refresh ingredients")
        see("Updated ingredients saved on this device.").assertExists()
        tap("Practise this dish")
        see("One batch uses 100 g of flour. How much would you use for two batches?").assertExists()
    }

    @Test fun changeBatchSizeThenCompleteOfflineCongeeLesson() {
        available = false
        tap("Chicken congee")
        tap("1½×")
        see("¾ cup").assertExists()
        see("12 cups").assertExists()
        tap("Practise this dish")
        tap("1 cup")
        tap("Next question")
        tap("½ tsp")
        tap("Next question")
        tap("12 cups")
        tap("See result")
        see("3 of 3 correct").assertExists()
        tap("Choose another recipe")
        tap("Raspberry brownies")
        see("One batch uses 50 g of cocoa. How much would you use for two batches?").assertExists()
    }
    @Test fun readSoupChangeBatchThenPractiseWithJugAndShortfall() {
        tap("Hong Kong")
        ui.onNodeWithText("Pancakes").assertDoesNotExist()
        tap("Ham macaroni soup")
        tap("1½×")
        see("375 g").assertExists()
        see("Cooking steps").assertExists()
        see("Original recipe · Christine Ho · Christine’s Recipes").assertExists()
        tap("Practise this dish")
        see("Check answer")
        ui.onNode(hasSetTextAction()).performTextInput("125")
        tap("Check answer")
        tap("Next question")
        repeat(4) { tap("Pour 250 mL") }
        tap("Undo last pour")
        see("750 mL").assertExists()
        tap("Check amount")
        tap("Next question")
        see("Check answer")
        ui.onNode(hasSetTextAction()).performTextInput("150")
        tap("Check answer")
        tap("See result")
        see("3 of 3 correct").assertExists()
        tap("View progress")
        see("3 of 3 answers correct").assertExists()
    }

    @Test fun quizPickerSwitchesDishAndResumesItsStoredAnswer() {
        see("Practice").performClick()
        tap("Ham macaroni soup")
        see("Check answer")
        ui.onNode(hasSetTextAction()).performTextInput("90")
        tap("Check answer")
        see("Your answer was 90 g.").assertExists()
        see("Practice").performClick()
        tap("Pancakes")
        see("One batch uses 100 g of flour. How much would you use for two batches?").assertExists()
        see("Practice").performClick()
        tap("Ham macaroni soup")
        see("Your answer was 90 g.").assertExists()
        tap("Next question")
        see("Pour 250 mL").assertExists()
    }

    @Test fun beginnerCanReadWorkedExamplesThenFinishTheQuiz() {
        tap("Beginner guide")
        see("Start with fractions").assertExists()
        see("½ = ¼ + ¼").assertExists()
        see("Measuring cups and spoons").assertExists()
        see("1 tbsp = 3 tsp = 15 mL").assertExists()
        tap("Try the beginner quiz")
        tap("2 measures")
        tap("Next question")
        tap("3 teaspoons")
        tap("Next question")
        tap("40 g")
        tap("See result")
        see("3 of 3 correct").assertExists()
        tap("View progress")
        see("3 of 3 answers correct").assertExists()
    }

    @Test fun practicePickerExplainsThreeStepsOfDifficulty() {
        see("Practice").performClick()
        see("Practice time").assertExists()
        see("LEVEL 1 · MEASURING").assertExists()
        see("LEVEL 2 · SCALING").assertExists()
        see("LEVEL 3 · REAL RECIPES").assertExists()
    }

    @Test fun progressAndSettingsHaveClearSections() {
        see("Progress").performClick()
        see("YOUR JOURNEY").assertExists()
        see("Your first lesson starts here").assertExists()
        see("Settings").performClick()
        see("YOUR LEARNING").assertExists()
        see("Choose your learning style").assertExists()
        see("Show hint button").assertExists()
    }

    @Test fun japaneseFilterOpensTheSelectedDishQuizOffline() {
        available = false
        see("Practice").performClick()
        tap("Japanese")
        ui.onNodeWithText("Pancakes").assertDoesNotExist()
        tap("Onigiri rice balls")
        tap("3 cups")
        tap("Next question")
        tap("½ sheet")
        tap("Next question")
        see("Check answer")
        ui.onNode(hasSetTextAction()).performTextInput("6")
        tap("Check answer")
        tap("See result")
        see("3 of 3 correct").assertExists()
    }

    @Test fun localDishNamesAppearInLibraryAndRecipeDetail() {
        see("港式炒蛋三文治").assertExists()
        tap("Scrambled egg sandwich")
        see("Hong Kong scrambled egg sandwich").assertExists()
        see("港式炒蛋三文治").assertExists()
    }
}
