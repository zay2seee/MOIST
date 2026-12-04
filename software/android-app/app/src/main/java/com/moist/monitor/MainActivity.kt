// TEST PULL

package com.moist.monitor

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState

private val Background = Color(0xFF0B1420)
private val CardColor = Color(0xFF172638)
private val Accent = Color(0xFF38BDF8)
private val PrimaryText = Color(0xFFF1F5F9)
private val SecondaryText = Color(0xFF94A3B8)
private val OnlineColor = Color(0xFF4ADE80)
private val OfflineColor = Color(0xFFF87171)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Background,
                    surface = CardColor,
                    primary = Accent
                )
            ) {
                MoistApp()
            }
        }
    }
}

enum class MoistScreen(val label: String) {
    DASHBOARD("Home"),
    ANALYTICS("Analytics"),
    ALERTS("Alerts"),
    DEVICE("Device")
}


@Composable
fun DatabaseTestButton() {

    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()

    var result by remember {
        mutableStateOf("Database test not run")
    }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "Local Database Test",
            style = MaterialTheme.typography.titleMedium
        )

        Button(
            onClick = {
                scope.launch {
                    try {
                        DatabaseTest.insertTestReading(context)

                        val readings =
                            DatabaseTest.retrieveTestReadings(context)

                        result = "Success! ${readings.size} reading(s) stored."
                    } catch (e: Exception) {
                        result = "Database error: ${e.message}"
                    }
                }
            }
        ) {
            Text("Test Database")
        }

        Text(text = result)
    }
}


@Composable
fun MoistApp() {

    var selectedScreen by remember {
        mutableStateOf(MoistScreen.DASHBOARD)
    }

    // The device is initially unreachable.
    var deviceConnected by remember {
        mutableStateOf(false)
    }

    Scaffold(
        containerColor = Background,
        bottomBar = {
            NavigationBar(
                containerColor = CardColor,
                contentColor = SecondaryText
            ) {
                val screens = listOf(
                    MoistScreen.DASHBOARD,
                    MoistScreen.ANALYTICS,
                    MoistScreen.ALERTS,
                    MoistScreen.DEVICE
                )

                val icons = listOf(
                    Icons.Default.Home,
                    Icons.Default.ShowChart,
                    Icons.Default.Notifications,
                    Icons.Default.Devices
                )

                screens.forEachIndexed { index, screen ->
                    NavigationBarItem(
                        selected = selectedScreen == screen,
                        onClick = { selectedScreen = screen },
                        icon = {
                            Icon(
                                imageVector = icons[index],
                                contentDescription = screen.label
                            )
                        },
                        label = { Text(screen.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Accent,
                            selectedTextColor = Accent,
                            indicatorColor = Background,
                            unselectedIconColor = SecondaryText,
                            unselectedTextColor = SecondaryText
                        )
                    )
                }
            }
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            when (selectedScreen) {

                MoistScreen.DASHBOARD -> {
                    if (deviceConnected) {
                        MoistDashboard()
                    } else {
                        DeviceUnreachable()
                    }
                }

                MoistScreen.ANALYTICS -> {
                    SecondaryScreen(
                        "Analytics",
                        "Historical water-quality measurements will appear here."
                    )
                }

                MoistScreen.ALERTS -> {
                    SecondaryScreen(
                        "Alerts",
                        "Water-quality alerts and notifications will appear here."
                    )
                }

                MoistScreen.DEVICE -> {
                    DeviceScreen(deviceConnected)
                }
            }
        }
    }
}


@Composable
fun DeviceUnreachable() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(22.dp)
    ) {

        // Brand header
        Text(
            "MOIST",
            color = Accent,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "WATER QUALITY MONITORING",
            color = SecondaryText,
            fontSize = 10.sp,
            letterSpacing = 2.sp
        )

        Spacer(Modifier.height(32.dp))

        // Device status panel
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF243B55),
                            Color(0xFF141E30)
                        )
                    ),
                    RoundedCornerShape(22.dp)
                )
                .padding(22.dp)
        ) {

            Column {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.WifiOff,
                        contentDescription = null,
                        tint = OfflineColor,
                        modifier = Modifier.size(22.dp)
                    )

                    Spacer(Modifier.width(10.dp))

                    Text(
                        "DEVICE OFFLINE",
                        color = OfflineColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(Modifier.height(24.dp))

                Text(
                    "Device\nunreachable",
                    color = PrimaryText,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 34.sp
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    "We couldn't establish a connection " +
                            "with your Raspberry Pi.",
                    color = SecondaryText,
                    fontSize = 14.sp,
                    lineHeight = 21.sp
                )

                Spacer(Modifier.height(24.dp))

                HorizontalDivider(
                    color = Color.White.copy(alpha = 0.12f)
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    "CONNECTION STATUS",
                    color = SecondaryText,
                    fontSize = 10.sp,
                    letterSpacing = 1.5.sp
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    "Waiting for device connection",
                    color = PrimaryText,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            "DEVICE INFORMATION",
            color = SecondaryText,
            fontSize = 11.sp,
            letterSpacing = 1.5.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        InfoCard(
            "Device",
            "MOIST Raspberry Pi",
            "Not reachable"
        )

        Spacer(Modifier.height(12.dp))

        InfoCard(
            "Network",
            "Wi-Fi / Internet",
            "Connection unverified"
        )

        Spacer(Modifier.height(28.dp))

        Text(
            "Make sure your MOIST device is powered on " +
                    "and connected to the internet.",
            color = SecondaryText,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun InfoCard(
    title: String,
    description: String,
    status: String
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                CardColor,
                RoundedCornerShape(16.dp)
            )
            .padding(18.dp)
    ) {

        Text(
            title,
            color = SecondaryText,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(6.dp))

        Text(
            description,
            color = PrimaryText,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(Modifier.height(6.dp))

        Text(
            status,
            color = OfflineColor,
            fontSize = 11.sp
        )
    }
}

@Composable
fun MoistDashboard() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(22.dp)
    ) {

        // Header
        Text(
            "MOIST",
            color = Accent,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Water Quality Monitoring",
            color = SecondaryText,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(26.dp))

        // Online status
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardColor, RoundedCornerShape(16.dp))
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                Icons.Default.Circle,
                contentDescription = null,
                tint = OnlineColor,
                modifier = Modifier.size(12.dp)
            )

            Spacer(Modifier.width(12.dp))

            Column {
                Text(
                    "DEVICE ONLINE",
                    color = OnlineColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "MOIST Raspberry Pi",
                    color = SecondaryText,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(Modifier.height(28.dp))

        Text(
            "Water Quality",
            color = PrimaryText,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Live sensor measurements",
            color = SecondaryText,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(18.dp))

        // Sensor cards
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SensorCard(
                    "Temperature",
                    "--",
                    "°C",
                    Modifier.weight(1f)
                )

                SensorCard(
                    "pH Level",
                    "--",
                    "pH",
                    Modifier.weight(1f)
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SensorCard(
                    "Turbidity",
                    "--",
                    "NTU",
                    Modifier.weight(1f)
                )

                SensorCard(
                    "Salinity",
                    "--",
                    "ppt",
                    Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // Reading information
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardColor, RoundedCornerShape(16.dp))
                .padding(18.dp)
        ) {

            Text(
                "LAST UPDATED",
                color = SecondaryText,
                fontSize = 10.sp,
                letterSpacing = 1.5.sp
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "Awaiting first sensor reading",
                color = PrimaryText,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun SensorCard(
    title: String,
    value: String,
    unit: String,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF1D3045),
                        CardColor
                    )
                ),
                RoundedCornerShape(18.dp)
            )
            .padding(18.dp)
    ) {

        Text(
            title,
            color = SecondaryText,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(18.dp))

        Row(
            verticalAlignment = Alignment.Bottom
        ) {

            Text(
                value,
                color = PrimaryText,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.width(5.dp))

            Text(
                unit,
                color = Accent,
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(12.dp))

        Text(
            "Awaiting data",
            color = SecondaryText,
            fontSize = 10.sp
        )
    }
}

@Composable
fun SecondaryScreen(
    title: String,
    description: String
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            title,
            color = PrimaryText,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        Text(
            description,
            color = SecondaryText,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun DeviceScreen(connected: Boolean) {
    DatabaseTestButton()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            "Device Management",
            color = PrimaryText,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(24.dp))

        Text(
            "MOIST Raspberry Pi",
            color = PrimaryText,
            fontSize = 18.sp
        )

        Spacer(Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {

            Icon(
                Icons.Default.Circle,
                contentDescription = null,
                tint = if (connected) OnlineColor else OfflineColor,
                modifier = Modifier.size(12.dp)
            )

            Spacer(Modifier.width(10.dp))

            Text(
                if (connected) "Connected" else "Device unreachable",
                color = if (connected) OnlineColor else OfflineColor
            )
        }

        Spacer(Modifier.height(16.dp))

        Text(
            "Connection method: Wi-Fi / Internet",
            color = SecondaryText
        )

        Text(
            "Protocol: MQTT (planned)",
            color = SecondaryText
        )
    }
}
