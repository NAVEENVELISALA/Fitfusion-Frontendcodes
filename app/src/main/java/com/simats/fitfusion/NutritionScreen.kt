package com.simats.fitfusion

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image

enum class NutritionCategory(val label: String, val icon: String) {
    FRUITS("FRUITS", "🍎"),
    VEGETABLES("VEGETABLES", "🥦"),
    VEG_FOOD("VEG FOOD", "🥗"),
    NON_VEG("NON VEG", "🍗"),
    PROTEIN("PROTEIN", "🥚"),
    DRINKS("DRINKS", "🥛")
}

data class NutritionItem(
    val name: String,
    val category: NutritionCategory,
    val kcal: Int,
    val protein: Double,
    val carbs: Double,
    val vitamin: String,
    val imageRes: Int
)

val mockNutritionItems = listOf(
    // FRUITS
    NutritionItem("Apple", NutritionCategory.FRUITS, 95, 0.5, 25.0, "VITAMIN C", R.drawable.apple),
    NutritionItem("Banana", NutritionCategory.FRUITS, 105, 1.3, 27.0, "VITAMIN B6", R.drawable.banana),
    NutritionItem("Orange", NutritionCategory.FRUITS, 62, 1.2, 15.0, "VITAMIN C", R.drawable.orange),
    NutritionItem("Mango", NutritionCategory.FRUITS, 202, 2.8, 50.0, "VITAMIN C", R.drawable.mango),
    NutritionItem("Pineapple", NutritionCategory.FRUITS, 82, 0.9, 21.6, "VITAMIN C", R.drawable.pineapple),
    NutritionItem("Strawberry", NutritionCategory.FRUITS, 32, 0.7, 7.7, "VITAMIN C", R.drawable.strawberry),
    NutritionItem("Watermelon", NutritionCategory.FRUITS, 46, 0.9, 11.5, "VITAMIN A", R.drawable.watermelon),
    NutritionItem("Papaya", NutritionCategory.FRUITS, 120, 2.1, 30.0, "VITAMIN C", R.drawable.papaya),
    NutritionItem("Grapes", NutritionCategory.FRUITS, 104, 1.1, 27.3, "VITAMIN K", R.drawable.grapes),
    NutritionItem("Kiwi", NutritionCategory.FRUITS, 42, 0.8, 10.1, "VITAMIN C", R.drawable.kiwi),

    // VEGETABLES
    NutritionItem("Broccoli", NutritionCategory.VEGETABLES, 55, 3.7, 11.2, "VITAMIN K", R.drawable.broccoli),
    NutritionItem("Carrot", NutritionCategory.VEGETABLES, 41, 0.9, 9.6, "VITAMIN A", R.drawable.carrot),
    NutritionItem("Spinach", NutritionCategory.VEGETABLES, 23, 2.9, 3.6, "VITAMIN A", R.drawable.spinach),
    NutritionItem("Tomato", NutritionCategory.VEGETABLES, 18, 0.9, 3.9, "VITAMIN C", R.drawable.tomato),
    NutritionItem("Cucumber", NutritionCategory.VEGETABLES, 16, 0.7, 3.6, "VITAMIN K", R.drawable.cucumber),
    NutritionItem("Cabbage", NutritionCategory.VEGETABLES, 22, 1.1, 5.2, "VITAMIN C", R.drawable.cabbage),
    NutritionItem("Cauliflower", NutritionCategory.VEGETABLES, 25, 2.0, 5.0, "VITAMIN C", R.drawable.cauliflower),
    NutritionItem("Bell Pepper", NutritionCategory.VEGETABLES, 24, 1.0, 4.6, "VITAMIN C", R.drawable.bell_pepper),
    NutritionItem("Beetroot", NutritionCategory.VEGETABLES, 43, 1.6, 9.6, "FOLATE", R.drawable.beetroot),
    NutritionItem("Peas", NutritionCategory.VEGETABLES, 81, 5.4, 14.5, "VITAMIN A", R.drawable.peas),

    // VEG_FOOD
    NutritionItem("Veg Salad", NutritionCategory.VEG_FOOD, 150, 5.0, 15.0, "VITAMIN A", R.drawable.veg_salad),
    NutritionItem("Veg Soup", NutritionCategory.VEG_FOOD, 90, 3.0, 12.0, "VITAMIN C", R.drawable.veg_soup),
    NutritionItem("Veg Curry", NutritionCategory.VEG_FOOD, 220, 6.0, 20.0, "IRON", R.drawable.veg_curry),
    NutritionItem("Vegetable Rice", NutritionCategory.VEG_FOOD, 250, 5.0, 45.0, "MAGNESIUM", R.drawable.vegetable_rice),
    NutritionItem("Veg Wrap", NutritionCategory.VEG_FOOD, 280, 8.0, 35.0, "CALCIUM", R.drawable.veg_wrap),
    NutritionItem("Veg Sandwich", NutritionCategory.VEG_FOOD, 260, 9.0, 32.0, "FIBER", R.drawable.veg_sandwich),
    NutritionItem("Veg Pasta", NutritionCategory.VEG_FOOD, 310, 10.0, 48.0, "IRON", R.drawable.veg_pasta),
    NutritionItem("Veg Stirfry", NutritionCategory.VEG_FOOD, 180, 4.0, 15.0, "VITAMIN C", R.drawable.veg_stirfry),
    NutritionItem("Veg Noodles", NutritionCategory.VEG_FOOD, 290, 7.0, 40.0, "MAGNESIUM", R.drawable.veg_noodles),
    NutritionItem("Veg Bowl", NutritionCategory.VEG_FOOD, 350, 12.0, 50.0, "PROTEIN", R.drawable.veg_bowl),

    // NON_VEG
    NutritionItem("Grilled Chicken", NutritionCategory.NON_VEG, 165, 31.0, 0.0, "VITAMIN B6", R.drawable.grilled_chicken),
    NutritionItem("Chicken Curry", NutritionCategory.NON_VEG, 240, 25.0, 10.0, "IRON", R.drawable.chicken_curry),
    NutritionItem("Boiled Egg", NutritionCategory.NON_VEG, 78, 6.0, 0.6, "VITAMIN B12", R.drawable.boiled_egg),
    NutritionItem("Omelette", NutritionCategory.NON_VEG, 154, 11.0, 1.0, "VITAMIN D", R.drawable.omelette),
    NutritionItem("Fish Grill", NutritionCategory.NON_VEG, 208, 20.0, 0.0, "VITAMIN D", R.drawable.fish_grill),
    NutritionItem("Fish Curry", NutritionCategory.NON_VEG, 260, 18.0, 12.0, "IRON", R.drawable.fish_curry),
    NutritionItem("Chicken Salad", NutritionCategory.NON_VEG, 190, 22.0, 8.0, "VITAMIN A", R.drawable.chicken_salad),
    NutritionItem("Chicken Wrap", NutritionCategory.NON_VEG, 320, 25.0, 30.0, "FIBER", R.drawable.chicken_wrap),
    NutritionItem("Chicken Rice", NutritionCategory.NON_VEG, 350, 28.0, 45.0, "ZINC", R.drawable.chicken_rice),
    NutritionItem("Shrimp", NutritionCategory.NON_VEG, 99, 24.0, 0.2, "B12", R.drawable.shrimp),

    // PROTEIN
    NutritionItem("Protein Shake", NutritionCategory.PROTEIN, 160, 30.0, 4.0, "BCAA", R.drawable.protein_shake),
    NutritionItem("Peanut Butter", NutritionCategory.PROTEIN, 190, 8.0, 6.0, "VITAMIN E", R.drawable.peanut_butter),
    NutritionItem("Tofu", NutritionCategory.PROTEIN, 144, 15.8, 2.8, "CALCIUM", R.drawable.tofu),
    NutritionItem("Paneer", NutritionCategory.PROTEIN, 265, 18.0, 3.4, "CALCIUM", R.drawable.paneer),
    NutritionItem("Chickpeas", NutritionCategory.PROTEIN, 269, 14.5, 45.0, "FOLATE", R.drawable.chickpeas),
    NutritionItem("Lentils", NutritionCategory.PROTEIN, 116, 9.0, 20.0, "FOLATE", R.drawable.lentils),
    NutritionItem("Quinoa", NutritionCategory.PROTEIN, 222, 8.1, 39.4, "MAGNESIUM", R.drawable.quinoa),
    NutritionItem("Almonds", NutritionCategory.PROTEIN, 579, 21.1, 21.6, "VITAMIN E", R.drawable.almonds),
    NutritionItem("Greek Yogurt", NutritionCategory.PROTEIN, 100, 10.0, 3.6, "CALCIUM", R.drawable.greek_yogurt),
    NutritionItem("Soybeans", NutritionCategory.PROTEIN, 173, 16.6, 9.9, "IRON", R.drawable.soybeans),

    // DRINKS
    NutritionItem("Water", NutritionCategory.DRINKS, 0, 0.0, 0.0, "MINERALS", R.drawable.water),
    NutritionItem("Lemon Water", NutritionCategory.DRINKS, 9, 0.0, 2.0, "VITAMIN C", R.drawable.lemon_water),
    NutritionItem("Coconut Water", NutritionCategory.DRINKS, 45, 0.5, 11.0, "POTASSIUM", R.drawable.coconut_water),
    NutritionItem("Green Tea", NutritionCategory.DRINKS, 2, 0.0, 0.0, "ANTIOXIDANTS", R.drawable.green_tea),
    NutritionItem("Smoothie", NutritionCategory.DRINKS, 250, 4.0, 45.0, "VITAMIN C", R.drawable.smoothie),
    NutritionItem("Protein Smoothie", NutritionCategory.DRINKS, 320, 25.0, 40.0, "BCAA", R.drawable.protein_smoothie),
    NutritionItem("Orange Juice", NutritionCategory.DRINKS, 112, 1.7, 25.8, "VITAMIN C", R.drawable.orange_juice),
    NutritionItem("Vegetable Juice", NutritionCategory.DRINKS, 42, 2.0, 9.0, "VITAMIN A", R.drawable.vegetable_juice),
    NutritionItem("Detox Drink", NutritionCategory.DRINKS, 15, 0.5, 4.0, "ANTIOXIDANTS", R.drawable.detox_drink),
    NutritionItem("Milk", NutritionCategory.DRINKS, 103, 8.0, 12.0, "CALCIUM", R.drawable.milk)
)

@Composable
fun NutritionScreen(onBack: () -> Unit) {
    var selectedCategory by remember { mutableStateOf(NutritionCategory.FRUITS) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9FBFC))
            .statusBarsPadding()
    ) {
        // App Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Surface(
                onClick = onBack,
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                modifier = Modifier
                    .size(44.dp)
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("←", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                }
            }
            Spacer(modifier = Modifier.width(20.dp))
            Text(
                text = "Nutrition Guide",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF0F172A)
            )
        }

        Text(
            text = "Explore nutritional information for different food categories to fuel your workouts properly.",
            fontSize = 14.sp,
            color = Color(0xFF64748B),
            lineHeight = 22.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Horizontal Category Row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(NutritionCategory.values()) { category ->
                val isSelected = category == selectedCategory
                
                Surface(
                    onClick = { selectedCategory = category },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) Color(0xFF009688) else Color.White,
                    shadowElevation = if (isSelected) 8.dp else 0.dp,
                    border = if (!isSelected) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)) else null,
                    modifier = Modifier.height(44.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = category.icon,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Text(
                            text = category.label,
                            color = if (isSelected) Color.White else Color(0xFF64748B),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Vertical List Items
        val displayedItems = mockNutritionItems.filter { it.category == selectedCategory }

        LazyColumn(
            contentPadding = PaddingValues(bottom = 80.dp, start = 24.dp, end = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(displayedItems) { item ->
                NutritionCard(item)
            }
        }
    }
}

@Composable
fun NutritionCard(item: NutritionItem) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF1F5F9)),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Real Image from Coil
            Image(
                painter = androidx.compose.ui.res.painterResource(id = item.imageRes),
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF8FAFC))
            )

            Spacer(modifier = Modifier.width(20.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Stats Grid
                Row(modifier = Modifier.fillMaxWidth()) {
                    // Left Column
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🔥", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "${item.kcal} KCAL",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF475569)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("⚡", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "${item.carbs}G CARBS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF475569)
                            )
                        }
                    }

                    // Right Column
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("〰️", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "${item.protein}G PROTEIN",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF475569)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("❤️", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                item.vitamin,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF475569)
                            )
                        }
                    }
                }
            }
        }
    }
}
