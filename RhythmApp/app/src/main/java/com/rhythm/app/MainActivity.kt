package com.rhythm.app

import android.app.AlarmManager
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var taskAdapter: TaskAdapter
    private lateinit var checklistAdapter: ChecklistAdapter
    private lateinit var emptyView: TextView
    private lateinit var recycler: RecyclerView
    private lateinit var tabSchedule: Button
    private lateinit var tabChecklist: Button

    private var activeTab = "schedule" // "schedule" | "checklist"
    private var pickedStart: Int? = null
    private var pickedEnd: Int? = null

    private val notifPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    private fun todayKey() = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        emptyView = findViewById(R.id.emptyView)
        recycler = findViewById(R.id.taskRecycler)
        recycler.layoutManager = LinearLayoutManager(this)

        taskAdapter = TaskAdapter(
            emptyList(),
            onDelete = { task ->
                AlarmScheduler.cancel(this, task)
                TaskStore.remove(this, task.id)
                refreshList()
            },
            onStatus = { task, status ->
                TaskStore.updateStatus(this, task.id, status, todayKey())
                refreshList()
            }
        )
        checklistAdapter = ChecklistAdapter(
            emptyList(),
            onDelete = { item -> ChecklistStore.remove(this, item.id); refreshList() },
            onStatus = { item, status -> ChecklistStore.updateStatus(this, item.id, status); refreshList() }
        )

        tabSchedule = findViewById(R.id.tabSchedule)
        tabChecklist = findViewById(R.id.tabChecklist)
        tabSchedule.setOnClickListener { switchTab("schedule") }
        tabChecklist.setOnClickListener { switchTab("checklist") }

        findViewById<android.widget.ImageButton>(R.id.settingsIcon).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        val fab: FloatingActionButton = findViewById(R.id.fab)
        fab.setOnClickListener { showAddDialog() }

        requestNotificationPermissionIfNeeded()
        requestExactAlarmPermissionIfNeeded()
        requestFullScreenIntentPermissionIfNeeded()

        switchTab("schedule")
    }

    override fun onResume() {
        super.onResume()
        refreshList()
    }

    private fun switchTab(tab: String) {
        activeTab = tab
        tabSchedule.setBackgroundColor(resources.getColor(if (tab == "schedule") R.color.surface_2 else R.color.bg, theme))
        tabChecklist.setBackgroundColor(resources.getColor(if (tab == "checklist") R.color.surface_2 else R.color.bg, theme))
        recycler.adapter = if (tab == "schedule") taskAdapter else checklistAdapter
        refreshList()
    }

    private fun refreshList() {
        if (activeTab == "schedule") {
            val tasks = TaskStore.getAll(this)
            taskAdapter.update(tasks)
            emptyView.visibility = if (tasks.isEmpty()) TextView.VISIBLE else TextView.GONE
            emptyView.text = "No tasks yet.\nTap + to plan your day."
        } else {
            val items = ChecklistStore.getAll(this)
            checklistAdapter.update(items)
            emptyView.visibility = if (items.isEmpty()) TextView.VISIBLE else TextView.GONE
            emptyView.text = "No notes yet.\nTap + to add something to do — no time needed."
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun requestExactAlarmPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val am = getSystemService(ALARM_SERVICE) as AlarmManager
            if (!am.canScheduleExactAlarms()) {
                Toast.makeText(this, "Allow \"Alarms & reminders\" for Rhythm so tasks alert on time.", Toast.LENGTH_LONG).show()
                startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                    data = Uri.parse("package:$packageName")
                })
            }
        }
    }

    private fun requestFullScreenIntentPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val nm = getSystemService(NOTIFICATION_SERVICE) as android.app.NotificationManager
            if (!nm.canUseFullScreenIntent()) {
                Toast.makeText(this, "Allow full-screen alerts so Rhythm can pop up over your lock screen.", Toast.LENGTH_LONG).show()
                startActivity(Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT).apply {
                    data = Uri.parse("package:$packageName")
                })
            }
        }
    }

    private fun showAddDialog() {
        pickedStart = null
        pickedEnd = null

        val view = layoutInflater.inflate(R.layout.dialog_add_task, null)
        val nameField: EditText = view.findViewById(R.id.inputName)
        val descField: EditText = view.findViewById(R.id.inputDescription)
        val timeRow: LinearLayout = view.findViewById(R.id.timeFieldsRow)
        val startField: TextView = view.findViewById(R.id.inputStart)
        val endField: TextView = view.findViewById(R.id.inputEnd)

        timeRow.visibility = if (activeTab == "schedule") LinearLayout.VISIBLE else LinearLayout.GONE

        startField.setOnClickListener {
            pickTime { hour, minute ->
                pickedStart = hour * 60 + minute
                startField.text = minutesTo12h(pickedStart!!)
            }
        }
        endField.setOnClickListener {
            pickTime { hour, minute ->
                pickedEnd = hour * 60 + minute
                endField.text = minutesTo12h(pickedEnd!!)
            }
        }

        AlertDialog.Builder(this)
            .setTitle(if (activeTab == "schedule") "Add task" else "Add note")
            .setView(view)
            .setPositiveButton("Save") { _, _ ->
                val name = nameField.text.toString().trim()
                val description = descField.text.toString().trim()
                if (name.isEmpty()) {
                    Toast.makeText(this, "Give it a name first.", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                if (activeTab == "schedule") {
                    val start = pickedStart
                    val end = pickedEnd
                    if (start == null || end == null || end <= start) {
                        Toast.makeText(this, "Set an end time after the start time.", Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }
                    val task = Task(TaskStore.nextId(this), name, description, start, end)
                    TaskStore.add(this, task)
                    AlarmScheduler.schedule(this, task)
                } else {
                    ChecklistStore.add(this, ChecklistItem(ChecklistStore.nextId(this), name, description))
                }
                refreshList()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun pickTime(onPicked: (hour: Int, minute: Int) -> Unit) {
        val now = java.util.Calendar.getInstance()
        TimePickerDialog(
            this,
            { _, hour, minute -> onPicked(hour, minute) },
            now.get(java.util.Calendar.HOUR_OF_DAY),
            now.get(java.util.Calendar.MINUTE),
            false
        ).show()
    }
}
