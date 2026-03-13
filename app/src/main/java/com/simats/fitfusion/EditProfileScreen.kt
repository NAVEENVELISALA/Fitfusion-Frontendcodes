package com.simats.fitfusion

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var fullName by remember { mutableStateOf(AppState.userName.value) }
    var selectedGender by remember { mutableStateOf(AppState.gender.value) }
    var height by remember { mutableIntStateOf(AppState.heightCm.intValue) }
    var weight by remember { mutableIntStateOf(AppState.weightKg.intValue) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(44.dp)
                    .shadow(2.dp, RoundedCornerShape(12.dp))
                    .background(Color.White, RoundedCornerShape(12.dp))
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow_back),
                    contentDescription = "Back",
                    tint = Color(0xFF111827)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Edit Profile",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111827)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Avatar Preview (Matching Profile Screen style)
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier.size(80.dp),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF00BFA5).copy(alpha = 0.1f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = fullName.take(1).uppercase(),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00BFA5)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Full Name Field
        Text(
            text = "Full Name",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1D2A38),
            modifier = Modifier.padding(bottom = 8.dp)
        )
        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color(0xFFF8FAFC),
                focusedContainerColor = Color.White,
                unfocusedBorderColor = Color(0xFFF1F5F9),
                focusedBorderColor = Color(0xFF00BFA5)
            ),
            placeholder = { Text("Enter your name") }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Height & Weight Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Height Field
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Height (cm)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1D2A38), modifier = Modifier.padding(bottom = 8.dp))
                OutlinedTextField(
                    value = height.toString(),
                    onValueChange = { height = it.toIntOrNull() ?: height },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = Color(0xFFF8FAFC),
                        focusedContainerColor = Color.White,
                        unfocusedBorderColor = Color(0xFFF1F5F9),
                        focusedBorderColor = Color(0xFF00BFA5)
                    ),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                )
            }

            // Weight Field
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Weight (kg)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1D2A38), modifier = Modifier.padding(bottom = 8.dp))
                OutlinedTextField(
                    value = weight.toString(),
                    onValueChange = { weight = it.toIntOrNull() ?: weight },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = Color(0xFFF8FAFC),
                        focusedContainerColor = Color.White,
                        unfocusedBorderColor = Color(0xFFF1F5F9),
                        focusedBorderColor = Color(0xFF00BFA5)
                    ),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Gender Selection
        Text(
            text = "Gender",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1D2A38),
            modifier = Modifier.padding(bottom = 12.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GenderOption(text = "Male", isSelected = selectedGender == "Male", onClick = { selectedGender = "Male" }, modifier = Modifier.weight(1f))
            GenderOption(text = "Female", isSelected = selectedGender == "Female", onClick = { selectedGender = "Female" }, modifier = Modifier.weight(1f))
            GenderOption(text = "Other", isSelected = selectedGender == "Other", onClick = { selectedGender = "Other" }, modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Save Button
        Button(
            onClick = {
                // Update AppState
                AppState.userName.value = fullName
                AppState.gender.value = selectedGender
                AppState.heightCm.intValue = height
                AppState.weightKg.intValue = weight

                // Persist to PrefManager
                PrefManager.saveName(context, fullName)
                PrefManager.saveGender(context, selectedGender)
                PrefManager.saveHeight(context, height)
                PrefManager.saveWeight(context, weight)

                onBack()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = Color(0xFF00BFA5)),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00BFA5))
        ) {
            Text(text = "Save Changes", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun GenderOption(text: String, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val backgroundColor = if (isSelected) Color(0xFFF0FDFA) else Color.White
    val borderColor = if (isSelected) Color(0xFF2DD4BF) else Color(0xFFF1F5F9)
    val textColor = if (isSelected) Color(0xFF0D9488) else Color(0xFF94A3B8)

    Surface(
        modifier = modifier
            .height(56.dp)
            .clickable { onClick() }
            .border(1.dp, borderColor, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text = text, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
        }
    }
}
