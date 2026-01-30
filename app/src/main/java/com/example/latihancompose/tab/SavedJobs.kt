package com.example.latihancompose.tab

import android.app.Activity
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

data class SavedJob(
    val name: String,
    val company: String,
    val locationType: String,
    val locationRegion: String,
    val yearOfExperience: String
)

@Composable
fun JobCard(job: SavedJob, onRemove: () -> Unit = {}) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {

            Text(job.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(job.company)
            Spacer(Modifier.height(10.dp))
            Text("${job.locationType} (${job.locationRegion})")

            val exp = job.yearOfExperience.replace("+", "")
            Spacer(Modifier.height(3.dp))
            Text("Min, $exp-${exp.toInt() + 1} years of experience")

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {},
                    modifier = Modifier.weight(1f).height(42.dp)
                ) { Text("Apply") }

                Spacer(Modifier.width(12.dp))

                Surface(
                    modifier = Modifier.size(42.dp),
                    shape = CircleShape,
                    tonalElevation = 4.dp
                ) {
                    IconButton(onClick = onRemove) {
                        Icon(Icons.Default.FavoriteBorder, contentDescription = "Remove")
                    }
                }
            }
        }
    }
}

@Composable
fun SavedJobsPage(jobList: List<SavedJob>, onRemove: (SavedJob) -> Unit = {}) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(jobList, key = { it.name }) { job ->
            JobCard(job) { onRemove(job) }
        }
    }
}

@Composable
fun SavedJobsScreen() {
    val context = LocalContext.current
    var jobList by remember { mutableStateOf(loadSavedJobs(context)) }

    SavedJobsPage(jobList) { removed ->
        val newList = jobList.toMutableList()
        newList.remove(removed)
        jobList = newList
        saveJobs(context, newList)
    }
}

fun loadSavedJobs(context: Context): MutableList<SavedJob> {
    val shared = context.getSharedPreferences("joblist", Activity.MODE_PRIVATE)
    val json = JSONArray(shared.getString("joblist", "[]"))
    val list = mutableListOf<SavedJob>()

    for (i in 0 until json.length()) {
        val obj = json.getJSONObject(i)
        list.add(
            SavedJob(
                name = obj.getString("name"),
                company = obj.getJSONObject("company").getString("name"),
                locationType = obj.getString("locationType"),
                locationRegion = obj.getString("locationRegion"),
                yearOfExperience = obj.getString("yearOfExperience")
            )
        )
    }
    return list
}

fun saveJobs(context: Context, list: List<SavedJob>) {
    val arr = JSONArray()
    list.forEach {
        val obj = JSONObject()
        obj.put("name", it.name)
        obj.put("company", JSONObject().put("name", it.company))
        obj.put("locationType", it.locationType)
        obj.put("locationRegion", it.locationRegion)
        obj.put("yearOfExperience", it.yearOfExperience)
        arr.put(obj)
    }

    val shared = context.getSharedPreferences("joblist", Activity.MODE_PRIVATE)
    shared.edit().putString("joblist", arr.toString()).apply()
}

@Preview(showBackground = true)
@Composable
fun SavedPreview() {
    val dummyJobs = listOf(
        SavedJob("Front End Developer","PT XYZ","Onsite","Jakarta Selatan","3+"),
    )
    SavedJobsPage(dummyJobs)
}
