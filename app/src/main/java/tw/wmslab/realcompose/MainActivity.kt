package tw.wmslab.realcompose

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

class MainActivity : ComponentActivity() {
    var requestPermssion2String:String = ""

//    @SuppressLint("MissingSuperCall")
//    override fun onBackPressed() {
////        super.onBackPressed()
//
//        showDefaultDialog(
//            context = this,                        // 傳入當前的 Context
//            title = "IntelliEnv",                     // 對話框的標題
//            message = "你真的要離開嗎",        // 對話框的訊息
//            negativeButtonText = "結束",           // Positive 按鈕文字
//            positiveButtonText = "留下",           // Negative 按鈕文字
//            onPositiveClick = {                    // Positive 按鈕的行為
//
//            },
//            onNegativeClick = {                    // Negative 按鈕的行為
//                System.exit(0)
//            }
//        )
//    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        title="IntelliEnv"
        actionBar!!.hide()
        window.navigationBarColor = Color.Black.toArgb()
        window.statusBarColor = Color.Black.toArgb()

        setContent {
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
                Box(modifier = Modifier.height(16.dp))
                Text("需要存取權限才可以使用此應用程式", color = Color.White, fontSize = 20.sp)
                Box(modifier = Modifier.height(6.dp))
//                                Text("貼心小提示：允許權限後點一下重試\uD83D\uDC47", color = Color.White)
                Box(modifier = Modifier.height(6.dp))
                Button(
                    modifier = Modifier.width(LocalConfiguration.current.screenWidthDp.dp * 0.75f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6D6E70),
                        contentColor = Color.Black
                    ),
                    onClick = {
                        requestPermssion2()
                    }){
                    Text("再試一次", color = Color.White)
                }
            }
        }
        requestPermssion()
//        setContent {
//            HomeScreen()
//        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>,
                                            grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            requestCode -> {
                if (grantResults.size > 0) {
                    if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                        if(requestCode==101){
                            pemissionGranted()
                        }
                    }
                }
            }

        }
    }

    fun requestPermssion(){
        Haptic(this)
        val permissions = mutableListOf<String>().apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(Manifest.permission.BLUETOOTH_CONNECT)
                add(Manifest.permission.BLUETOOTH_SCAN)
            } else {
                add(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            requestPermssion2String = "未允許相關權限。\n請至[應用程式資訊]進行設定。\n路徑為[權限]→[鄰近裝置]→[允許]"
        } else{
            requestPermssion2String = "未允許相關權限。\n請至[應用程式資訊]進行設定。\n路徑為[權限]→[位置]→[允許]"
        }

        for (permission in permissions) {
            if (ContextCompat.checkSelfPermission(this, permission)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,permissions.toTypedArray(),
                    101
                )
            }else{
                setContent {
                    HomeScreen()
                }
            }
        }
    }

    fun requestPermssion2(){
        Haptic(this)
        showDefaultDialog(
            context = this,                        // 傳入當前的 Context
            title = "警告!",                     // 對話框的標題
            message = requestPermssion2String,        // 對話框的訊息
            positiveButtonText = "前往",           // Positive 按鈕文字
//            negativeButtonText = "取消",           // Negative 按鈕文字
            onPositiveClick = {                    // Positive 按鈕的行為
                startActivity( //打開APP設定的Intent
                    Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:$packageName")
                    )
                )
                System.exit(0)
                // 這裡可以執行任何 Positive 操作
            },
        )

    }

    fun pemissionGranted(){
        setContent {
            HomeScreen()
        }
    }

}