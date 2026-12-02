package com.example.exam_261202

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.modifier.modifierLocalConsumer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.exam_261202.ui.theme.Exam_261202Theme
import java.sql.Date

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Parking_Screen()
        }
    }
}

@Composable
fun Parking_Screen() {
    val context = LocalContext.current
    val db = remember {
        Parking_DB_Helper(context)
    }
    val preferences = remember {
        context.getSharedPreferences("parking_settings", Context.MODE_PRIVATE)
    }

    var userPlate by remember {
        mutableStateOf(preferences.getString("user_plate", "")?:"")
    }

    var plateInput by remember {
        mutableStateOf(userPlate)
    }

    var editingPlate by remember {
        mutableStateOf(false)
    }

    var parkings by remember {
        mutableStateOf(db.getAllParkings())
    }

    var plate by remember {
        mutableStateOf("")
    }

    var arrival_time by remember {
        mutableStateOf(0)
    }

    var departure_time by remember {
        mutableStateOf(0)
    }

    var fee by remember {
        mutableStateOf(0)
    }

    var editingId by remember {
        mutableStateOf<Int?>(null)
    }

    var isError by remember {
        mutableStateOf(false)
    }
    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp)
    ) {
        if (userPlate.isBlank() || editingPlate) {
            OutlinedTextField(
                value = plateInput,
                onValueChange = { plateInput = it
                isError = db.isPlateInUse(plate)},
                label = { Text("Enter your Plate (XXX-000):") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                supportingText = {
                    if (isError) {
                        Text(
                            modifier = Modifier.fillMaxWidth(),
                            text = "A car with this plate is already parking",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                },
                /*trailingIcon = {
                    if (isError)
                        Icon(Icon.Filled.Error,"error",.Filled.Error,"error", tint = MaterialTheme.colorScheme.error)
                },*/
            )

            Button(
                enabled = plateInput.isNotBlank(),
                onClick = {
                    userPlate = plateInput.trim()

                    if(!isError){
                        preferences.edit().putString("user_plate", userPlate).apply()
                        editingPlate = false
                    }
                }
            ) {
                Text("Enter")
            }

        } else {

            Text(
                text = "Hello driver of ${userPlate}!",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "Welcome in the Parking Lot!",
                style = MaterialTheme.typography.titleMedium
            )
            TextButton(
                onClick = {
                    plateInput = userPlate
                    editingPlate = true}
            ) {
                Text("Modify your name")
            }

            Card(modifier = Modifier.fillMaxWidth()){
                Row(modifier = Modifier.padding(16.dp)) {
                    Column() {
                        Text(
                            text = "Currently parking cars:",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = db.getAllParkings().size.toString(),
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    Text(
                        text = "600Ft / óra",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    enabled = plateInput.isNotBlank(),
                    onClick = {
                        userPlate = plateInput.trim()
                        arrival_time = (System.currentTimeMillis() / 1000 / 60).toInt()

                        db.addParking(userPlate, arrival_time, 0,0)
                    }
                ) {
                    Text("Enter")
                }

            }

            Spacer(Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            )
            {
                items(parkings, key = {it.id}) { parking ->
                    if(parking.departure_time == 0 || parking.departure_time == null) {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row() {
                                Column(modifier = Modifier.padding(12.dp))
                                {
                                    Text(
                                        text = parking.plate,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(text = (parking.arrival_time).toString())
                                }
                                Button(onClick = {
                                    departure_time =
                                        (System.currentTimeMillis() / 1000 / 60).toInt()
                                    db.updateParking(
                                        parking.id,
                                        parking.plate,
                                        parking.arrival_time,
                                        departure_time,
                                        0
                                    )
                                }) {
                                    Text("Stop Parking")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}