package com.example.arise.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.arise.model.*
import com.example.arise.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(onComplete: (User) -> Unit) {
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }

    var genderExpanded by remember { mutableStateOf(false) }
    var selectedGender by remember { mutableStateOf(Gender.MALE) }

    var activityExpanded by remember { mutableStateOf(false) }
    var selectedActivity by remember { mutableStateOf(ActivityLevel.MODERATE) }

    var goalExpanded by remember { mutableStateOf(false) }
    var selectedGoal by remember { mutableStateOf(FitnessGoal.GENERAL_FITNESS) }

    var errorMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SystemBg)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        // Header
        Text(
            "[ SYSTEM ]",
            color = SystemCyan,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 4.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "NEW HUNTER\nREGISTRATION",
            color = SystemLavender,
            fontSize = 26.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 2.sp,
            textAlign = TextAlign.Center,
            lineHeight = 34.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            "The System requires your data to calculate initial stats.",
            color = SystemTextDim,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Form card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SystemSurface)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(SystemPurple, SystemCyan)
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(20.dp)
        ) {
            Column {
                SystemTextField(value = name, onValueChange = { name = it }, label = "HUNTER NAME")
                Spacer(modifier = Modifier.height(12.dp))
                SystemTextField(value = age, onValueChange = { age = it.filter { c -> c.isDigit() } }, label = "AGE")
                Spacer(modifier = Modifier.height(12.dp))
                SystemTextField(value = height, onValueChange = { height = it.filter { c -> c.isDigit() || c == '.' } }, label = "HEIGHT (cm)")
                Spacer(modifier = Modifier.height(12.dp))
                SystemTextField(value = weight, onValueChange = { weight = it.filter { c -> c.isDigit() || c == '.' } }, label = "WEIGHT (kg)")

                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = SystemPurple.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(16.dp))

                // Gender dropdown
                SystemDropdown(
                    label = "GENDER",
                    selected = selectedGender.name,
                    expanded = genderExpanded,
                    onExpandChange = { genderExpanded = !genderExpanded },
                    onDismiss = { genderExpanded = false },
                    items = Gender.values().map { it.name },
                    onItemSelected = {
                        selectedGender = Gender.valueOf(it)
                        genderExpanded = false
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Activity dropdown
                SystemDropdown(
                    label = "ACTIVITY LEVEL",
                    selected = selectedActivity.name,
                    expanded = activityExpanded,
                    onExpandChange = { activityExpanded = !activityExpanded },
                    onDismiss = { activityExpanded = false },
                    items = ActivityLevel.values().map { it.name },
                    onItemSelected = {
                        selectedActivity = ActivityLevel.valueOf(it)
                        activityExpanded = false
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Goal dropdown
                SystemDropdown(
                    label = "OBJECTIVE",
                    selected = selectedGoal.name,
                    expanded = goalExpanded,
                    onExpandChange = { goalExpanded = !goalExpanded },
                    onDismiss = { goalExpanded = false },
                    items = FitnessGoal.values().map { it.name },
                    onItemSelected = {
                        selectedGoal = FitnessGoal.valueOf(it)
                        goalExpanded = false
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (errorMessage.isNotEmpty()) {
            Text(
                errorMessage,
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Begin button
        Button(
            onClick = {
                val ageInt = age.toIntOrNull()
                val heightFloat = height.toFloatOrNull()
                val weightFloat = weight.toFloatOrNull()

                if (name.isBlank() || ageInt == null || heightFloat == null || weightFloat == null) {
                    errorMessage = "Fill all fields with valid values, Hunter."
                    return@Button
                }

                errorMessage = ""
                onComplete(
                    User(
                        name = name,
                        age = ageInt,
                        heightCm = heightFloat,
                        weightKg = weightFloat,
                        gender = selectedGender,
                        activityLevel = selectedActivity,
                        fitnessGoal = selectedGoal
                    )
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SystemPurple,
                contentColor = SystemLavender
            ),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                "ARISE",
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 4.sp
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SystemTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(
                label,
                color = SystemTextDim,
                fontSize = 11.sp,
                letterSpacing = 1.sp
            )
        },
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = SystemCyan,
            unfocusedBorderColor = SystemPurple.copy(alpha = 0.5f),
            focusedTextColor = SystemLavender,
            unfocusedTextColor = SystemLavender,
            cursorColor = SystemCyan
        ),
        shape = RoundedCornerShape(8.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SystemDropdown(
    label: String,
    selected: String,
    expanded: Boolean,
    onExpandChange: () -> Unit,
    onDismiss: () -> Unit,
    items: List<String>,
    onItemSelected: (String) -> Unit
) {
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { onExpandChange() }
    ) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = {
                Text(
                    label,
                    color = SystemTextDim,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SystemCyan,
                unfocusedBorderColor = SystemPurple.copy(alpha = 0.5f),
                focusedTextColor = SystemLavender,
                unfocusedTextColor = SystemLavender
            ),
            shape = RoundedCornerShape(8.dp)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = onDismiss,
            modifier = Modifier.background(SystemSurface)
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = {
                        Text(
                            item,
                            color = SystemLavender,
                            fontSize = 13.sp
                        )
                    },
                    onClick = { onItemSelected(item) }
                )
            }
        }
    }
}