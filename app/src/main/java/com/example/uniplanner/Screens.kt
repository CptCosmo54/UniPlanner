package com.example.uniplanner

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import java.text.SimpleDateFormat
import java.util.*

// ------------------ HOME ------------------
@Composable
fun HomeSummaryScreen(
    navController: NavHostController?,
    taskViewModel: TaskViewModel
) {
    val tasks = taskViewModel.tasks

    val total = tasks.size
    val dueSoon = tasks.count {
        val d = daysUntil(it.due)
        d != null && d in 0..3
    }
    val highPriority = tasks.count { it.priority >= 4 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Resumen rápido",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(12.dp))

        // ✅ Row NO se estira: wrapContentHeight()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SummaryCard(
                title = "Tareas totales",
                value = "$total",
                modifier = Modifier.weight(1f)
            )
            SummaryCard(
                title = "Vence pronto",
                value = "$dueSoon",
                modifier = Modifier.weight(1f)
            )
            SummaryCard(
                title = "Alta prioridad",
                value = "$highPriority",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(18.dp))
        Text("Próximas tareas", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        // ✅ La lista ocupa el resto sin empujar a las tarjetas
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            items(tasks) { t ->
                TaskRowPreview(task = t, onDelete = { taskViewModel.deleteTask(it) })
                Divider()
            }
        }
    }
}

@Composable
fun SummaryCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .heightIn(min = 78.dp, max = 95.dp), // ✅ bajitas y adaptables
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                title,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis // ✅ por si es celular chiquito
            )
        }
    }
}

@Composable
fun TaskRowPreview(
    task: Task,
    onDelete: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(dueColor(task.due)),
                contentAlignment = Alignment.Center
            ) {
                Text("${task.priority}", fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(task.title, fontWeight = FontWeight.SemiBold)
                Text("Vence: ${task.due}", style = MaterialTheme.typography.bodySmall)
            }

            Text(
                if (expanded) "Ocultar" else "Ver",
                modifier = Modifier
                    .clickable { expanded = !expanded }
                    .padding(8.dp),
                color = MaterialTheme.colorScheme.primary
            )

            IconButton(onClick = { onDelete(task.id) }) {
                Icon(Icons.Filled.Delete, contentDescription = "Eliminar")
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, start = 52.dp, end = 8.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                    .padding(8.dp)
            ) {
                Text("📘 Materia: ${task.subject}", style = MaterialTheme.typography.bodySmall)
                Text("📝 Descripción: ${task.description}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

// ------------------ CRONOGRAMA ------------------
@Composable
fun ScheduleScreen() {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        Text(
            "Cronograma semanal",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(12.dp))

        val days = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb")
        days.forEach { d ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(d, modifier = Modifier.width(48.dp), fontWeight = FontWeight.SemiBold)

                Card(
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(140.dp)
                                .height(32.dp)
                                .clip(MaterialTheme.shapes.small)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Estudio IHC", style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(Modifier.width(8.dp))
                        Text("2h", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Text("Nota: cronograma visual estático (no funcional).", style = MaterialTheme.typography.bodySmall)
    }
}

// ------------------ CHAT ------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(chatViewModel: ChatViewModel = androidx.lifecycle.viewmodel.compose.viewModel()) {

    val messages by chatViewModel.messages.collectAsState()
    var input by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {

        CenterAlignedTopAppBar(title = { Text("Chat grupal") })

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(12.dp),
        ) {
            items(messages) { m ->
                val isMine = m.senderId ==
                        com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid

                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isMine)
                                MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(Modifier.padding(10.dp)) {
                            if (!isMine) {
                                Text(m.senderName, style = MaterialTheme.typography.labelSmall)
                            }
                            Text(m.text)
                        }
                    }
                }
            }
        }

        Divider()

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Escribe un mensaje...") },
                singleLine = true
            )
            Spacer(Modifier.width(8.dp))

            Button(
                onClick = {
                    if (input.isNotBlank()) {
                        chatViewModel.sendMessage(input.trim())
                        input = ""
                    }
                }
            ) {
                Text("Enviar")
            }
        }
    }
}

// ------------------ SETTINGS ------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(settingsViewModel: SettingsViewModel) {

    val darkMode by settingsViewModel.darkMode.collectAsState()
    val notifications by settingsViewModel.notifications.collectAsState()

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        CenterAlignedTopAppBar(title = { Text("Configuración") })
        Spacer(Modifier.height(16.dp))

        SettingToggle(
            title = "Modo oscuro",
            checked = darkMode,
            onCheckedChange = settingsViewModel::toggleDarkMode
        )

        SettingToggle(
            title = "Notificaciones",
            checked = notifications,
            onCheckedChange = settingsViewModel::toggleNotifications
        )
    }
}

@Composable
fun SettingToggle(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

// ------------------ CALIFICACIONES ------------------
@Composable
fun SubjectCard(
    subject: SubjectGrade,
    isExpanded: Boolean,
    onExpandChange: () -> Unit,
    onPartialChange: (Int, Double?) -> Unit,
    onDelete: (String) -> Unit
) {
    val avg = subject.average()
    val passed = subject.isPassed()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .animateContentSize(
                animationSpec = tween(350, easing = LinearOutSlowInEasing)
            ),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(Modifier.padding(16.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(subject.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

                IconButton(onClick = { onDelete(subject.id) }) {
                    Icon(Icons.Filled.Delete, contentDescription = "Eliminar materia")
                }
            }

            Spacer(Modifier.height(4.dp))
            Text("Parciales: ${subject.partialCount}")
            Text("Mínimo aprobación: ${subject.passMin}")

            Spacer(Modifier.height(6.dp))
            Text(
                "Promedio: ${"%.2f".format(avg)}",
                fontWeight = FontWeight.Bold,
                color = if (passed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
            Text(
                if (passed) "✅ Aprobado" else "❌ Reprobado",
                color = if (passed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = onExpandChange,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(if (isExpanded) "Ocultar notas" else "Ver / Editar notas")
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(Modifier.padding(top = 10.dp)) {
                    subject.partials.forEachIndexed { i, value ->
                        var text by remember(value) { mutableStateOf(value?.toString() ?: "") }
                        OutlinedTextField(
                            value = text,
                            onValueChange = {
                                text = it
                                val num = it.toDoubleOrNull()
                                if (num == null) {
                                    onPartialChange(i, null)
                                } else if (num >= 0) {
                                    onPartialChange(i, num)
                                }
                            },
                            label = { Text("Parcial ${i + 1}") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(Modifier.height(6.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GradesScreen(
    navController: NavHostController,
    gradesViewModel: GradesViewModel
) {
    val subjects = gradesViewModel.subjects
    var expandedIndex by remember { mutableStateOf(-1) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        CenterAlignedTopAppBar(title = { Text("Calificaciones") })
        Spacer(Modifier.height(8.dp))

        Button(
            onClick = { navController.navigate("create_subject") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Agregar materia")
        }

        Spacer(Modifier.height(12.dp))

        if (subjects.isEmpty()) {
            Text("Aún no tienes materias registradas.")
        } else {
            LazyColumn {
                itemsIndexed(subjects) { index, subject ->
                    SubjectCard(
                        subject = subject,
                        isExpanded = expandedIndex == index,
                        onExpandChange = {
                            expandedIndex = if (expandedIndex == index) -1 else index
                        },
                        onPartialChange = { i, value ->
                            gradesViewModel.updatePartial(subject.id, i, value)
                        },
                        onDelete = { gradesViewModel.deleteSubject(it) }
                    )
                }
            }
        }
    }
}

// ------------------ CREAR MATERIA ------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateSubjectScreen(
    navController: NavHostController,
    gradesViewModel: GradesViewModel
) {
    var name by remember { mutableStateOf("") }
    var partialCount by remember { mutableStateOf(2) }
    var passMin by remember { mutableStateOf("") }

    var showErrors by remember { mutableStateOf(false) }
    var globalError by remember { mutableStateOf<String?>(null) }

    val nameError = showErrors && name.isBlank()
    val passMinNum = passMin.toDoubleOrNull()
    val passMinError = showErrors && (passMinNum == null || passMinNum < 0)

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        CenterAlignedTopAppBar(title = { Text("Nueva materia") })
        Spacer(Modifier.height(12.dp))

        if (globalError != null) {
            Text(globalError!!, color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(8.dp))
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nombre de la materia *") },
            isError = nameError,
            modifier = Modifier.fillMaxWidth()
        )
        if (nameError) Text("Campo obligatorio", color = MaterialTheme.colorScheme.error)

        Spacer(Modifier.height(12.dp))

        Text("Cantidad de parciales: $partialCount (min 2, max 8)")
        Slider(
            value = partialCount.toFloat(),
            onValueChange = { partialCount = it.toInt() },
            valueRange = 2f..8f,
            steps = 5
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = passMin,
            onValueChange = { passMin = it },
            label = { Text("Mínimo de aprobación *") },
            isError = passMinError,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        if (passMinError) Text("No se permiten negativos", color = MaterialTheme.colorScheme.error)

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                showErrors = true
                val hasErrors = name.isBlank() || passMinNum == null || passMinNum < 0

                if (hasErrors) {
                    globalError = "Completa los campos correctamente."
                } else {
                    gradesViewModel.addSubject(name, partialCount, passMinNum)
                    navController.popBackStack()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Guardar materia") }
    }
}

// ------------------ CREAR TAREA ------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTaskScreen(
    navController: NavHostController,
    taskViewModel: TaskViewModel
) {
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    var due by remember { mutableStateOf("") }
    var dueError by remember { mutableStateOf<String?>(null) }

    var priority by remember { mutableStateOf(3f) }

    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    var showErrors by remember { mutableStateOf(false) }
    var globalError by remember { mutableStateOf<String?>(null) }

    val titleError = showErrors && title.isBlank()
    val subjectError = showErrors && subject.isBlank()
    val dueFormatError = showErrors && due.isNotBlank() && validateDate(due) != null

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val millis = datePickerState.selectedDateMillis
                    if (millis != null) {
                        val selectedDate = java.time.Instant.ofEpochMilli(millis)
                            .atZone(java.time.ZoneId.systemDefault())
                            .toLocalDate()
                        due = selectedDate.toString()
                        dueError = null
                    }
                    showDatePicker = false
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
            }
        ) { DatePicker(state = datePickerState) }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        CenterAlignedTopAppBar(title = { Text("Nueva tarea") })
        Spacer(Modifier.height(12.dp))

        if (globalError != null) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.width(8.dp))
                    Text(globalError!!, color = MaterialTheme.colorScheme.error)
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Título *") },
            isError = titleError,
            trailingIcon = { if (titleError) Icon(Icons.Filled.Warning, null) },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = subject,
            onValueChange = { subject = it },
            label = { Text("Materia *") },
            isError = subjectError,
            trailingIcon = { if (subjectError) Icon(Icons.Filled.Warning, null) },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = due,
            onValueChange = {
                due = it
                dueError = if (it.isBlank()) null else validateDate(it)
            },
            label = { Text("Fecha límite (YYYY-MM-DD)") },
            isError = dueFormatError || (showErrors && dueError != null),
            supportingText = {
                if (dueError != null) Text(dueError!!, color = MaterialTheme.colorScheme.error)
                else Text("Opcional. Toca 📅 para elegir fecha")
            },
            trailingIcon = {
                Text("📅", modifier = Modifier.clickable { showDatePicker = true })
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Descripción") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Spacer(Modifier.height(12.dp))
        Text("Prioridad: ${priority.toInt()}", fontWeight = FontWeight.SemiBold)

        Slider(
            value = priority,
            onValueChange = { priority = it },
            valueRange = 1f..5f,
            steps = 3
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                showErrors = true
                val dateValidation = if (due.isBlank()) null else validateDate(due)
                dueError = dateValidation

                val hasErrors = title.isBlank() || subject.isBlank() || dateValidation != null
                if (hasErrors) {
                    globalError = "Completa los campos pendientes antes de guardar."
                } else {
                    globalError = null
                    taskViewModel.addTask(
                        title = title,
                        due = due.ifBlank { "Sin fecha" },
                        priority = priority.toInt(),
                        subject = subject,
                        description = description.ifBlank { "Sin descripción" }
                    )
                    navController.popBackStack()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Guardar tarea") }
    }
}

// ------------------ HELPERS ------------------
fun validateDate(text: String): String? {
    val regex = Regex("""\d{4}-\d{2}-\d{2}""")
    if (!regex.matches(text)) return "Formato inválido. Usa YYYY-MM-DD"

    val parts = text.split("-")
    val year = parts.getOrNull(0)?.toIntOrNull() ?: return "Año inválido"
    val month = parts.getOrNull(1)?.toIntOrNull() ?: return "Mes inválido"
    val day = parts.getOrNull(2)?.toIntOrNull() ?: return "Día inválido"

    if (month !in 1..12) return "Mes debe estar entre 1 y 12"

    val daysInMonth = when (month) {
        1,3,5,7,8,10,12 -> 31
        4,6,9,11 -> 30
        2 -> if (isLeapYear(year)) 29 else 28
        else -> 31
    }
    if (day !in 1..daysInMonth) return "Día inválido para ese mes"

    return null
}

fun isLeapYear(year: Int): Boolean =
    (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

private fun daysUntil(due: String): Int? {
    return try {
        if (due == "Sin fecha") return null
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.isLenient = false
        val dueDate = sdf.parse(due) ?: return null
        val now = Calendar.getInstance().time
        val diffMs = dueDate.time - now.time
        (diffMs / (1000 * 60 * 60 * 24)).toInt()
    } catch (e: Exception) {
        null
    }
}

@Composable
private fun dueColor(due: String) = when (val d = daysUntil(due)) {
    null -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f) // verde pastel
    in Int.MIN_VALUE until 0 -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.9f) // rojo pastel
    in 0..3 -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.9f) // amarillo pastel
    else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f) // verde pastel
}
