package com.example.shortcuttest

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.lifecycle.lifecycleScope
import com.example.shortcuttest.ui.theme.ShortcutTestTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds
import androidx.core.net.toUri

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch {
            val bitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            canvas.drawColor(Color.RED)

            while (true) {
                // Try removing known existing shortcuts
                val shortcuts = ShortcutManagerCompat.getDynamicShortcuts(this@MainActivity)
                println("Manually deleting and disabling existing dynamic shortcuts: ${shortcuts.count()}")
                val shortcutIds = shortcuts.map { it.id }
                ShortcutManagerCompat.removeDynamicShortcuts(this@MainActivity, shortcutIds)
                ShortcutManagerCompat.disableShortcuts(this@MainActivity, shortcutIds, "Disabled")

                val shortcutsAfterRemoval = ShortcutManagerCompat.getDynamicShortcuts(this@MainActivity)
                println("Dynamic shortcuts after manual removal: ${shortcutsAfterRemoval.count()}")

                // Try removing all shortcuts
                ShortcutManagerCompat.removeAllDynamicShortcuts(this@MainActivity)
                println("Removed all dynamic shortcuts (trying again, just in case)")

                delay(5.seconds)
                for (i in 0 until 20) {
                    val shortcut = ShortcutInfoCompat.Builder(this@MainActivity, "shortcut_$i")
                        .setIntent(Intent(Intent.ACTION_VIEW).also { it.data = "https://google.com".toUri() })
                        .setIcon(IconCompat.createWithBitmap(bitmap))
                        .setLongLived(true)
                        .setShortLabel("Shortcut_$i")
                        .build()
                    ShortcutManagerCompat.pushDynamicShortcut(this@MainActivity, shortcut)
                }
                println("Added 20 shortcuts")
                println("Free space: ${Environment.getDataDirectory().freeSpace / 1_000_000f} MB")
            }
        }

        setContent {
            ShortcutTestTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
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
    ShortcutTestTheme {
        Greeting("Android")
    }
}