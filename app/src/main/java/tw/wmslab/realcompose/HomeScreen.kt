package tw.wmslab.realcompose

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Handler
import android.provider.Settings
import android.util.Log
import android.widget.Button
import android.widget.Switch
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat.startActivity
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.launch
import tw.wmslab.realcompose.Constants.GeminiAPIKey
import tw.wmslab.realcompose.Constants.internetNotAvailableStr
import kotlin.concurrent.thread
import kotlin.system.exitProcess

//import okhttp3.OkHttpClient


@Composable
fun HomeScreen() {
    val context = LocalContext.current
    Haptic(context)
    var screen by remember { mutableStateOf("home") }
    var Temp by remember { mutableStateOf("0") }
    var Humidity by remember { mutableStateOf("") }
    var updatedTime by remember { mutableStateOf("null") }
    val recommendationLoading by remember { mutableStateOf("AI 建議產生中...")}
    val weatherStringLoading by remember { mutableStateOf("正在查詢天氣狀態...")}
    var reccomendationText by remember { mutableStateOf("點一下上方產生建議")}
    var weatherString by remember { mutableStateOf(weatherStringLoading)}
    val coroutineScope = rememberCoroutineScope()
    val ThingSpeakThread= Thread {
        updatedTime = "loading"
        try {
            var (field1Value, updatedAt) = getField1Value()
            var (field2Value, updatedAt2) = getField2Value()
            Temp = field1Value!!
            Humidity = field2Value!!
            updatedTime = updatedAt!!
            if(weatherString==weatherStringLoading) {
                weatherString = getWeather(context)
            }
        }catch (e:Exception){
            updatedTime = "null"
        }
    }
    LaunchedEffect(Unit) {
        ThingSpeakThread.start()
    }

    when (screen) {
        "home" -> {
            BackHandler {
                showDefaultDialog(
                    context = context,                        // 傳入當前的 Context
                    title = "IntelliEnv",                     // 對話框的標題
                    message = "你真的要離開嗎",        // 對話框的訊息
                    negativeButtonText = "結束",           // Positive 按鈕文字
                    positiveButtonText = "留下",           // Negative 按鈕文字
                    onPositiveClick = {                    // Positive 按鈕的行為

                    },
                    onNegativeClick = {                    // Negative 按鈕的行為
                        System.exit(0)
                    }
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // 大標題
                Text(
                    text = "歡迎使用",
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    ),
                )
                Box(modifier = Modifier.height(8.dp))
                Text(
                    text = "IntelliEnv",
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold
                    ),
                )
                Box(modifier = Modifier.height(8.dp))
                Text(
                    text = "AIoT 智慧環境監控系統",
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 20.sp,
                    ),
                )


                Box(modifier = Modifier.height(LocalConfiguration.current.screenHeightDp.dp * 0.15f))

                Button(
                    onClick = {
                        Haptic(context)
                        Intent(context, BluetoothActivity::class.java).also {
                            startActivity(context, it, null)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFEB3B), // 藍色背景
                        contentColor = Color.Black // 白色文字
                    ),
                    modifier = Modifier.width(LocalConfiguration.current.screenWidthDp.dp * 0.5f),
                    enabled = true
                ) {
                    Text(
                        "透過藍牙連線",
                        style = TextStyle(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        Haptic(context)
                        screen = "history"
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFd9d9d9), // 藍色背景
                        contentColor = Color.Black // 白色文字
                    ),
                    modifier = Modifier.width(LocalConfiguration.current.screenWidthDp.dp * 0.5f),
                    enabled = true
                ) {
                    Text(
                        "透過網路查看",
                        style = TextStyle(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }

        "history" -> {
            Log.d("Temp,Humidity", Temp+","+Humidity)
            BackHandler {
                screen = "home"
            }
            if(updatedTime=="loading"){
                Column(
                    modifier = Modifier
                        .height(LocalConfiguration.current.screenHeightDp.dp)
                        .fillMaxWidth()
                        .background(Color.Black),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) { CircularProgressIndicator(color = Color(0xFFFFEB3B)) }
            }else{
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier
                                .padding(20.dp)
                        ) {
//                Box(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "IntelliEnv",
                                    style = TextStyle(
                                        color = Color.White,
                                        fontSize = 30.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                )


                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "環境狀態",
                                    style = TextStyle(
                                        color = Color.White,
                                        fontSize = 20.sp,
                                    ),
                                )
                            }
                            // Temp 數值顯示
                            if (updatedTime == "null") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(30.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "無法取得資料",
                                        color = Color.White,
                                        style = TextStyle(
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(text = "重試 →",
                                        style = TextStyle(
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color(0xFFFFEB3B),
                                        modifier = Modifier
                                            .clickable {
                                                Haptic(context)
                                                ThingSpeakThread.start()
                                            }
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(30.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "檢查網際網路連線",
                                        color = Color.White,
                                        style = TextStyle(
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(text = "設定 →",
                                        style = TextStyle(
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color(0xFFFFEB3B),
                                        modifier = Modifier
                                            .clickable {
                                                Haptic(context)
                                                Toast.makeText(context, "輕觸返回或使用手勢即可回到IntelliEnv App", Toast.LENGTH_LONG).show()
                                                context.startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS))
                                            }
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(30.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "🌡️ 環境溫度",
                                        color = Color.White,
                                        style = TextStyle(
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                    )
                                    Text(
                                        text = Temp + "°C",
                                        modifier = Modifier.width(75.dp),
                                        textAlign = TextAlign.End,
                                        color = Color(0xFFFFEB3B),
                                        style = TextStyle(
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                // 濕度 數值顯示
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(30.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "💧 環境濕度",
                                        color = Color.White,
                                        style = TextStyle(
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = Humidity + "%",
                                        modifier = Modifier.width(75.dp),
                                        maxLines = 1,
                                        textAlign = TextAlign.End,
                                        color = Color(0xFFFFEB3B),
                                        style = TextStyle(
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(30.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "🔄 $updatedTime",
                                        color = Color.White,
                                        style = TextStyle(
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(text = "更新 →",
                                        style = TextStyle(
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color(0xFFFFEB3B),
                                        modifier = Modifier
                                            .clickable {
                                                Haptic(context)
                                                ThingSpeakThread.start()
                                            }
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(30.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "📈 歷史溫度數據統計",
                                        color = Color.White,
                                        style = TextStyle(
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )

                                    Text(text = "查看 →",
                                        style = TextStyle(
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color(0xFFFFEB3B),
                                        modifier = Modifier
                                            .clickable {
                                                Haptic(context)
                                                Toast.makeText(
                                                    context,
                                                    "輕觸返回或使用手勢即可回到IntelliEnv App",
                                                    Toast.LENGTH_LONG
                                                ).show()
                                                context.startActivity(
                                                    Intent(
                                                        Intent.ACTION_VIEW,
                                                        Uri.parse("https://thingspeak.mathworks.com/channels/2795611/charts/1?average=720&bgcolor=%23ffffff&color=%23d62020&dynamic=true&results=100000000000000000000000000&title=%E6%BA%AB%E5%BA%A6%E4%B8%AD%E4%BD%8D%E6%95%B8&type=line&xaxis=%E6%99%82%E9%96%93")
                                                    )
                                                )
                                            }
                                    )

                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(30.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "📈 歷史濕度數據統計",
                                        color = Color.White,
                                        style = TextStyle(
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(text = "查看 →",
                                        style = TextStyle(
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color(0xFFFFEB3B),
                                        modifier = Modifier
                                            .clickable {
                                                Haptic(context)
                                                Toast.makeText(
                                                    context,
                                                    "輕觸返回或使用手勢即可回到IntelliEnv App",
                                                    Toast.LENGTH_LONG
                                                ).show()
                                                context.startActivity(
                                                    Intent(
                                                        Intent.ACTION_VIEW,
                                                        Uri.parse("https://thingspeak.mathworks.com/channels/2795611/charts/2?bgcolor=%23ffffff&color=%23d62020&dynamic=true&median=720&results=1000000000000000000000000&title=%E6%BF%95%E5%BA%A6%E4%B8%AD%E4%BD%8D%E6%95%B8&type=line&xaxis=%E6%99%82%E9%96%93")
                                                    )
                                                )
                                            }
                                    )
                                }
// AI 建議區
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(420.dp)
                                        .background(
                                            color = Color(0xFF363636),
                                            shape = RoundedCornerShape(16.dp) // 設定圓角半徑
                                        )
                                        .padding(16.dp)
                                ) {
                                    if (reccomendationText == recommendationLoading || weatherString == weatherStringLoading) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize(),
                                            verticalArrangement = Arrangement.Center,
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) { CircularProgressIndicator(color = Color.White) }
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Button(
                                                onClick = {
                                                    Haptic(context)
                                                    if(weatherString == internetNotAvailableStr || weatherString == weatherStringLoading){
                                                            reccomendationText = "需要天氣資料才能使用AI建議"
                                                        }
                                                    if (updatedTime != "loading" || updatedTime != "null") {
                                                        reccomendationText = recommendationLoading
                                                        coroutineScope.launch {
                                                            reccomendationText =
                                                                generateRecommendation(
                                                                    Temp,
                                                                    weatherString,
                                                                    Humidity,
                                                                    context
                                                                )
                                                        }
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = Color(0xFFFFEB3B), // 背景
                                                    contentColor = Color.Black // 文字
                                                ),
                                                modifier = Modifier
                                                    .width(200.dp)
                                                    .height(50.dp)
                                            ) {
                                                if (updatedTime == "loading" || updatedTime == "null") {
                                                    Text(
                                                        text = "需要天氣資料\n才能使用AI建議",
                                                        style = TextStyle(
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color.Black
                                                        )
                                                    )
                                                } else {
                                                    Text(
                                                        text = "💡 產生 AI 建議 💡",
                                                        style = TextStyle(
                                                            fontSize = 20.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color.Black
                                                        )
                                                    )
                                                }
                                            }
                                            Box(modifier = Modifier.width(10.dp))
                                            Button(
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = Color(0xFFd9d9d9), // 背景
                                                    contentColor = Color.Black // 文字
                                                ),
                                                modifier = Modifier.height(50.dp),
                                                onClick = {
                                                    Haptic(context)
                                                    weatherString = weatherStringLoading
                                                    Thread {
                                                        weatherString = getWeather(context)
//                                        reccomendationText.value = weatherString.value
//                                        reccomendationText.value = getWeather(context)
                                                    }.start()
                                                    Toast.makeText(
                                                        context,
                                                        "更新天氣",
                                                        Toast.LENGTH_SHORT
                                                    )
                                                        .show()
                                                }) {
                                                Text(
                                                    text = "🔄️ 天氣 🔄️",
                                                    style = TextStyle(
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.ExtraBold
                                                    )
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .verticalScroll(rememberScrollState()),
                                        ) {
                                            Text(
                                                text = "[天氣狀態]\n" + weatherString + "\n\n[AI的建議]\n" + reccomendationText + "\n\n[備註]\nAI有時可能會出錯，請確認重要資訊\n透過網路傳輸的資料，更新頻率較慢",
                                                color = Color.White,
                                                style = TextStyle(
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                            )
                                        }

                                    }
                                }
                            }

                        }
//                // 中斷連線按鈕
//                Row(
//                    modifier = Modifier
//                        .fillMaxWidth(),
//                    horizontalArrangement = Arrangement.Center,
//                ) {
//                    Box(modifier = Modifier.width(16.dp))
//                    Button(
//                        onClick = {
//                            Haptic(context)
//                            disconnectFromDevice()
//                            Toast.makeText(context, "連線已中斷", Toast.LENGTH_SHORT).show()
//                        },
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .weight(1f),
//                        colors = ButtonDefaults.buttonColors(
//                            containerColor = Color(0xFFFFEB3B), // 藍色背景
//                            contentColor = Color.Black // 白色文字
//                        ),
//                    ) {
//                        Text(text = "中斷連線", style = TextStyle(fontWeight = FontWeight.Bold))
//                    }
//                    Box(modifier = Modifier.width(16.dp))
//                }
//            }

                        ////////////////////////////////
//            Column(
//                modifier = Modifier
//                    .fillMaxSize()
//                    .background(Color.Black)
//                    .padding(16.dp),
//                horizontalAlignment = Alignment.CenterHorizontally,
//                verticalArrangement = Arrangement.Center
//            ) {
//                Column(
//                    verticalArrangement = Arrangement.spacedBy(16.dp),
//                    modifier = Modifier
//                        .padding(20.dp)
//                ) {
////                Box(modifier = Modifier.height(4.dp))
//                    Row(
//                        modifier = Modifier.fillMaxWidth(),
//                        horizontalArrangement = Arrangement.Center,
//                        verticalAlignment = Alignment.CenterVertically
//                    ) {
//                        Text(
//                            text = "IntelliEnv",
//                            style = TextStyle(
//                                color = Color.White,
//                                fontSize = 30.sp,
//                                fontWeight = FontWeight.Bold
//                            ),
//                        )
//
//
//                    }
//                    Row(
//                        modifier = Modifier.fillMaxWidth(),
//                        horizontalArrangement = Arrangement.Center,
//                        verticalAlignment = Alignment.CenterVertically
//                    ) {
//                        Text(
//                            text = "歷史統計數據",
//                            style = TextStyle(
//                                color = Color.White,
//                                fontSize = 20.sp,
//                            ),
//                        )
//                    }
//                    Box(modifier = Modifier.height(40.dp))
//
//                    Row(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .height(30.dp),
//                        horizontalArrangement = Arrangement.SpaceBetween,
//                        verticalAlignment = Alignment.CenterVertically
//                    ) {
//                        Text(
//                            text = "📈 歷史溫度數據統計",
//                            color = Color.White,
//                            style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold)
//                        )
//
//                        Text(text = "查看 →",
//                            style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold),
//                            color = Color(0xFFFFEB3B),
//                            modifier = Modifier
//                                .clickable {
//                                    Haptic(context)
//                                    Toast.makeText(
//                                        context,
//                                        "輕觸返回或使用手勢即可回到IntelliEnv App",
//                                        Toast.LENGTH_LONG
//                                    ).show()
//                                    context.startActivity(
//                                        Intent(
//                                            Intent.ACTION_VIEW,
//                                            Uri.parse("https://thingspeak.mathworks.com/channels/2795611/charts/1?average=720&bgcolor=%23ffffff&color=%23d62020&dynamic=true&results=100000000000000000000000000&title=%E6%BA%AB%E5%BA%A6%E4%B8%AD%E4%BD%8D%E6%95%B8&type=line&xaxis=%E6%99%82%E9%96%93")
//                                        )
//                                    )
//                                }
//                        )
//
//                    }
//                    Box(modifier = Modifier.height(4.dp))
//                    Row(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .height(30.dp),
//                        horizontalArrangement = Arrangement.SpaceBetween,
//                        verticalAlignment = Alignment.CenterVertically
//                    ) {
//                        Text(
//                            text = "📈 歷史濕度數據統計",
//                            color = Color.White,
//                            style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold)
//                        )
//                        Text(text = "查看 →",
//                            style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold),
//                            color = Color(0xFFFFEB3B),
//                            modifier = Modifier
//                                .clickable {
//                                    Haptic(context)
//                                    Toast.makeText(
//                                        context,
//                                        "輕觸返回或使用手勢即可回到IntelliEnv App",
//                                        Toast.LENGTH_LONG
//                                    ).show()
//                                    context.startActivity(
//                                        Intent(
//                                            Intent.ACTION_VIEW,
//                                            Uri.parse("https://thingspeak.mathworks.com/channels/2795611/charts/2?bgcolor=%23ffffff&color=%23d62020&dynamic=true&median=720&results=1000000000000000000000000&title=%E6%BF%95%E5%BA%A6%E4%B8%AD%E4%BD%8D%E6%95%B8&type=line&xaxis=%E6%99%82%E9%96%93")
//                                        )
//                                    )
//                                }
//                        )
//                    }
//                }
//                Box(modifier = Modifier.height(40.dp))
                        //按鈕
                        Row(
                            modifier = Modifier
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Box(modifier = Modifier.width(16.dp))
                            Button(
                                onClick = {
                                    Haptic(context)
                                    screen = "home"
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFFFEB3B), // 藍色背景
                                    contentColor = Color.Black // 白色文字
                                ),
                            ) {
                                Text(text = "返回", style = TextStyle(fontWeight = FontWeight.Bold))
                            }
                            Box(modifier = Modifier.width(16.dp))
                        }
//            }
                    }
                }
        }
    }
}

// 這是你的 suspend 函式
suspend fun generateRecommendation(Temp:String,weatherString:String,Humidity:String,context: Context): String {
    try {
        val generativeModel = GenerativeModel(
            modelName = "gemini-1.5-flash",
            apiKey = GeminiAPIKey
        )
        val prompt =
            "目前環境溫度是${Temp}，環境濕度是${Humidity}，體感溫度怎麼樣?而外面的天氣狀態是${weatherString}，請問有什麼建議? 200個字繁體中文回答我"
        val response = generativeModel.generateContent(prompt)
        Log.d("Gemini", response.text.toString())
        Haptic(context)
        return response.text.toString()
    } catch (e: Exception) {
        return internetNotAvailableStr
    }
}