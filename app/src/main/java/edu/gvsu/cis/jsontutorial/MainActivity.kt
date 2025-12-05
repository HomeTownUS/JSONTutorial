package edu.gvsu.cis.jsontutorial

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import edu.gvsu.cis.jsontutorial.ui.theme.JSONTutorialTheme
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.runBlocking

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JSONTutorialTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Column(modifier = Modifier.padding(16.dp)){
        val initialText = runBlocking { read(context) }
        var text by remember { mutableStateOf(initialText) }

        TextField(
            value = text,
            onValueChange = { newText -> text = newText },
            label = { Text("Enter your name") },
            placeholder = { Text("John Doe") },
            modifier = Modifier.padding(vertical = 20.dp)
        )
        Text(
            text = "Hello $text!",
            modifier = modifier
        )
        Button(onClick = {save(context,text)}) {
            Text("Click to save name")
        }
    }
}

@Serializable
data class MyData(
    val name: String,
    val grades: List<Int>
    )

fun save(context: Context, text: String){
    val fileName = "save.json"
    val data = MyData(text)
    val saveString = Json.encodeToString(data)
    try {
        File(context.filesDir, fileName).writeText(saveString)
    } catch (e: Exception) {println(e)/*Do nothing*/ }
}

fun read(context: Context):String{
    val file = File(context.filesDir,"save.json")
    if(file.exists()){
        val jsonString = file.readText()
        val data = Json.decodeFromString<MyData>(jsonString)
        return data.name
    }
    else {
        return ""
    }
}