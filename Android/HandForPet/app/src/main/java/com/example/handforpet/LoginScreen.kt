// Файл: LoginScreen.kt
package com.example.handforpet // Замени на свой пакет

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

// Dummy model for Device to satisfy the List<Device> type
// In a real scenario, this would be fetched from the backend after login.
data class DeviceDummy(
    val uuid: String = "dummy-uuid-123",
    val name: String = "My Arduino",
    val serial_port: String = "COM3",
    val baud_rate: Int = 9600
)

@Composable
fun LoginScreen(
    //onLoginSuccess: (String, List<Device>) -> Unit, // Callback при успешном входе
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loginError by remember { mutableStateOf<String?>(null) }
    var isLoggingIn by remember { mutableStateOf(false) }

    // Функция для отправки запроса логина
    val attemptLogin: () -> Unit = {
        if (username.isBlank() || password.isBlank()) {
            loginError = "Username and password cannot be empty"
            //return //@attemptLogin
        }
        loginError = null
        isLoggingIn = true
        Log.d("LoginScreen", "Attempting login for user: $username")

        // Имитация сетевого запроса (в реальном приложении будет Retrofit)
        // Для скриншота, мы сразу вызываем onLoginSuccess
        // Замени этот блок на реальный Retrofit вызов:
        // RetrofitClient.instance.login(LoginRequest(username, password)).enqueue(...)

        // --- Имитация успешного ответа для скриншота ---
        // В реальном приложении вы должны получить токен и список устройств из ответа сервера
        val dummyToken = "dummy_jwt_token_for_user_${username}"
        //val dummyDevices = listOf(
        //    Device(uuid = "abc-123", name = "Living Room Light", serial_port = "COM3", baud_rate = 9600),
        //    Device(uuid = "def-456", name = "Garage Door", serial_port = "COM4", baud_rate = 9600)
        //)

        Toast.makeText(context, "Login successful for $username", Toast.LENGTH_SHORT).show()
        //onLoginSuccess(dummyToken, dummyDevices)
        isLoggingIn = false
        // --- Конец имитации ---
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center // Центрируем контент по вертикали
    ) {
        Text("Welcome!", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth()
            // В реальном приложении: visualTransformation = PasswordVisualTransformation()
        )

        if (loginError != null) {
            Text(text = loginError!!, color = MaterialTheme.colorScheme.error)
        }
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { attemptLogin() },
            enabled = !isLoggingIn, // Кнопка неактивна во время логина
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isLoggingIn) "Logging in..." else "Login")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Кнопка регистрации (для полноты, но без реальной логики)
        TextButton(onClick = { /* TODO: Add registration logic */ }) {
            Text("Don't have an account? Register")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    //HandForPetTheme {
        LoginScreen()
    //}
}

data class RegistrationRequest(val username: String, val password: String)

@Composable
fun RegistrationScreen(
    onRegistrationSuccess: () -> Unit, // Callback при успешной регистрации
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var registrationError by remember { mutableStateOf<String?>(null) }
    var isRegistering by remember { mutableStateOf(false) }

    // Функция для попытки регистрации
    val attemptRegistration: () -> Unit = {
        if (username.isBlank() || password.isBlank()) {
            registrationError = "Username and password cannot be empty"
            //return@attemptRegistration
        }
        registrationError = null
        isRegistering = true
        Log.d("RegistrationScreen", "Attempting registration for user: $username")

        // --- Имитация сетевого запроса для регистрации ---
        // Замени этот блок на реальный Retrofit вызов:
        // RetrofitClient.instance.registerUser(RegistrationRequest(username, password)).enqueue(...)

        val dummyResponse = mapOf("message" to "User registered successfully") // Имитация ответа

        Toast.makeText(context, "Registration successful", Toast.LENGTH_SHORT).show()
        onRegistrationSuccess() // Переходим на следующий экран
        isRegistering = false
        // --- Конец имитации ---
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Register", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Your name") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Your pet name") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        if (registrationError != null) {
            Text(text = registrationError!!, color = MaterialTheme.colorScheme.error)
        }
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { attemptRegistration() },
            enabled = !isRegistering,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isRegistering) "Registering..." else "Register")
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(onClick = { /* TODO: Go back to Login */ }) {
            Text("Already have an account? Login")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegistrationScreenPreview() {
    //HandForPetTheme {
        RegistrationScreen(onRegistrationSuccess = { /* Dummy callback */ })
    //}
}