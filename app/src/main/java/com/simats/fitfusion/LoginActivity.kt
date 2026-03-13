package com.simats.fitfusion

import android.content.Intent
import android.os.Bundle
import android.app.Activity
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.fitfusion.ui.theme.FitFusionTheme
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.simats.fitfusion.network.ApiClient
import com.simats.fitfusion.network.LoginRequest
import android.widget.Toast
import org.json.JSONObject

class LoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // If user is already logged in, navigate to Home (Existing user)
        val userId = PrefManager.getUserId(this)
        if (userId != -1) {
            SessionManager.userId = userId
            // Sync AppState from PrefManager (Local)
            PrefManager.getName(this)?.let { AppState.userName.value = it }
            PrefManager.getGender(this)?.let { AppState.gender.value = it }
            PrefManager.getHeight(this)?.let { AppState.heightCm.intValue = it }
            PrefManager.getWeight(this)?.let { AppState.weightKg.intValue = it }
            PrefManager.getGoal(this)?.let { AppState.fitnessGoal.value = it }

            // Go to Home for any existing session
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
            return
        }

        setContent {
            FitFusionTheme {
                LoginScreen()
            }
        }
    }
}

@Composable
fun LoginScreen() {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    
    // Check if this login is coming from a fresh Signup (isNewUser = true)
    val isNewUser = (context as? Activity)?.intent?.getBooleanExtra("is_new_user", false) ?: false

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(40.dp))

                Text(
                    text = "Welcome Back",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1D2A38)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Sign in to continue your journey",
                    fontSize = 16.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(48.dp))

                // Email Field
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email / Phone") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    textStyle = TextStyle(color = Color.Black, fontSize = 16.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF009688),
                        unfocusedBorderColor = Color.LightGray,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Password Field
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    textStyle = TextStyle(color = Color.Black, fontSize = 16.sp),
                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                            Icon(
                                painter = painterResource(id = if (isPasswordVisible) R.drawable.ic_visibility_on else R.drawable.ic_visibility_off),
                                contentDescription = "Toggle Password Visibility",
                                tint = Color.Gray
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF009688),
                        unfocusedBorderColor = Color.LightGray,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    ClickableText(
                        text = AnnotatedString("Forgot password?"),
                        onClick = {
                            val intent = Intent(context, ForgotPasswordActivity::class.java)
                            context.startActivity(intent)
                        },
                        style = TextStyle(
                            color = Color(0xFF009688),
                            fontSize = 16.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                errorMessage?.let {
                    Text(text = it, color = Color.Red, fontSize = 14.sp, modifier = Modifier.padding(bottom = 16.dp))
                }

                // Login Button
                Button(
                    onClick = {
                        if (email.isBlank() || password.isBlank()) {
                            errorMessage = "Please enter email and password"
                            return@Button
                        }
                        isLoading = true
                        errorMessage = null
                        scope.launch(Dispatchers.IO) {
                            try {
                                val response = ApiClient.apiService.login(LoginRequest(email.trim(), password.trim()))
                                withContext(Dispatchers.Main) {
                                    isLoading = false
                                    if (response.isSuccessful) {
                                        val loginResponse = response.body()
                                        if (loginResponse != null && loginResponse.user != null) {
                                            val user = loginResponse.user
                                            
                                            // Session management
                                            SessionManager.userId = user.id
                                            PrefManager.saveUserId(context, user.id)
                                            PrefManager.saveName(context, user.full_name)
                                            AppState.userName.value = user.full_name

                                            // Sync profile data from backend if available
                                            user.gender?.let { 
                                                AppState.gender.value = it
                                                PrefManager.saveGender(context, it)
                                            }
                                            user.height?.let { 
                                                AppState.heightCm.intValue = it
                                                PrefManager.saveHeight(context, it)
                                            }
                                            user.weight?.let { 
                                                AppState.weightKg.intValue = it
                                                PrefManager.saveWeight(context, it)
                                            }
                                            user.goal?.let { 
                                                AppState.fitnessGoal.value = it
                                                PrefManager.saveGoal(context, it)
                                            }

                                            // Determine navigation based on isNewUser flag
                                            val intent = if (
                                                user.gender == null ||
                                                user.height == null ||
                                                user.weight == null ||
                                                user.goal == null
                                            ) {
                                                Intent(context, ProfileSetupActivity::class.java)
                                            } else {
                                                Intent(context, MainActivity::class.java)
                                            }
                                            
                                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                            context.startActivity(intent)
                                            (context as? Activity)?.finish()
                                            
                                            Toast.makeText(context, "Login successful", Toast.LENGTH_SHORT).show()
                                        } else {
                                            errorMessage = "User data missing in response"
                                        }
                                    } else {
                                        val errorMsg = try {
                                            val errorJson = response.errorBody()?.string()
                                            JSONObject(errorJson ?: "").optString("error", "Login failed")
                                        } catch (e: Exception) {
                                            "Login failed (${response.code()})"
                                        }
                                        errorMessage = errorMsg
                                    }
                                }
                            } catch (e: Exception) {
                                withContext(Dispatchers.Main) {
                                    isLoading = false
                                    errorMessage = "Network error: ${e.message}"
                                }
                            }
                        }
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF009688)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text(text = "Login", fontSize = 18.sp, color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Create New Account Text
                val annotatedString = buildAnnotatedString {
                    append("New here? ")
                    withStyle(style = SpanStyle(color = Color(0xFF009688))) {
                        append("Create New Account")
                    }
                }
                ClickableText(
                    text = annotatedString,
                    onClick = { offset ->
                        val intent = Intent(context, SignupActivity::class.java)
                        context.startActivity(intent)
                        (context as? Activity)?.finish()
                    },
                    style = TextStyle(
                        color = Color.Gray,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Powered by SIMATS
            Text(
                text = "Powered by SIMATS",
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
    }
}
