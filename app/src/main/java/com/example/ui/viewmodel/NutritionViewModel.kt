package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.NutritionCatalog
import com.example.data.local.NutritionLogEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.BalancedMealPlan
import com.example.data.model.FoodItem
import com.example.data.model.MealSlot
import com.example.data.repository.FitnessRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NutritionUiState(
    val caloriesConsumed: Int = 0,
    val caloriesGoal: Int = 2200,
    val proteinG: Int = 0,
    val proteinGoal: Int = 165,
    val carbsG: Int = 0,
    val carbsGoal: Int = 220,
    val fatG: Int = 0,
    val fatGoal: Int = 70,
    val waterMl: Int = 0,
    val waterGoalMl: Int = 2500,
    val logs: List<NutritionLogEntity> = emptyList(),
    val searchQuery: String = "",
    val filteredFoods: List<FoodItem> = NutritionCatalog.foodDatabase,
    val healthySuggestions: List<FoodItem> = emptyList(),
    val mealPlans: List<BalancedMealPlan> = NutritionCatalog.mealPlans
)

class NutritionViewModel(
    private val userId: String,
    private val userProfileFlow: StateFlow<UserProfileEntity?>,
    private val fitnessRepository: FitnessRepository
) : ViewModel() {

    private val todayIso = fitnessRepository.todayIso()
    private val searchQuery = MutableStateFlow("")

    val uiState: StateFlow<NutritionUiState> = combine(
        userProfileFlow,
        fitnessRepository.observeNutritionForDate(userId, todayIso),
        fitnessRepository.observeWaterForDate(userId, todayIso),
        searchQuery
    ) { profile, logs, waterMl, query ->
        val cals = logs.sumOf { it.calories }
        val pro = logs.sumOf { it.proteinG }
        val carbs = logs.sumOf { it.carbsG }
        val fat = logs.sumOf { it.fatG }

        val calsGoal = profile?.dailyCaloriesGoal ?: 2200
        val proGoal = profile?.dailyProteinGoal ?: 165
        val carbsGoal = profile?.dailyCarbsGoal ?: 220
        val fatGoal = profile?.dailyFatGoal ?: 70
        val waterGoal = profile?.dailyWaterMlGoal ?: 2500

        val remainingCals = (calsGoal - cals).coerceAtLeast(100)
        val remainingProtein = (proGoal - pro).coerceAtLeast(0)

        val filteredFoods = NutritionCatalog.foodDatabase.filter { food ->
            query.isBlank() ||
                food.name.contains(query, ignoreCase = true) ||
                food.category.contains(query, ignoreCase = true)
        }

        val suggestions = NutritionCatalog.foodDatabase
            .filter { it.calories <= remainingCals + 120 }
            .sortedByDescending {
                if (remainingProtein > 25) it.proteinG else (it.proteinG + it.fiberG * 2)
            }
            .take(5)

        NutritionUiState(
            caloriesConsumed = cals,
            caloriesGoal = calsGoal,
            proteinG = pro,
            proteinGoal = proGoal,
            carbsG = carbs,
            carbsGoal = carbsGoal,
            fatG = fat,
            fatGoal = fatGoal,
            waterMl = waterMl,
            waterGoalMl = waterGoal,
            logs = logs,
            searchQuery = query,
            filteredFoods = filteredFoods,
            healthySuggestions = suggestions
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NutritionUiState())

    fun setSearchQuery(q: String) { searchQuery.value = q }

    fun logFood(food: FoodItem, slot: MealSlot) {
        viewModelScope.launch {
            fitnessRepository.logFoodItem(userId, food, slot)
        }
    }

    fun logCustomMeal(name: String, slot: MealSlot, calories: Int, protein: Int, carbs: Int, fat: Int) {
        if (name.isBlank()) return
        viewModelScope.launch {
            fitnessRepository.logCustomMeal(userId, name, slot, calories, protein, carbs, fat)
        }
    }

    fun deleteLog(logId: Long) {
        viewModelScope.launch {
            fitnessRepository.deleteNutritionLog(userId, logId)
        }
    }

    fun addWater(deltaMl: Int) {
        viewModelScope.launch {
            fitnessRepository.addWater(userId, deltaMl)
        }
    }

    class Factory(
        private val userId: String,
        private val userProfileFlow: StateFlow<UserProfileEntity?>,
        private val fitnessRepository: FitnessRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NutritionViewModel(userId, userProfileFlow, fitnessRepository) as T
        }
    }
}
