package com.example.latihancompose.pages

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

fun toast(ctx: Context, msg: String) = Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
@Composable
fun LoginScreen(toRegister: () -> Unit, toHome: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var em by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Spacer(modifier = Modifier.height(32.dp))
        Text("Gawe-an", fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(20.dp))
        Text("Email", fontSize = 15.sp)
        TextField(
            value = em,
            onValueChange = { em = it },
            placeholder = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text("Password", fontSize = 15.sp)
        TextField(
            value = pass,
            onValueChange = { pass = it },
            placeholder = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation()
        )
        Spacer(modifier = Modifier.height(20.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Button(onClick = {
                scope.launch(Dispatchers.IO){
                    try {
                        val body = JSONObject().apply {
                            put("email", em)
                            put("password", pass)
                        }.toString()

                        val conn = URL("http://10.0.2.2:5000/api/auth").openConnection() as HttpURLConnection
                        conn.requestMethod = "POST"
                        conn.setRequestProperty("Content-Type", "application/json")
                        conn.doOutput = true
                        conn.outputStream.write(body.toByteArray())

                        val code = conn.responseCode
                        val response = if (code in 200..299) {
                            conn.inputStream.bufferedReader().readText()
                        } else {
                            conn.errorStream?.bufferedReader()?.readText()
                        }

                        if (code in 200..299) {
                            val json = JSONObject(response)
                            val data = json.getJSONObject("data")
                            val sharedPref = ctx.getSharedPreferences("AppSession", Context.MODE_PRIVATE)

                            with(sharedPref.edit()) {
                                putInt("userId", data.getInt("id"))
                                putString("fullname", data.getString("fullname"))
                                putString("email", data.getString("email"))
                                putString("phone", data.getString("phoneNumber"))
                                apply()
                            }

                            withContext(Dispatchers.Main)
                            {
                                toHome()
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                toast(ctx, "$code: $response")
                            }
                        }
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            toast(ctx, "${e.message}")
                        }
                    }
                }

            }) {
                Text("Login")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
            Text("Don't have an account?")
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Register Now",
                fontWeight = FontWeight.Bold,
                color = Color.Blue,
                modifier = Modifier.clickable{
                    toRegister()
                }
            )
        }

    }
}


//@Preview(showBackground = true)
//@Composable
//fun LogPrev() {
//    LoginScreen()
//}