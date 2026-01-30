package com.example.latihancompose.tab

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.latihancompose.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class Profile(
    val fullname: String,
    val email: String,
    val phoneNumber: String
)

@Composable
fun ProfilePage() {

    var profile by remember { mutableStateOf<Profile?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch(Dispatchers.IO) {
            val url = "http://10.0.2.2:5000/api/me"
            val request = URL(url).openConnection() as HttpURLConnection
            request.requestMethod = "GET"

            val response = request.inputStream.bufferedReader().readText()
            val json = JSONObject(response).getJSONObject("data")

            val data = Profile(
                fullname = json.getString("fullname"),
                email = json.getString("email"),
                phoneNumber = json.getString("phoneNumber")
            )

            withContext(Dispatchers.Main) {
                profile = data
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {

        Spacer(modifier = Modifier.height(32.dp))
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.user),
                contentDescription = null,
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
            )
        }

        Spacer(modifier = Modifier.height(15.dp))

        if (profile == null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text("John Doe", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(5.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text("johndoe@mail.com")
            }

            Spacer(modifier = Modifier.height(3.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text("081234567890")
            }
        } else {
            Text(
                profile!!.fullname,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Text(profile!!.email, modifier = Modifier.align(Alignment.CenterHorizontally))
            Text(profile!!.phoneNumber, modifier = Modifier.align(Alignment.CenterHorizontally))
        }

        Spacer(modifier = Modifier.height(32.dp))
        Text("Educations", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text("Feature to be added soon...", fontStyle = FontStyle.Italic)

        Spacer(modifier = Modifier.height(15.dp))
        Text("Experiences", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text("Feature to be added soon...", fontStyle = FontStyle.Italic)

        Spacer(modifier = Modifier.height(15.dp))
        Text("Skills and Interests", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text("Feature to be added soon...", fontStyle = FontStyle.Italic)
    }
}


@Preview(showBackground = true)
@Composable
fun profilePrev() {
    ProfilePage()
}