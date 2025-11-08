package com.betanooblabs.diceroller

import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.betanooblabs.diceroller.ui.theme.DiceRollerTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DiceRollerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    DiceRollerApp(innerPadding)
                }
            }
        }
    }
}

@Composable
fun DiceRollerApp(innerPadding: PaddingValues) {
    DiceWithButtonAndImage(modifier = Modifier
        .fillMaxSize()
        .wrapContentSize(Alignment.Center)
        .padding(innerPadding)
    )
}

@Composable
fun DiceWithButtonAndImage(modifier: Modifier = Modifier) {
    var result by remember { mutableStateOf( (1..6).random() )}
    var isRolling by remember { mutableStateOf(false) }

    // Use Animatable for fine control
    val rotation = remember { Animatable(0f) }
    val scale = remember { Animatable(1f) }
    val offsetX = remember { Animatable(0f) }

    /*// Animated values
    val animatedRotation by animateFloatAsState(
        targetValue = rotation,
        animationSpec = tween(durationMillis = 800, easing = LinearEasing),
        label = "rotation"
    )

    val animatedScale by animateFloatAsState(
        targetValue = scale,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "scale"
    )

    val animatedOffsetX by animateDpAsState(
        targetValue = offsetX,
        animationSpec = tween(durationMillis = 80, easing = LinearEasing),
        label = "shake"
    )*/

    val context = LocalContext.current

    val imageResource = when(result) {
        1 -> R.drawable.dice_1
        2 -> R.drawable.dice_2
        3 -> R.drawable.dice_3
        4 -> R.drawable.dice_4
        5 -> R.drawable.dice_5
        else -> R.drawable.dice_6
    }

    // 🌀 Run animation logic when isRolling becomes true
    LaunchedEffect(isRolling) {
        if (isRolling) {
            val mediaPlayer = MediaPlayer.create(context, R.raw.dice_roll)
            mediaPlayer.start()

            val rollDuration = 1500L
            val faceChangeInterval = 100L
            val steps = (rollDuration / faceChangeInterval).toInt()

            repeat(steps) {
                result = (1..6).random()
                launch {
                    rotation.animateTo(rotation.value + 100f,
                        tween(faceChangeInterval.toInt(),
                            easing = LinearEasing)
                    )
                }

                launch {
                    // Bounce
                    scale.animateTo(1.2f, tween(50, easing = FastOutSlowInEasing))
                    scale.animateTo(1f, tween(50))
                }

                launch {
                    // Shake
                    offsetX.animateTo(Random.nextInt(-8, 8).toFloat(), tween(50, easing = LinearEasing))
                }

                delay(faceChangeInterval)
            }

            // Final face
            result = (1..6).random()
            // Instantly reset transforms (no backward motion)
            rotation.snapTo(0f)
            offsetX.snapTo(0f)
            scale.snapTo(1f)
            isRolling = false
            mediaPlayer.release()
        }
    }

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Image(painter = painterResource(imageResource),
            contentDescription = result.toString(),
            modifier = Modifier
                .offset(x = offsetX.value.dp)
                .size(250.dp)
                .graphicsLayer(
                    rotationZ = rotation.value,
                    scaleX = scale.value,
                    scaleY = scale.value
                )
        )

        Button(
            onClick = {
                if (!isRolling) {
                    isRolling = true
                }
            },
            enabled = !isRolling
        ) {
            Text(text = if (isRolling) "Rolling..." else "Roll", fontSize = 24.sp)
        }
    }
}