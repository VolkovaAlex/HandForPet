// Файл: DeviceControlScreen.kt
package com.example.handforpet // Замени на свой пакет

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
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

// Если у тебя еще нет DeviceStatus и ControlCommand, скопируй их из предыдущих шагов
// Например, в папку 'data' или просто в этот же файл для простоты
data class ServoState(
    val mode: String?, // "idle", "moving_forward", "moving_backward"
    val angle: Int? // Если Arduino будет слать текущий угол
)
data class DeviceStatus(
    val currentStatus: String?,
    val isRunning: Boolean,
    val currentMode: String,
    val batteryLevel: Int,
    val serverControlActive: Boolean?,
    val servo1: ServoState,
    val servo2: ServoState,
    val error: String?
)

data class ControlCommand(
    val command: String
)

// Функция для отправки команды
/*private fun sendCommandToBackend(
    commandString: String,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    val command = ControlCommand(commandString)
    RetrofitClient.instance.sendControlCommand(command).enqueue(object : Callback<Void> {
        override fun onResponse(call: Call<Void>, response: Response<Void>) {
            if (response.isSuccessful) {
                onSuccess()
            } else {
                onError("Failed to send command: ${response.code()}")
                Log.e("DeviceControl", "Failed to send command: ${response.code()} - ${response.message()}")
            }
        }

        override fun onFailure(call: Call<Void>, t: Throwable) {
            onError("Network error: ${t.message}")
            Log.e("DeviceControl", "Network error", t)
        }
    })
}*/

// Функция для получения статуса
private fun getStatusFromBackend(
    onStatusReceived: (String) -> Unit
) {
    RetrofitClient.instance.getDeviceStatus().enqueue(object : Callback<DeviceStatus> {
        override fun onResponse(call: Call<DeviceStatus>, response: Response<DeviceStatus>) {
            if (response.isSuccessful) {
                val status = response.body()
                status?.let {
                    val newStatus = "Status: ${it.currentMode} | Battery: ${it.batteryLevel}%"
                    onStatusReceived(newStatus)
                } ?: run {
                    onStatusReceived("Status: Empty response")
                }
            } else {
                onStatusReceived("Status: Error ${response.code()}")
                Log.e("DeviceControl", "Failed to get status: ${response.code()} - ${response.message()}")
            }
        }

        override fun onFailure(call: Call<DeviceStatus>, t: Throwable) {
            onStatusReceived("Status: Network Error")
            Log.e("DeviceControl", "Network error getting status", t)
        }
    })
}


@Composable
fun DeviceControlScreenContent(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    // Состояния UI
    var connectionStatusText by remember { mutableStateOf("Status: Connecting...") }
    var servo1Mode by remember { mutableStateOf("idle") }
    var servo1Angle by remember { mutableStateOf(0) }
    var servo2Mode by remember { mutableStateOf("idle") }
    var servo2Angle by remember { mutableStateOf(0) }
    var serverError by remember { mutableStateOf<String?>(null) }

    // Функция для получения статуса
    val fetchDeviceStatus: () -> Unit = {
        RetrofitClient.instance.getDeviceStatus().enqueue(object : Callback<DeviceStatus> {
            override fun onResponse(call: Call<DeviceStatus>, response: Response<DeviceStatus>) {
                if (response.isSuccessful) {
                    val status = response.body()
                    status?.let {
                        serverError = it.error // Обновляем поле ошибки
                        connectionStatusText = "Status: ${it.currentStatus ?: "Connected"}"

                        servo1Mode = it.servo1?.mode ?: "idle"
                        servo1Angle = it.servo1?.angle ?: 0
                        servo2Mode = it.servo2?.mode ?: "idle"
                        servo2Angle = it.servo2?.angle ?: 0

                        Log.d("DeviceControlScreen", "Status updated: S1=$servo1Mode($servo1Angle), S2=$servo2Mode($servo2Angle)")
                    } ?: run {
                        Log.e("DeviceControlScreen", "Response body is null")
                        connectionStatusText = "Status: Response Error"
                        serverError = "Received empty status response"
                    }
                } else {
                    Log.e("DeviceControlScreen", "Failed to get status: ${response.code()} - ${response.message()}")
                    connectionStatusText = "Status: Error ${response.code()}"
                    serverError = "Failed to get status: ${response.code()}"
                }
            }

            override fun onFailure(call: Call<DeviceStatus>, t: Throwable) {
                Log.e("DeviceControlScreen", "Network error getting status", t)
                connectionStatusText = "Status: Network Error"
                serverError = "Network error: ${t.message}"
            }
        })
    }

    // Функция для отправки команд
    val sendCommand: (String) -> Unit = { commandString ->
        Log.d("DeviceControlScreen", "Sending command: $commandString")
        RetrofitClient.instance.sendControlCommand(ControlCommand(commandString)).enqueue(object : Callback<Map<String, String>> {
            override fun onResponse(call: Call<Map<String, String>>, response: Response<Map<String, String>>) {
                if (response.isSuccessful) {
                    val responseBody = response.body()
                    val message = responseBody?.get("message") ?: "Command sent"
                    val arduinoResponse = responseBody?.get("arduino_response") ?: "No Arduino response"
                    Log.i("DeviceControlScreen", "Command sent: $message. Arduino: $arduinoResponse")
                    Toast.makeText(context, "$message ($arduinoResponse)", Toast.LENGTH_SHORT).show()
                    fetchDeviceStatus() // Обновляем статус после отправки
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Unknown error"
                    Log.e("DeviceControlScreen", "Failed to send command: ${response.code()} - $errorBody")
                    Toast.makeText(context, "Failed to send command: ${response.code()}", Toast.LENGTH_SHORT).show()
                    serverError = "Failed to send command: ${response.code()}"
                }
            }

            override fun onFailure(call: Call<Map<String, String>>, t: Throwable) {
                Log.e("DeviceControlScreen", "Network error sending command", t)
                Toast.makeText(context, "Network error: ${t.message}", Toast.LENGTH_LONG).show()
                serverError = "Network error: ${t.message}"
                connectionStatusText = "Status: Network Error"
            }
        })
    }


    // Загрузка статуса при первом появлении экрана
    LaunchedEffect(Unit) {
        fetchDeviceStatus()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(text = connectionStatusText, style = MaterialTheme.typography.bodyLarge)

        if (serverError != null) {
            Text(text = "Server Error: $serverError", color = MaterialTheme.colorScheme.error)
        }

        Divider(modifier = Modifier.padding(vertical = 10.dp))

        Text("Servo 1: ${servo1Mode} (${servo1Angle} deg)", style = MaterialTheme.typography.bodyMedium)
        Text("Servo 2: ${servo2Mode} (${servo2Angle} deg)", style = MaterialTheme.typography.bodyMedium)

        Divider(modifier = Modifier.padding(vertical = 10.dp))

        // Кнопки управления
        Button(onClick = { sendCommand("action_1_start") }) {
            Text("Action 1")
        }
        Button(onClick = { sendCommand("action_1_stop") }) {
            Text("Stop Motor 1")
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(onClick = { sendCommand("action_2_start") }) {
            Text("Action 2")
        }
        Button(onClick = { sendCommand("action_2_stop") }) {
            Text("Stop Motor 2")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = { sendCommand("stop_all") }) {
            Text("STOP ALL")
        }
    }
}

// Preview для Compose UI (необязательно, но полезно)
@Preview(showBackground = true)
@Composable
fun DeviceControlScreenPreview() {
    // Тут нужно использовать тему твоего проекта, чтобы превью выглядело корректно
    // Например, HandForPetTheme { DeviceControlScreenContent() }
    // Для простоты сейчас оставим без темы, но в реальном проекте лучше указать
    DeviceControlScreenContent()
}

data class Device(
    val uuid: String = "dummy-uuid-123",
    val name: String = "My Arduino",
    val serial_port: String = "COM3",
    val baud_rate: Int = 9600
)

//@Composable
//fun DeviceListScreen(
//    devices: List<Device>, // Список устройств, полученный после логина
//    onDeviceSelected: (String) -> Unit, // Callback для передачи UUID выбранного устройства
//    modifier: Modifier = Modifier
//) {
//    val context = LocalContext.current
//
//    // Для демонстрации, если список устройств пуст, показываем сообщение
//    if (devices.isEmpty()) {
//        Column(
//            modifier = modifier.fillMaxSize().padding(16.dp),
//            horizontalAlignment = Alignment.CenterHorizontally,
//            verticalArrangement = Arrangement.Center
//        ) {
//            Text("No devices found.", style = MaterialTheme.typography.bodyLarge)
//            Text("Please add a device in your profile.", style = MaterialTheme.typography.bodyMedium)
//            // Здесь может быть кнопка для перехода на экран добавления устройства
//        }
//    } else {
//        // Если устройства есть, отображаем их в виде списка
//        /*Column(
//            modifier = modifier.fillMaxSize().padding(16.dp),
//            horizontalAlignment = Alignment.CenterHorizontally,
//            verticalArrangement = Arrangement.spacedBy(10.dp)
//        ) {
//            item {
//                Text("Your Devices", style = MaterialTheme.typography.headlineMedium)
//                Spacer(modifier = Modifier.height(16.dp))
//                Divider()
//            }
//            items(devices) { device ->
//                // Каждый элемент списка - карточка устройства
//                Card(
//                    onClick = { onDeviceSelected(device.uuid) }, // При нажатии вызываем callback с UUID
//                    modifier = Modifier.fillMaxWidth()
//                ) {
//                    Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
//                        Text(text = device.name ?: "Unnamed Device", style = MaterialTheme.typography.titleMedium)
//                        Text(text = "UUID: ${device.uuid}", style = MaterialTheme.typography.bodySmall)
//                        Text(text = "Port: ${device.serial_port}, Baud: ${device.baud_rate}", style = MaterialTheme.typography.bodySmall)
//                    }
//                }
//            }
//        }*/
//    }
//}
//
//@Preview(showBackground = true)
//@Composable
//fun DeviceListScreenPreview() {
//    //HandForPetTheme {
//        // Пример списка устройств для превью
//        DeviceListScreen(
//            devices = listOf(
//                //Device(uuid = "abc-123", name = "Living Room Light", serial_port = "COM3", baud_rate = 9600),
//                //Device(uuid = "def-456", name = "Garage Door", serial_port = "COM4", baud_rate = 9600)
//            ),
//            onDeviceSelected = { } // Пустой callback для превью
//        )
//    //}
//}

@Composable
fun DeviceListScreen(
    devices: List<Device>, // Список устройств
    onDeviceSelected: (String) -> Unit, // Callback для выбора устройства
    onAddDeviceClick: () -> Unit, // Callback для перехода к добавлению устройства
    modifier: Modifier = Modifier
    //content: LazyListScope.() -> Unit
) {
    // Состояние для сообщений об ошибках (если будут)
    var screenError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        // verticalArrangement = Arrangement.spacedBy(10.dp) // Для списка это может быть лишним, лучше в LazyColumn
    ) {
        Text("Your Devices", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(16.dp))
        Divider()

        // --- Отображение списка устройств ---
        // LazyColumn - это эффективный способ отображения списков
        LazyColumn(
            modifier = Modifier.fillMaxSize().weight(1f).padding(top = 10.dp), // Даем колонке занять доступное место
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp) // Расстояние между элементами
        ) {
            // Отображаем сообщение, если список пуст
            if (devices.isEmpty()) {
                item { // item используется для одного элемента
                    Column(
                        modifier = Modifier.fillParentMaxSize(), // Занимает всё пространство LazyColumn
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("No devices found.", style = MaterialTheme.typography.bodyLarge)
                        Text("Please add a device.", style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(16.dp))
//                        Button(onClick = onAddDeviceClick) {
//                            Text("Add Device")
//                        }

                        // Кнопка для добавления нового устройства
                        Button(
                            onClick = { onAddDeviceClick() }, // Вызываем callback для перехода
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Add New Device")
                        }
                    }
                }
            } else {
                // Если устройства есть, отображаем их через items
                items(1) { device ->
                    // Каждый элемент - карточка устройства
                    Card(
                        onClick = { onDeviceSelected(devices[0].uuid) }, // При нажатии вызываем callback с UUID
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                            Text(text = devices[0].name ?: "Unnamed Device", style = MaterialTheme.typography.titleMedium)
                            Text(text = "UUID: ${devices[0].uuid}", style = MaterialTheme.typography.bodySmall)
                            Text(text = "Port: ${devices[0].serial_port}, Baud: ${devices[0].baud_rate}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                // Кнопка добавления устройства внизу списка
                item {
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = onAddDeviceClick,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add New Device")
                    }
                }
            }
        }

        // Отображение возможных ошибок на уровне экрана (если они есть)
        if (screenError != null) {
            Text(text = "Screen Error: $screenError", color = MaterialTheme.colorScheme.error)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DeviceListScreenPreview() {
    //HandForPetTheme {
        DeviceListScreen(
            devices = listOf(
                Device(uuid = "abc-123", name = "Living Room Light", serial_port = "COM3", baud_rate = 9600),
                Device(uuid = "def-456", name = "Garage Door", serial_port = "COM4", baud_rate = 9600)
            ),
            onDeviceSelected = { /* Dummy callback */ },
            onAddDeviceClick = { /* Dummy callback */ }
        )
    //}
}

@Preview(showBackground = true)
@Composable
fun DeviceListScreenEmptyPreview() {
    //HandForPetTheme {
        DeviceListScreen(
            devices = emptyList(), // Пустой список для превью
            onDeviceSelected = { /* Dummy callback */ },
            onAddDeviceClick = { /* Dummy callback */ }
        )
    //}
}

data class DeviceToAdd(
    val device_uuid: String,
    val name: String?,
    val serial_port: String,
    val baud_rate: Int
)

@Composable
fun AddDeviceScreen(
    onDeviceAdded: () -> Unit, // Callback после успешного добавления
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var deviceUuid by remember { mutableStateOf("") }
    var deviceName by remember { mutableStateOf("") }
    var serialPort by remember { mutableStateOf("") }
    var baudRate by remember { mutableStateOf("") } // Получаем как строку, будем парсить
    var addDeviceError by remember { mutableStateOf<String?>(null) }
    var isAddingDevice by remember { mutableStateOf(false) }

    val attemptAddDevice: () -> Unit = {
        if (deviceUuid.isBlank() || serialPort.isBlank() || baudRate.isBlank()) {
            addDeviceError = "UUID, Port, and Baud Rate are required"
            //return@attemptAddDevice
        }
        val baudRateInt = baudRate.toIntOrNull()
        if (baudRateInt == null) {
            addDeviceError = "Baud Rate must be a number"
            //return@attemptAddDevice
        }

        addDeviceError = null
        isAddingDevice = true
        Log.d("AddDeviceScreen", "Attempting to add device: $deviceUuid")

        // --- Имитация сетевого запроса для добавления устройства ---
        // Замени на реальный Retrofit вызов:
        // RetrofitClient.instance.addDevice(DeviceToAdd(deviceUuid, deviceName, serialPort, baudRateInt)).enqueue(...)

        val dummyResponse = mapOf("message" to "Device added successfully")

        Toast.makeText(context, "Device added", Toast.LENGTH_SHORT).show()
        onDeviceAdded() // Переход на следующий экран (например, список устройств)
        isAddingDevice = false
        // --- Конец имитации ---
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Add New Device", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = deviceUuid,
            onValueChange = { deviceUuid = it },
            label = { Text("Device UUID (unique)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = deviceName,
            onValueChange = { deviceName = it },
            label = { Text("Device Name (optional)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = serialPort,
            onValueChange = { serialPort = it },
            label = { Text("Serial Port (e.g., COM6)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = baudRate,
            onValueChange = { baudRate = it },
            label = { Text("Baud Rate (e.g., 9600)") },
            modifier = Modifier.fillMaxWidth()
        )

        if (addDeviceError != null) {
            Text(text = addDeviceError!!, color = MaterialTheme.colorScheme.error)
        }
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { attemptAddDevice() },
            enabled = !isAddingDevice,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isAddingDevice) "Adding..." else "Add Device")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddDeviceScreenPreview() {
    //HandForPetTheme {
        AddDeviceScreen(onDeviceAdded = { /* Dummy callback */ })
    //}
}