package com.letezz.hi

import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent { HiApp() }
    }
}


object Routes {
    const val HOME     = "home"
    const val NAME     = "name"
    const val SURNAME  = "surname"
    const val HI_MY    = "hi_my"
    const val NUMBER   = "number"
    const val WHATSAPP = "whatsapp"
    const val IG       = "ig"
    const val NOISY    = "noisy"
    const val SPLASH = "splash"
}

enum class AppTheme { MAIN, WHITE, NIGHT }

data class ThemeColors(
    val background: Color,
    val text: Color,
    val border: Color
)

fun getThemeColors(theme: AppTheme) = when (theme) {
    AppTheme.MAIN  -> ThemeColors(Color(0xFF666666), Color.White, Color.White)
    AppTheme.WHITE -> ThemeColors(Color.White, Color.Black, Color.Black)
    AppTheme.NIGHT -> ThemeColors(Color.Black, Color.White, Color.White)
}

@Composable
fun HiApp() {
    val navController = rememberNavController()
    var currentTheme by remember { mutableStateOf(AppTheme.MAIN) }
    val colors = getThemeColors(currentTheme)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colors.background
    ) {
        NavHost(navController = navController, startDestination = Routes.SPLASH) {
            composable(Routes.SPLASH)   { SplashScreen(navController) }
            composable(Routes.HOME)     { HomeScreen(navController, colors) }
            composable(Routes.NAME)     { DisplayScreen("Hi, my name is\nLe Tezz", navController, colors) }
            composable(Routes.SURNAME)  { DisplayScreen("Hi, my surname is\nKhan", navController, colors) }
            composable(Routes.HI_MY)    { HiMyScreen(navController, colors) }
            composable(Routes.NUMBER)   { DisplayScreen("Hi, my number is\n27777777777", navController, colors) }
            composable(Routes.WHATSAPP) { QrScreen("Hi, my WhatsApp is", "https://wa.me/27777777777", navController, colors) }
            composable(Routes.IG)       { QrScreen("Hi, my IG is", "https://www.instagram.com/username", navController, colors) }
            composable(Routes.NOISY)    { DisplayScreen("Hi, it's too noisy here,\ncan we go somewhere quieter?", navController, colors) }
        }

        // Paintbrush sits on top of all screens
        PaintbrushMenu(
            currentTheme = currentTheme,
            colors = colors,
            onThemeSelected = { currentTheme = it }
        )
    }
}

@Composable
fun HomeScreen(navController: NavController, colors: ThemeColors) {
    var displayedText by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        "Hi...".forEach { char ->
            displayedText += char
            delay(140L)
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = displayedText,
                color = colors.text,
                fontSize = 58.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(48.dp))
            HiButton("Name", colors = colors)                          { navController.navigate(Routes.NAME) }
            Spacer(modifier = Modifier.height(14.dp))
            HiButton("Surname", colors = colors)                       { navController.navigate(Routes.SURNAME) }
            Spacer(modifier = Modifier.height(14.dp))
            HiButton("Hi, my...", colors = colors)                     { navController.navigate(Routes.HI_MY) }
            Spacer(modifier = Modifier.height(14.dp))
            HiButton("Hi, it's too noisy here...", fontSize = 13, colors = colors) { navController.navigate(Routes.NOISY) }
        }
    }
}

@Composable
fun SplashScreen(navController: NavController) {
    var displayedText by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        "One sec...".forEach { char ->
            displayedText += char
            delay(140L)
        }
        delay(800L) // brief pause after typing finishes
        navController.navigate(Routes.HOME) {
            popUpTo(Routes.SPLASH) { inclusive = true }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = displayedText,
            color = Color.White,
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
fun HiMyScreen(navController: NavController, colors: ThemeColors) {
    var displayedText by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        "Hi, my...".forEach { char ->
            displayedText += char
            delay(90L)
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        BackButton(modifier = Modifier.align(Alignment.TopStart), colors = colors) {
            navController.popBackStack()
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = displayedText,
                color = colors.text,
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(32.dp))
            HiButton("number is...", colors = colors)   { navController.navigate(Routes.NUMBER) }
            Spacer(modifier = Modifier.height(14.dp))
            HiButton("WhatsApp is...", colors = colors) { navController.navigate(Routes.WHATSAPP) }
            Spacer(modifier = Modifier.height(14.dp))
            HiButton("IG is...", colors = colors)       { navController.navigate(Routes.IG) }
        }
    }
}

@Composable
fun DisplayScreen(text: String, navController: NavController, colors: ThemeColors) {
    var displayedText by remember { mutableStateOf("") }
    LaunchedEffect(text) {
        displayedText = ""
        text.forEach { char ->
            displayedText += char
            delay(42L)
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        BackButton(modifier = Modifier.align(Alignment.TopStart), colors = colors) {
            navController.popBackStack()
        }
        Text(
            text = displayedText,
            color = colors.text,
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun QrScreen(text: String, qrContent: String, navController: NavController, colors: ThemeColors) {
    var displayedText by remember { mutableStateOf("") }
    LaunchedEffect(text) {
        displayedText = ""
        text.forEach { char ->
            displayedText += char
            delay(42L)
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        BackButton(modifier = Modifier.align(Alignment.TopStart), colors = colors) {
            navController.popBackStack()
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = displayedText,
                color = colors.text,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
            QrCodeImage(content = qrContent, colors = colors)
        }
    }
}

@Composable
fun BackButton(modifier: Modifier = Modifier, colors: ThemeColors, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .padding(top = 48.dp, start = 16.dp)
            .border(1.dp, colors.border.copy(alpha = 0.6f), RectangleShape)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(text = "back", color = colors.text, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
    }
}

@Composable
fun HiButton(label: String, fontSize: Int = 15, colors: ThemeColors, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(300.dp)
            .border(1.dp, colors.border.copy(alpha = 0.75f), RectangleShape)
            .clickable { onClick() }
            .padding(vertical = 15.dp, horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = colors.text,
            fontSize = fontSize.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
fun QrCodeImage(content: String, colors: ThemeColors, modifier: Modifier = Modifier) {
    val qrColor = if (colors.background == Color.White) AndroidColor.BLACK else AndroidColor.WHITE
    val bitmap = remember(content, qrColor) {
        val writer = MultiFormatWriter()
        val bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, 512, 512)
        val width = bitMatrix.width
        val height = bitMatrix.height
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        for (x in 0 until width) {
            for (y in 0 until height) {
                bmp.setPixel(x, y, if (bitMatrix[x, y]) qrColor else AndroidColor.TRANSPARENT)
            }
        }
        bmp.asImageBitmap()
    }
    Image(
        bitmap = bitmap,
        contentDescription = "QR Code",
        modifier = modifier.size(220.dp)
    )
}

@Composable
fun PaintbrushMenu(
    currentTheme: AppTheme,
    colors: ThemeColors,
    onThemeSelected: (AppTheme) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val endPadding = if (isLandscape) 120.dp else 16.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 48.dp, end = endPadding),
        contentAlignment = Alignment.TopEnd
    ) {
        Column(horizontalAlignment = Alignment.End) {
            IconButton(onClick = { expanded = !expanded }) {
                Icon(
                    imageVector = Icons.Outlined.Palette,
                    contentDescription = "Theme",
                    tint = colors.text
                )
            }
            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                listOf(
                    AppTheme.MAIN  to "Main",
                    AppTheme.WHITE to "White",
                    AppTheme.NIGHT to "Night"
                ).forEach { (theme, label) ->
                    Box(
                        modifier = Modifier
                            .border(1.dp, colors.border.copy(alpha = 0.75f), RectangleShape)
                            .clickable {
                                onThemeSelected(theme)
                                expanded = false
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = label,
                            color = colors.text,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}
