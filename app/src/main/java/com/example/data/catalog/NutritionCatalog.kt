package com.example.data.catalog

import com.example.data.model.AchievementBadge
import com.example.data.model.BalancedMealPlan
import com.example.data.model.FoodItem
import com.example.data.model.MealPlanItem
import com.example.data.model.MealSlot

object NutritionCatalog {
    val foodDatabase: List<FoodItem> = listOf(
        FoodItem("f_chicken", "Grilled Chicken Breast", "Lean Protein", "150g cooked", 248, 46, 0, 5, 0),
        FoodItem("f_salmon", "Wild Atlantic Salmon", "Healthy Fats & Protein", "150g fillet", 312, 34, 0, 19, 0),
        FoodItem("f_eggs", "Whole Pasture Eggs", "Protein", "3 large eggs", 215, 19, 1, 15, 0),
        FoodItem("f_greek_yogurt", "0% Greek Yogurt", "Dairy & Protein", "200g cup", 118, 20, 7, 0, 0),
        FoodItem("f_whey", "Whey Isolate Shake", "Supplement", "1 scoop (32g)", 120, 27, 2, 1, 0),
        FoodItem("f_tofu", "Extra-Firm Organic Tofu", "Plant Protein", "180g block", 165, 18, 4, 9, 2),
        FoodItem("f_oats", "Rolled Steel-Cut Oats", "Complex Carbs", "60g dry", 228, 8, 40, 4, 6),
        FoodItem("f_brown_rice", "Steamed Jasmine / Brown Rice", "Carbs", "180g cooked", 215, 5, 45, 2, 3),
        FoodItem("f_quinoa", "Tri-Color Quinoa", "Carbs & Fiber", "185g cooked", 222, 8, 39, 4, 5),
        FoodItem("f_sweet_potato", "Roasted Sweet Potato", "Complex Carbs", "200g medium", 180, 4, 41, 0, 6),
        FoodItem("f_banana", "Ripe Banana", "Fruit", "1 medium (118g)", 105, 1, 27, 0, 3),
        FoodItem("f_berries", "Mixed Blueberries & Strawberries", "Antioxidants", "150g bowl", 72, 1, 17, 0, 4),
        FoodItem("f_avocado", "Fresh Hass Avocado", "Healthy Fats", "1/2 fruit (75g)", 120, 2, 6, 11, 5),
        FoodItem("f_almonds", "Raw Almonds", "Nuts & Fats", "28g handful", 164, 6, 6, 14, 4),
        FoodItem("f_peanut_butter", "Natural Peanut Butter", "Healthy Fats", "2 tbsp (32g)", 190, 8, 6, 16, 2),
        FoodItem("f_broccoli", "Steamed Broccoli Florets", "Vegetables", "150g serving", 52, 4, 10, 0, 4),
        FoodItem("f_spinach", "Baby Spinach & Kale Mix", "Greens", "100g bowl", 25, 3, 4, 0, 2),
        FoodItem("f_steak", "Lean Grass-Fed Sirloin", "Protein", "160g cooked", 295, 42, 0, 13, 0),
        FoodItem("f_tuna", "Light Chunk Tuna", "Lean Protein", "140g drained", 155, 34, 0, 1, 0),
        FoodItem("f_cottage_cheese", "Low-Fat Cottage Cheese", "Casein Protein", "180g cup", 145, 22, 6, 3, 0),
        FoodItem("f_sourdough", "Whole-Grain Sourdough Toast", "Carbs", "2 slices", 210, 8, 40, 2, 4),
        FoodItem("f_olive_oil", "Extra Virgin Olive Oil", "Healthy Fats", "1 tbsp (15ml)", 119, 0, 0, 14, 0)
    )

    val mealPlans: List<BalancedMealPlan> = listOf(
        BalancedMealPlan(
            id = "mp_lean_muscle",
            title = "Lean Muscle Performance",
            goalTag = "High Protein • Clean Surplus",
            totalCalories = 2420,
            proteinG = 192,
            carbsG = 248,
            fatG = 72,
            meals = listOf(
                MealPlanItem(MealSlot.BREAKFAST, "Protein Oats & Berries", "60g oats, 1 scoop whey, 150g berries, 1 tbsp almond butter", 490, 38, 56, 12),
                MealPlanItem(MealSlot.LUNCH, "Grilled Chicken & Quinoa Bowl", "180g chicken breast, 185g quinoa, broccoli, 1/2 avocado", 665, 58, 54, 21),
                MealPlanItem(MealSlot.SNACK, "Greek Yogurt Crunch", "200g 0% Greek yogurt, banana, 20g almonds", 340, 25, 36, 10),
                MealPlanItem(MealSlot.DINNER, "Wild Salmon & Sweet Potato", "180g salmon fillet, 250g roasted sweet potato, spinach", 725, 45, 62, 26),
                MealPlanItem(MealSlot.SNACK, "Pre-Sleep Casein Bowl", "180g cottage cheese with cinnamon", 200, 26, 40, 3)
            )
        ),
        BalancedMealPlan(
            id = "mp_fat_loss",
            title = "Metabolic Cut & Retain",
            goalTag = "Calorie Deficit • High Satiety",
            totalCalories = 1810,
            proteinG = 168,
            carbsG = 152,
            fatG = 54,
            meals = listOf(
                MealPlanItem(MealSlot.BREAKFAST, "Egg White & Spinach Scramble", "3 whole eggs + sourdough toast + berries", 435, 29, 44, 15),
                MealPlanItem(MealSlot.LUNCH, "Tuna & Quinoa Greens", "140g tuna, 140g quinoa, spinach, lemon olive oil", 450, 44, 34, 15),
                MealPlanItem(MealSlot.SNACK, "Whey Isolate & Apple", "1 scoop whey isolate + crisp apple", 215, 28, 24, 1),
                MealPlanItem(MealSlot.DINNER, "Sirloin Steak & Greens", "160g lean sirloin, 200g sweet potato, steamed broccoli", 530, 47, 45, 16),
                MealPlanItem(MealSlot.SNACK, "Evening Greek Yogurt", "150g 0% Greek yogurt", 180, 20, 5, 7)
            )
        ),
        BalancedMealPlan(
            id = "mp_plant_power",
            title = "Plant-Powered Athlete",
            goalTag = "Plant-Based • High Fiber",
            totalCalories = 2040,
            proteinG = 128,
            carbsG = 245,
            fatG = 62,
            meals = listOf(
                MealPlanItem(MealSlot.BREAKFAST, "Oatmeal & Peanut Butter", "70g oats, 2 tbsp natural peanut butter, banana", 525, 18, 72, 18),
                MealPlanItem(MealSlot.LUNCH, "Crispy Tofu Quinoa Bowl", "220g organic tofu, 185g quinoa, broccoli, avocado", 570, 34, 52, 24),
                MealPlanItem(MealSlot.SNACK, "Plant Protein Shake & Almonds", "Plant protein blend + 28g almonds", 320, 31, 14, 15),
                MealPlanItem(MealSlot.DINNER, "Sweet Potato & Edamame Plate", "250g sweet potato, roasted chickpeas, spinach", 625, 45, 107, 5)
            )
        )
    )

    val badges: List<AchievementBadge> = listOf(
        AchievementBadge("badge_first_workout", "First Blood", "Complete your very first FITPRO training session", "1 Workout", "bolt"),
        AchievementBadge("badge_five_workouts", "Iron Regular", "Log 5 total completed workout sessions", "5 Workouts", "fitness"),
        AchievementBadge("badge_ten_k_steps", "10K Strider", "Reach 10,000 steps in a single day", "10,000 Steps", "directions_walk"),
        AchievementBadge("badge_pr_breaker", "PR Breaker", "Set a new personal weight record on any lift", "1 Personal Record", "emoji_events"),
        AchievementBadge("badge_hydration_hero", "Hydration Hero", "Hit your daily 2,500ml water intake target", "2,500 ml Water", "water_drop"),
        AchievementBadge("badge_macro_tracker", "Macro Precision", "Log 3+ nutritious meals in a single day", "3 Meals Logged", "restaurant")
    )
}
