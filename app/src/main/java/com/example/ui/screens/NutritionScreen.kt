package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.FoodItem
import com.example.data.model.MealSlot
import com.example.ui.components.FitProCard
import com.example.ui.theme.LocalFitProColors
import com.example.ui.viewmodel.NutritionUiState

@Composable
fun NutritionScreen(
    state: NutritionUiState,
    onSearchChange: (String) -> Unit,
    onLogFood: (FoodItem, MealSlot) -> Unit,
    onLogCustomMeal: (String, MealSlot, Int, Int, Int, Int) -> Unit,
    onDeleteLog: (Long) -> Unit,
    onAddWater: (Int) -> Unit
) {
    val extColors = LocalFitProColors.current
    var activeTab by remember { mutableStateOf(0) } // 0 = Today & Suggestions, 1 = Food DB, 2 = Meal Plans
    var selectedSlot by remember { mutableStateOf(MealSlot.LUNCH) }
    var showCustomMealDialog by remember { mutableStateOf(false) }

    if (showCustomMealDialog) {
        CustomMealDialog(
            defaultSlot = selectedSlot,
            onDismiss = { showCustomMealDialog = false },
            onSave = { name, slot, cals, pro, carbs, fat ->
                onLogCustomMeal(name, slot, cals, pro, carbs, fat)
                showCustomMealDialog = false
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("NUTRITION & DIET", style = MaterialTheme.typography.labelSmall, color = extColors.electricAccent)
                    Text("Fuel & Hydration", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { showCustomMealDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("add_custom_meal_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Custom Meal")
                }
            }
        }

        // Calories & Macros Card
        item {
            FitProCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text("Daily Calories", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "${state.caloriesConsumed} / ${state.caloriesGoal} kcal",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = extColors.electricAccent
                            )
                        }
                        Text(
                            "${(state.caloriesGoal - state.caloriesConsumed).coerceAtLeast(0)} left",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { (state.caloriesConsumed.toFloat() / state.caloriesGoal.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50)),
                        color = extColors.electricAccent,
                        trackColor = extColors.electricAccent.copy(alpha = 0.16f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MacroBar("Protein", state.proteinG, state.proteinGoal, extColors.electricAccent, Modifier.weight(1f))
                        MacroBar("Carbs", state.carbsG, state.carbsGoal, extColors.hydrationCyan, Modifier.weight(1f))
                        MacroBar("Fat", state.fatG, state.fatGoal, extColors.calorieCoral, Modifier.weight(1f))
                    }
                }
            }
        }

        // Water Intake Card
        item {
            FitProCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = extColors.hydrationCyan)
                            Column {
                                Text("Water Intake", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "${state.waterMl} / ${state.waterGoalMl} ml",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extColors.hydrationCyan
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { onAddWater(250) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("add_water_250_btn")
                            ) { Text("+250ml") }
                            Button(
                                onClick = { onAddWater(500) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = extColors.hydrationCyan,
                                    contentColor = Color(0xFF090A0D)
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("add_water_500_btn")
                            ) { Text("+500ml", fontWeight = FontWeight.Bold) }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { (state.waterMl.toFloat() / state.waterGoalMl.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = extColors.hydrationCyan,
                        trackColor = extColors.hydrationCyan.copy(alpha = 0.16f)
                    )
                }
            }
        }

        // Sub-Tabs & Meal Slot Picker
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = activeTab == 0, onClick = { activeTab = 0 }, label = { Text("Today & Picks") })
                FilterChip(selected = activeTab == 1, onClick = { activeTab = 1 }, label = { Text("Food Database") })
                FilterChip(selected = activeTab == 2, onClick = { activeTab = 2 }, label = { Text("Meal Plans") })
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MealSlot.entries.forEach { slot ->
                    FilterChip(
                        selected = selectedSlot == slot,
                        onClick = { selectedSlot = slot },
                        label = { Text(slot.label) }
                    )
                }
            }
        }

        when (activeTab) {
            0 -> {
                item {
                    Text("Healthy Suggestions for Remaining Macros", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                items(state.healthySuggestions, key = { "sug_${it.id}" }) { food ->
                    FoodItemCard(food = food, onAdd = { onLogFood(food, selectedSlot) })
                }
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Logged Today (${state.logs.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                if (state.logs.isEmpty()) {
                    item {
                        FitProCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "No meals logged today yet. Tap + on any food below or add a custom meal.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(state.logs, key = { it.id }) { log ->
                        FitProCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(log.foodName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${log.mealSlot} • ${log.calories} kcal • P ${log.proteinG}g / C ${log.carbsG}g / F ${log.fatG}g",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDeleteLog(log.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete log")
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                item {
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text("Search food database...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                items(state.filteredFoods, key = { it.id }) { food ->
                    FoodItemCard(food = food, onAdd = { onLogFood(food, selectedSlot) })
                }
            }

            2 -> {
                items(state.mealPlans, key = { it.id }) { plan ->
                    FitProCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(plan.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            TagBadge(plan.goalTag, accent = true)
                            Text(
                                "${plan.totalCalories} kcal • Protein ${plan.proteinG}g • Carbs ${plan.carbsG}g • Fat ${plan.fatG}g",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            plan.meals.forEach { meal ->
                                Surface(
                                    color = extColors.cardElevated,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("${meal.slot.label}: ${meal.title}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                        Text(meal.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            "${meal.calories} kcal • P ${meal.proteinG}g / C ${meal.carbsG}g / F ${meal.fatG}g",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = extColors.electricAccent
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MacroBar(label: String, current: Int, goal: Int, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("${current}g / ${goal}g", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (current.toFloat() / goal.coerceAtLeast(1)).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = color,
            trackColor = color.copy(alpha = 0.16f)
        )
    }
}

@Composable
private fun FoodItemCard(food: FoodItem, onAdd: () -> Unit) {
    val extColors = LocalFitProColors.current
    FitProCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(food.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    "${food.servingLabel} • ${food.calories} kcal",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extColors.electricAccent
                )
                Text(
                    "Protein ${food.proteinG}g • Carbs ${food.carbsG}g • Fat ${food.fatG}g • Fiber ${food.fiberG}g",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = onAdd,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = extColors.electricAccent,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Log ${food.name}", modifier = Modifier.size(18.dp))
                Text("Log", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CustomMealDialog(
    defaultSlot: MealSlot,
    onDismiss: () -> Unit,
    onSave: (String, MealSlot, Int, Int, Int, Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("450") }
    var protein by remember { mutableStateOf("35") }
    var carbs by remember { mutableStateOf("45") }
    var fat by remember { mutableStateOf("14") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Custom Meal (${defaultSlot.label})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Meal Name") }, singleLine = true)
                OutlinedTextField(value = calories, onValueChange = { calories = it.filter(Char::isDigit) }, label = { Text("Calories (kcal)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = protein, onValueChange = { protein = it.filter(Char::isDigit) }, label = { Text("P (g)") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = carbs, onValueChange = { carbs = it.filter(Char::isDigit) }, label = { Text("C (g)") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = fat, onValueChange = { fat = it.filter(Char::isDigit) }, label = { Text("F (g)") }, modifier = Modifier.weight(1f), singleLine = true)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        name.ifBlank { "Custom Meal" },
                        defaultSlot,
                        calories.toIntOrNull() ?: 0,
                        protein.toIntOrNull() ?: 0,
                        carbs.toIntOrNull() ?: 0,
                        fat.toIntOrNull() ?: 0
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
