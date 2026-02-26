package tw.wmslab.realcompose

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothSocket
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import java.io.IOException
import java.io.InputStream
import java.util.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.launch
import tw.wmslab.realcompose.Constants.GeminiAPIKey
import tw.wmslab.realcompose.Constants.deviceAddress
import tw.wmslab.realcompose.Constants.internetNotAvailableStr
import kotlin.system.exitProcess


class BluetoothActivity : ComponentActivity() {
    var socket: BluetoothSocket? = null
    var inputStream: InputStream? = null
    val recommendationLoading = "AI 建議產生中..."
    val weatherStringLoading = "正在查詢天氣狀態..."
    var reccomendationText = mutableStateOf("點一下上方產生建議")
    var weatherString = mutableStateOf(weatherStringLoading)
    val uuid = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    var isListening = false
    var connectThread: Thread? = null
    var listenThread: Thread? = null
    var Temp = mutableStateOf("0")
    var Humidity = mutableStateOf("")


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        actionBar!!.hide()
        window.navigationBarColor = Color.Black.toArgb()
        window.statusBarColor = Color.Black.toArgb()
//        window.navigationBarColor = Color(0xFFFFEB3B).toArgb()
        connectToBluetoothDevice()

        setContent {
            NotConnectedScreen()
        }
    }

//    @SuppressLint("MissingSuperCall")
//    override fun onBackPressed() {
//
//    }

    @Composable
    fun NotConnectedScreen() {
        BackHandler {
//            disconnectFromDevice()
//            exitProcess(0)
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) { CircularProgressIndicator(color = Color(0xFFFFEB3B)) }
    }

    @Composable
    fun BluetoothScreen() {
        BackHandler {
            showDefaultDialog(
                context = this,                        // 傳入當前的 Context
                title = "IntelliEnv",                     // 對話框的標題
                message = "確定要中斷連線嗎?",        // 對話框的訊息
                positiveButtonText = "算了",           // Positive 按鈕文字
                onPositiveClick = {

                },
                negativeButtonText = "中斷連線",           // Negative 按鈕文字
                onNegativeClick = {
                    // Do nothing
                 disconnectFromDevice()
                }
            )
        }
        val coroutineScope = rememberCoroutineScope()
        val context = LocalContext.current
        LaunchedEffect(Unit) {
            Thread {
                weatherString.value = getWeather(context)
//                                        reccomendationText.value = weatherString.value
//                                        reccomendationText.value = getWeather(context)
            }.start()
        }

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
                        text = "目前環境狀態",
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 20.sp,
                        ),
                    )
                }
                // Temp 數值顯示
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🌡️ 目前環境溫度",
                        color = Color.White,
                        style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold),
                    )
                    Text(
                        text = Temp.value + "°C",
                        modifier = Modifier.width(75.dp),
                        textAlign = TextAlign.End,
                        color = Color(0xFFFFEB3B),
                        style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold)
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
                        text = "💧 目前環境濕度",
                        color = Color.White,
                        style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = Humidity.value + "%",
                        modifier = Modifier.width(75.dp),
                        maxLines = 1,
                        textAlign = TextAlign.End,
                        color = Color(0xFFFFEB3B),
                        style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold)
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
                        style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    )

                        Text(text="查看 →",
                            style = TextStyle(fontSize=20.sp,fontWeight = FontWeight.Bold), color = Color(0xFFFFEB3B),
                            modifier = Modifier
                                .clickable {
                                    Haptic(context)
                                    Toast.makeText(context, "輕觸返回或使用手勢即可回到IntelliEnv App", Toast.LENGTH_LONG).show()
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://thingspeak.mathworks.com/channels/2795611/charts/1?average=720&bgcolor=%23ffffff&color=%23d62020&dynamic=true&results=100000000000000000000000000&title=%E6%BA%AB%E5%BA%A6%E4%B8%AD%E4%BD%8D%E6%95%B8&type=line&xaxis=%E6%99%82%E9%96%93")))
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
                        style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    )
                    Text(text="查看 →",
                        style = TextStyle(fontSize=20.sp,fontWeight = FontWeight.Bold), color = Color(0xFFFFEB3B),
                        modifier = Modifier
                            .clickable {
                                Haptic(context)
                                Toast.makeText(context, "輕觸返回或使用手勢即可回到IntelliEnv App", Toast.LENGTH_LONG).show()
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://thingspeak.mathworks.com/channels/2795611/charts/2?bgcolor=%23ffffff&color=%23d62020&dynamic=true&median=720&results=1000000000000000000000000&title=%E6%BF%95%E5%BA%A6%E4%B8%AD%E4%BD%8D%E6%95%B8&type=line&xaxis=%E6%99%82%E9%96%93")))
                            }
                    )
                }
                if(weatherString.value == internetNotAvailableStr){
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
                    if (reccomendationText.value == recommendationLoading || weatherString.value == weatherStringLoading) {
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
                                    if(weatherString.value == internetNotAvailableStr || weatherString.value == weatherStringLoading){
                                       reccomendationText.value = "需要天氣資料才能使用AI建議"
                                    }else {
                                        reccomendationText.value = recommendationLoading
                                        coroutineScope.launch {
                                            reccomendationText.value =
                                                generateRecommendation() // 直接更新文字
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
                                Text(
                                    text = "💡 產生 AI 建議 💡",
                                    style = TextStyle(
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                )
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
                                    weatherString.value = weatherStringLoading
                                    Thread {
                                        weatherString.value = getWeather(context)
//                                        reccomendationText.value = weatherString.value
//                                        reccomendationText.value = getWeather(context)
                                    }.start()
                                    Toast.makeText(context, "更新天氣", Toast.LENGTH_SHORT)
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
                                text = "[天氣狀態]\n" + weatherString.value + "\n\n[AI的建議]\n" + reccomendationText.value + "\n\n[備註]\nAI有時可能會出錯，請確認重要資訊",
                                color = Color.White,
                                style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                            )
                        }

                    }
                }
            }
            // 中斷連線按鈕
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                Box(modifier = Modifier.width(16.dp))
                Button(
                    onClick = {
                        Haptic(context)
                        disconnectFromDevice()
                        Toast.makeText(context, "連線已中斷", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFEB3B), // 藍色背景
                        contentColor = Color.Black // 白色文字
                    ),
                ) {
                    Text(text = "中斷連線", style = TextStyle(fontWeight = FontWeight.Bold))
                }
                Box(modifier = Modifier.width(16.dp))
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun connectToBluetoothDevice() {
        if (!BluetoothAdapter.getDefaultAdapter().isEnabled) {
            startActivityForResult(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE), 1)
            Toast.makeText(this, "藍牙未開啟", Toast.LENGTH_SHORT).show()
            showDefaultDialog(
                context = this,                        // 傳入當前的 Context
                title = "警告!",                     // 對話框的標題
                message = "藍牙開啟後再試一次",        // 對話框的訊息
                positiveButtonText = "再試一次",           // Positive 按鈕文字
                onPositiveClick = {
                    connectToBluetoothDevice()
                }
            )
        } else {
            connectThread = Thread {
                try {
                    val device = BluetoothAdapter.getDefaultAdapter().getRemoteDevice(deviceAddress)
                    socket = device.createRfcommSocketToServiceRecord(uuid)
                    BluetoothAdapter.getDefaultAdapter().cancelDiscovery()

                    runOnUiThread {
//                        Toast.makeText(this, "正在連接...", Toast.LENGTH_SHORT).show()
                    }

                    socket?.connect()
                    inputStream = socket?.inputStream

                    runOnUiThread {
                        Haptic(this)
                        Toast.makeText(this, "成功", Toast.LENGTH_SHORT).show()
                        startListeningForData()
                    }
                } catch (e: IOException) {
                    e.printStackTrace()
                    Log.e("BluetoothDebug", "連接失敗: ${e.message}")
                    runOnUiThread {
                        showDefaultDialog(
                            context = this,                        // 傳入當前的 Context
                            title = "連接失敗",                     // 對話框的標題
                            message = "請確認裝置是否開啟並在範圍內",        // 對話框的訊息
                            positiveButtonText = "好",           // Positive 按鈕文字
                            onPositiveClick = {
                                startActivity(Intent(this, MainActivity::class.java).apply {
                                    flags =
                                        Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                                })
                                exitProcess(0)
                            }
                        )
                    }

                }
            }
            connectThread?.start()
        }
    }

    // 這是你的 suspend 函式
    suspend fun generateRecommendation(): String {
        try {
            val generativeModel = GenerativeModel(
                modelName = "gemini-1.5-flash",
                apiKey = GeminiAPIKey
            )
            val prompt =
                "目前環境溫度是${Temp.value}，環境濕度是${Humidity.value}，體感溫度怎麼樣?而外面的天氣狀態是${weatherString.value}，請問有什麼建議? 200個字繁體中文回答我"
            val response = generativeModel.generateContent(prompt)
            Log.d("Gemini", response.text.toString())
            Haptic(this)
            return response.text.toString()
        } catch (e: Exception) {
            return internetNotAvailableStr
        }

    }

    fun startListeningForData() {
        if (isListening || socket?.isConnected != true) return
        isListening = true
        listenThread = Thread {
            val buffer = ByteArray(1024)
            var bytes: Int
            try {
                while (isListening && socket?.isConnected == true) {
                    bytes = inputStream?.read(buffer) ?: -1
                    if (bytes > 0) {
                        setContent {
                            BluetoothScreen()
                        }
                        val message = String(buffer, 0, bytes)
                        runOnUiThread {
                            Log.d("BluetoothDebug", message)
                            try {
                                Temp.value = message.split(",")[0].toInt().toString()
                                Humidity.value = message.split(",")[1].toInt().toString()
//                                Humidity.value = message.split(",")[1].toString()
                            } catch (e: Exception) {

                            }
//                                Tips(textView3)

                        }
                    }
                }
            } catch (e: IOException) {
                e.printStackTrace()
                runOnUiThread {
                    Toast.makeText(this, "刷新中", Toast.LENGTH_SHORT).show()
                }
                try {
                    stopListeningForData()
                    inputStream?.close()
                    socket?.close()
                    socket = null
                    inputStream = null
                } catch (e: IOException) {
                    e.printStackTrace()
                }
                Handler(mainLooper).postDelayed({
//                    startActivity(Intent(this, BluetoothActivity::class.java).apply {
//                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
//                    })
//                    System.exit(0)
                    connectToBluetoothDevice()
                }, 4000)


//                runOnUiThread {
//                    Toast.makeText(this, "數據讀取錯誤: ${e.message}", Toast.LENGTH_SHORT).show()
//                }
//                disconnectFromDevice()
            }
        }
        listenThread?.start()
    }

    fun disconnectFromDevice() {
        startActivity(Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        })
        exitProcess(0)
//        try {
//            stopListeningForData()
//            inputStream?.close()
//            socket?.close()
//            socket = null
//            inputStream = null
//        } catch (e: IOException) {
//            e.printStackTrace()
//        }
//        finish()
    }

    fun stopListeningForData() {
        isListening = false
        listenThread?.join(1000) // Wait for the thread to finish
        listenThread = null
    }
}