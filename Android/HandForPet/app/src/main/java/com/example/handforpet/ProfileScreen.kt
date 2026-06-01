package com.example.handforpet // Замени на свой пакет

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

// --- Dummy User Data ---
data class UserProfile(
    val username: String,
    val fullName: String?,
    val petName: String?
)

@Composable
fun ProfileScreen(
    userProfile: UserProfile, // Данные пользователя
    onAddDeviceClick: () -> Unit, // Callback для перехода к добавлению устройства
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("User Profile", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(24.dp))

        // Отображение информации о пользователе
        Text("Username: ${userProfile.username}", style = MaterialTheme.typography.titleMedium)
        if (userProfile.fullName != null && userProfile.fullName.isNotBlank()) {
            Text("Full Name: ${userProfile.fullName}", style = MaterialTheme.typography.titleMedium)
        }
        if (userProfile.petName != null && userProfile.petName.isNotBlank()) {
            Text("Pet's Name: ${userProfile.petName}", style = MaterialTheme.typography.titleMedium)
        }

        Divider(modifier = Modifier.padding(vertical = 20.dp))

        // Кнопка для добавления нового устройства
        Button(
            onClick = { onAddDeviceClick() }, // Вызываем callback для перехода
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add New Device")
        }

        // Здесь можно добавить кнопку выхода из системы (logout)
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    //HandForPetTheme {
        ProfileScreen(
            userProfile = UserProfile(username = "testuser", fullName = "Alexandr Ivanov", petName = "Buddy"),
            onAddDeviceClick = { /* Dummy callback */ }
        )
    //}
}