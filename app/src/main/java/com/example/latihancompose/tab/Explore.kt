package com.example.latihancompose.tab

import android.app.Activity
import android.content.Context
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class Job(
    val id: Int,
    val name: String,
    val company: String,
    val locationType: String,
    val locationRegion: String,
    val yearOfExperience: String
)

@Composable
fun ExplorePage() {
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var selectedChip by remember { mutableStateOf("All") }
    var jobs by remember { mutableStateOf<List<Job>>(emptyList()) }
    val scope = rememberCoroutineScope()

    fun loadJobs() {
        scope.launch(Dispatchers.IO) {
            val location = if (selectedChip == "All") "" else selectedChip
            val url = "http://10.0.2.2:5000/api/jobs?search=$search&location=$location"
            val request = URL(url).openConnection() as HttpURLConnection
            request.requestMethod = "GET"

            val response = request.inputStream.bufferedReader().readText()
            val json = JSONObject(response).getJSONArray("data")

            val list = mutableListOf<Job>()
            for (i in 0 until json.length()) {
                val job = json.getJSONObject(i)
                list.add(
                    Job(
                        id = job.getInt("id"),
                        name = job.getString("name"),
                        company = job.getJSONObject("company").getString("name"),
                        locationType = job.getString("locationType"),
                        locationRegion = job.getString("locationRegion"),
                        yearOfExperience = job.getString("yearOfExperience")
                    )
                )
            }

            withContext(Dispatchers.Main) {
                jobs = list
            }
        }
    }

    LaunchedEffect(search, selectedChip) { loadJobs() }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {

        Spacer(Modifier.height(32.dp))
        Text("Explore", fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Text("Search your dream jobs here")

        Spacer(Modifier.height(10.dp))

        TextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("search here") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(10.dp))

        Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
            listOf("All", "Onsite", "Remote").forEach { item ->
                FilterChip(
                    selected = selectedChip == item,
                    onClick = { selectedChip = item },
                    label = { Text(item) },
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn {
            items(jobs) { job ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    elevation = CardDefaults.cardElevation(6.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {

                        Text(job.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(job.company)

                        Spacer(Modifier.height(6.dp))
                        Text("${job.locationType} (${job.locationRegion})")

                        val exp = job.yearOfExperience.replace("+", "").toInt()
                        Text("Min, $exp-${exp + 1} years of experience")

                        Spacer(Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {},
                                modifier = Modifier.weight(1f).height(42.dp)
                            ) {
                                Text("Apply")
                            }

                            Spacer(Modifier.width(12.dp))

                            Surface(
                                modifier = Modifier.size(42.dp),
                                shape = CircleShape,
                                tonalElevation = 4.dp
                            ) {
                                IconButton(onClick = {
                                    saveJob(context, job)
                                }) {
                                    Icon(Icons.Default.FavoriteBorder, null)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

fun saveJob(context: Context, job: Job) {
    val shared = context.getSharedPreferences("joblist", Activity.MODE_PRIVATE)
    val arr = JSONArray(shared.getString("joblist", "[]"))

    for (i in 0 until arr.length()) {
        if (arr.getJSONObject(i).getInt("id") == job.id) return
    }

    val obj = JSONObject()
    obj.put("id", job.id)
    obj.put("name", job.name)
    obj.put("company", JSONObject().put("name", job.company))
    obj.put("locationType", job.locationType)
    obj.put("locationRegion", job.locationRegion)
    obj.put("yearOfExperience", job.yearOfExperience)

    arr.put(obj)
    shared.edit().putString("joblist", arr.toString()).apply()
}

@Preview(showBackground = true)
@Composable
fun explorePrev() {
    ExplorePage()
}
