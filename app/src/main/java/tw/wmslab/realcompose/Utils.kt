package tw.wmslab.realcompose

import android.app.AlertDialog
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import tw.wmslab.realcompose.Constants.cwbAPIkey
import tw.wmslab.realcompose.Constants.timeout
import android.content.Context
import android.util.Log
import com.google.gson.Gson
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import tw.wmslab.realcompose.Constants.internetNotAvailableStr
import java.util.concurrent.TimeUnit
import java.text.SimpleDateFormat
import java.util.*
import kotlin.concurrent.thread


fun Haptic(context: Context) {
    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    //Android 10以上且高級的手機用新的震動控制API，破手機或是舊的用舊的API
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && vibrator.hasAmplitudeControl()) {
        vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK));
    } else {
        vibrator.vibrate(40) // 振動毫秒
    }

}

// 定義一個函數，回傳對應的 field1 值
fun getField1Value(): Pair<String?, String?> {
    var field1Value: String? = null
    var updatedAt: String? = null

    val thread = Thread {
        val client = OkHttpClient.Builder()
            .connectTimeout(timeout, TimeUnit.SECONDS)
            .readTimeout(timeout, TimeUnit.SECONDS)
            .build()

        val request = Request.Builder()
            .url("https://thingspeak.mathworks.com/channels/2795611/field/1.json") // 固定 API URL
            .build()

        try {
            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: throw Exception("Response body is null")

            // 解析 JSON
            val jsonObject = JSONObject(body)
            val channel = jsonObject.getJSONObject("channel")
            val lastEntryId = channel.getInt("last_entry_id") // 獲取 last_entry_id
            var updatedAtRaw = "0" // 獲取原始 updated_at 時間
//            val updatedAtRaw = channel.getString("updated_at") // 獲取原始 updated_at 時間

            // 遍歷 feeds 找到對應的 field1 值
            val feeds = jsonObject.getJSONArray("feeds")
            for (i in 0 until feeds.length()) {
                val feed = feeds.getJSONObject(i)
                if (feed.getInt("entry_id") == lastEntryId) {
                    field1Value = feed.getString("field1") // 找到對應的 field1 值
                    updatedAtRaw = feed.getString("created_at")
                    break
                }
            }
            // 將 updated_at 時間轉換為 GMT+8 格式
            val utcFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
            utcFormat.timeZone = TimeZone.getTimeZone("UTC") // 設定為 UTC 時區
            val date = utcFormat.parse(updatedAtRaw)
            val gmt8Format = SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.getDefault())
            gmt8Format.timeZone = TimeZone.getTimeZone("GMT+8") // 設定為 GMT+8 時區
            updatedAt = gmt8Format.format(date)
        } catch (e: Exception) {
            e.printStackTrace()
            field1Value = null // 發生錯誤時設為 null
            updatedAt = null
        }
    }

    thread.start()
    thread.join() // 確保主程式等待 Thread 完成執行
    return Pair(field1Value, updatedAt)
}

// 定義一個函數，回傳對應的 field1 值
fun getField2Value(): Pair<String?, String?> {
    var field1Value: String? = null
    var updatedAt: String? = null

    val thread = Thread {
        val client = OkHttpClient.Builder()
            .connectTimeout(timeout, TimeUnit.SECONDS)
            .readTimeout(timeout, TimeUnit.SECONDS)
            .build()

        val request = Request.Builder()
            .url("https://thingspeak.mathworks.com/channels/2795611/field/2.json") // 固定 API URL
            .build()

        try {
            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: throw Exception("Response body is null")

            // 解析 JSON
            val jsonObject = JSONObject(body)
            val channel = jsonObject.getJSONObject("channel")
            val lastEntryId = channel.getInt("last_entry_id") // 獲取 last_entry_id
            val updatedAtRaw = channel.getString("updated_at") // 獲取原始 updated_at 時間

            // 將 updated_at 時間轉換為 GMT+8 格式
            val utcFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
            utcFormat.timeZone = TimeZone.getTimeZone("UTC") // 設定為 UTC 時區
            val date = utcFormat.parse(updatedAtRaw)
            val gmt8Format = SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.getDefault())
            gmt8Format.timeZone = TimeZone.getTimeZone("GMT+8") // 設定為 GMT+8 時區
            updatedAt = gmt8Format.format(date)

            // 遍歷 feeds 找到對應的 field1 值
            val feeds = jsonObject.getJSONArray("feeds")
            for (i in 0 until feeds.length()) {
                val feed = feeds.getJSONObject(i)
                if (feed.getInt("entry_id") == lastEntryId) {
                    field1Value = feed.getString("field2") // 找到對應的 field1 值
                    break
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            field1Value = null // 發生錯誤時設為 null
            updatedAt = null
        }
    }

    thread.start()
    thread.join() // 確保主程式等待 Thread 完成執行
    return Pair(field1Value, updatedAt)
}



fun getWeather(context: Context): String {
    var result = internetNotAvailableStr // 預設為伺服器不可用
    val thread = Thread {
        val client = OkHttpClient.Builder()
            .connectTimeout(timeout, TimeUnit.SECONDS) // 設定超時時間
            .readTimeout(timeout, TimeUnit.SECONDS)
            .build()

        val request = Request.Builder()
            .url("https://opendata.cwa.gov.tw/api/v1/rest/datastore/O-A0003-001?Authorization=$cwbAPIkey&format=JSON&StationId=467410")
            .build()

        try {
            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val responseBody = response.body?.string()
                responseBody?.let {
                    // 解析 JSON 資料
                    val jsonObject = JSONObject(it)
                    val stationArray = jsonObject.getJSONObject("records").getJSONArray("Station")
                    if (stationArray.length() > 0) {
                        val stationData = stationArray.getJSONObject(0)

                        // 提取天氣相關資訊
                        val weather = stationData.getJSONObject("WeatherElement").getString("Weather")
                        val precipitation = stationData.getJSONObject("WeatherElement").getJSONObject("Now").getDouble("Precipitation")
                        val airTemperature = stationData.getJSONObject("WeatherElement").getDouble("AirTemperature")
                        val uvIndex = stationData.getJSONObject("WeatherElement").getDouble("UVIndex")
                        val relativeHumidity = stationData.getJSONObject("WeatherElement").getInt("RelativeHumidity")
                        val dateTime = formatDateTime(stationData.getJSONObject("ObsTime").getString("DateTime"))

                        // DailyHigh 資訊
                        val dailyHighInfo = stationData.getJSONObject("WeatherElement")
                            .getJSONObject("DailyExtreme")
                            .getJSONObject("DailyHigh")
                            .getJSONObject("TemperatureInfo")
                        val dailyHighTemperature = dailyHighInfo.getDouble("AirTemperature")
                        val dailyHighTime = formatDateTime(dailyHighInfo.getJSONObject("Occurred_at").getString("DateTime"))

                        // DailyLow 資訊
                        val dailyLowInfo = stationData.getJSONObject("WeatherElement")
                            .getJSONObject("DailyExtreme")
                            .getJSONObject("DailyLow")
                            .getJSONObject("TemperatureInfo")
                        val dailyLowTemperature = dailyLowInfo.getDouble("AirTemperature")
                        val dailyLowTime = formatDateTime(dailyLowInfo.getJSONObject("Occurred_at").getString("DateTime"))

                        // 格式化結果，使用 \n 分隔
                        result = """
                            天氣：$weather
                            降雨機率：${precipitation * 100}%
                            氣溫：$airTemperature °C
                            UV指數：$uvIndex
                            相對濕度：$relativeHumidity%
                            高溫：$dailyHighTemperature °C ( $dailyHighTime )
                            低溫：$dailyLowTemperature °C ( $dailyLowTime )
                            更新時間：$dateTime
                            資料來源：中央氣象局 台南測站
                        """.trimIndent()


                    }
                }
            } else {
                Log.d("API", "Failed")
            }
        } catch (e: Exception) {
            e.printStackTrace() // 打印錯誤訊息
        }
    }
    thread.start()
    thread.join() // 等待 Thread 完成後返回結果
    return result
}

// 新增時間格式化函數
fun formatDateTime(isoDateTime: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.getDefault())
        val outputFormat = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())
        val date = inputFormat.parse(isoDateTime)
        date?.let { outputFormat.format(it) } ?: isoDateTime
    } catch (e: Exception) {
        isoDateTime // 格式化失敗則返回原始值
    }
}





fun showDefaultDialog(
    context: Context,
    title: String,
    message: String,
    positiveButtonText: String? = null,
    negativeButtonText: String? = null,
    onPositiveClick: (() -> Unit)? = null,
    onNegativeClick: (() -> Unit)? = null
) {
    AlertDialog.Builder(context)
        .setTitle(title)
        .setMessage(message)
        .setCancelable(false)
        .setPositiveButton(positiveButtonText) { dialog, _ ->
            Haptic(context)
            onPositiveClick?.invoke()
            dialog.dismiss()
        }
        .setNegativeButton(negativeButtonText) { dialog, _ ->
            Haptic(context)
            onNegativeClick?.invoke()
            dialog.dismiss()
        }
        .show()
}
