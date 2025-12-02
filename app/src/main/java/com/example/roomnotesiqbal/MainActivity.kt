package com.example.roomnotesiqbal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons // <-- ADDED
import androidx.compose.material.icons.filled.Delete // <-- ADDED
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.roomnotesiqbal.data.AppDatabase
import com.example.roomnotesiqbal.data.Note
import com.example.roomnotesiqbal.data.NoteRepository
import com.example.roomnotesiqbal.ui.theme.RoomNotesIqbalTheme
import com.example.roomnotesiqbal.ViewModel.NoteViewModel
import com.example.roomnotesiqbal.ViewModel.NoteViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = AppDatabase.getDatabase(applicationContext)
        val repo = NoteRepository(db.noteDao())
        val factory = NoteViewModelFactory(repo)

        setContent {
            RoomNotesIqbalTheme{
                // Note: Material3.Surface is used via the 'import androidx.compose.material3.*'
                val vm: NoteViewModel = viewModel(factory = factory)
                Surface(modifier = Modifier.fillMaxSize()) {
                    NoteScreen(vm)
                }
            }
        }
    }
}

@Composable
fun NoteScreen(vm: NoteViewModel) {
    val notes by vm.notes.collectAsState()
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var editingId by remember { mutableStateOf<Long?>(null) }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = if (editingId == null) "Tambah Note" else "Edit Note", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))
        // OutlineTextField is now OutlinedTextField
        OutlinedTextField( // <-- CORRECTED COMPONENT NAME
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField( // <-- CORRECTED COMPONENT NAME
            value = desc,
            onValueChange = { desc = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))
        Row {
            Button(onClick = {
                // Use 'desc' instead of 'desc_' (unresolved reference)
                if (editingId == null) vm.insert(title, desc)
                else{
                    vm.update(editingId ?: 0L, title, desc)
                    editingId = null
                }
                title = ""; desc = ""
            }) {
                Text(if (editingId == null) "Save" else "Update")
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (editingId != null) {
                // OutlinedButton is imported from material3.*
                OutlinedButton(onClick = {
                    editingId = null
                    title = ""; desc = ""
                }) {
                    Text("Cancel")
                }
            }
        } // <-- End of Row for buttons

        // Divider is also from Material 3
        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp)) // <-- Separated and adjusted padding

        Text("List Notes", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))

        if (notes.isEmpty()){
            Text("No Notes")
        } else {
            LazyColumn{
                items(notes){
                        note -> NoteItem(note,
                    onClick = {
                        editingId = note.id
                        title = note.title
                        desc = note.description // <-- Use note.description, not note.desc
                    },
                    onDelete = {
                        vm.delete(note)
                    }
                )
                }
            }
        }
    } // <-- End of Column
} // <-- End of NoteScreen Composable

// NoteItem MUST be defined outside of NoteScreen for correct @Composable invocation
@Composable
fun NoteItem(note: Note, onClick: () -> Unit, onDelete: () -> Unit) {
    // Card is also from Material 3
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    note.title,
                    style = MaterialTheme.typography.headlineSmall // <-- Adjusted style to a smaller, existing one
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    note.description, // <-- Corrected property name
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            // IconButton and Icon are imported from material3.*, Icons.Default.Delete from material.icons.*
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete")
            }
        }
    }
}