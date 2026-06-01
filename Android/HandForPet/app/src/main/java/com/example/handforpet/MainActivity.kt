package com.example.handforpet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import com.example.handforpet.ui.theme.HandForPetTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HandForPetTheme {
                HandForPetApp()
                // var currentScreen by remember { mutableStateOf<Screen>(LoginScreen) }
                // when(currentScreen) {
                //    LoginScreen -> LoginScreenContent(onLoginSuccess = { token, devices ->
                //        RetrofitClient.setToken(token) // Устанавливаем токен
                //        currentScreen = DeviceListScreen(devices)
                //    })
                //    DeviceListScreen -> DeviceListScreenContent(...)
                //    DeviceControlScreen -> DeviceControlScreenContent(...)
                // }
            }
        }
    }
}

@PreviewScreenSizes
@Composable
fun HandForPetApp() {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.HOME) }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    icon = {
                        Icon(
                            it.icon,
                            contentDescription = it.label
                        )
                    },
                    label = { Text(it.label) },
                    selected = it == currentDestination,
                    onClick = { currentDestination = it }
                )
            }
        }
    ) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            // !!! Здесь мы меняем отрисовку !!!
            when (currentDestination) {
                AppDestinations.HOME -> {
                    // !!! Замени Greeting на DeviceControlScreenContent !!!
                    Greeting(name = "Android", modifier = Modifier.padding(innerPadding))
                    // DeviceControlScreenContent(modifier = Modifier.padding(innerPadding))
                    //LoginScreen()
                    RegistrationScreen(onRegistrationSuccess = { /* Dummy callback */ })
                }
                AppDestinations.FAVORITES -> {
                    // Здесь контент для другой страницы
                    // Text("Favorites content", modifier = Modifier.padding(innerPadding))
                    DeviceControlScreenContent(modifier = Modifier.padding(innerPadding))
//                    DeviceListScreen(
//                        devices = listOf(
//                            //Device(uuid = "123", name = "For Puppy", serial_port = "COM3", baud_rate = 9600),
//                            //Device(uuid = "def-456", name = "Garage Door", serial_port = "COM4", baud_rate = 9600)
//                        ),
//                        onDeviceSelected = { }, // Пустой callback для превью
//                        onAddDeviceClick = { /* Dummy callback */ }
//                    )
                    //AddDeviceScreen(onDeviceAdded = { /* Dummy callback */ })
                }
                AppDestinations.PROFILE -> {
                    // Здесь контент для другой страницы
                    //Text("Profile content", modifier = Modifier.padding(innerPadding))
                    //AddDeviceScreen(onDeviceAdded = { /* Dummy callback */ })
                    ProfileScreen(
                        userProfile = UserProfile(username = "testuser", fullName = "Alexandra", petName = "Puppy"),
                        onAddDeviceClick = { /* Dummy callback */ }
                    )
                }
            }
        }
    }
}

enum class AppDestinations(
    val label: String,
    val icon: ImageVector,
) {
    HOME("Home", Icons.Default.Home),
    FAVORITES("Devices", Icons.Default.Favorite),
    PROFILE("Profile", Icons.Default.AccountBox),
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    HandForPetTheme {
        Greeting("Android")
    }
}