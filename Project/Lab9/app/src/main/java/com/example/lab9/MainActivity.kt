package com.example.lab9

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lab9.network.ApiService
import com.example.lab9.network.RetrofitClient
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import android.view.LayoutInflater
import android.view.View
import com.example.lab9.network.Task
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat



class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TaskAdapter
    private lateinit var btnRefresh: Button
    private lateinit var btnAdd: Button
    private val apiService = RetrofitClient.apiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerTasks)
        btnRefresh = findViewById(R.id.btnRefresh)
        btnAdd = findViewById(R.id.btnAdd)

        adapter = TaskAdapter(listOf())
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // При запуске сразу загрузим список задач
        loadTasks()

        // При нажатии на кнопку обновления
        btnRefresh.setOnClickListener {
            loadTasks()
        }

        // При нажатии на кнопку добавления (тестовая заглушка)
        btnAdd.setOnClickListener {
            val dialogView = layoutInflater.inflate(R.layout.dialog_add_task, null)

            val titleInput = dialogView.findViewById<EditText>(R.id.editTitle)
            val descInput = dialogView.findViewById<EditText>(R.id.editDescription)

            val builder = AlertDialog.Builder(this)
            builder.setTitle("Новая задача")
            builder.setView(dialogView)
            builder.setPositiveButton("Добавить") { _, _ ->
                val title = titleInput.text.toString().trim()
                val desc = descInput.text.toString().trim()

                if (title.isNotEmpty() && desc.isNotEmpty()) {
                    val task = Task(0, title, desc, "2025-11-18T00:00:00", false)

                    RetrofitClient.apiService.createTask(task)
                        .enqueue(object : Callback<Task> {
                            override fun onResponse(call: Call<Task>, response: Response<Task>) {
                                if (response.isSuccessful) {
                                    Toast.makeText(this@MainActivity, "Задача добавлена!", Toast.LENGTH_SHORT).show()
                                    loadTasks()

                                    val builder = NotificationCompat.Builder(this@MainActivity, "task_channel")
                                        .setSmallIcon(R.drawable.ic_launcher_foreground)
                                        .setContentTitle("Новая задача добавлена")
                                        .setContentText(title)
                                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)

                                    if (ActivityCompat.checkSelfPermission(
                                            this@MainActivity,
                                            android.Manifest.permission.POST_NOTIFICATIONS
                                        ) == PackageManager.PERMISSION_GRANTED
                                    ) {
                                        val notificationManager = NotificationManagerCompat.from(this@MainActivity)
                                        notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
                                    } else {
                                        ActivityCompat.requestPermissions(
                                            this@MainActivity,
                                            arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                                            1
                                        )
                                    }

                                } else {
                                    Toast.makeText(this@MainActivity, "Ошибка при добавлении", Toast.LENGTH_SHORT).show()
                                }
                            }

                            override fun onFailure(call: Call<Task>, t: Throwable) {
                                Toast.makeText(this@MainActivity, "Ошибка сети: ${t.message}", Toast.LENGTH_SHORT).show()
                            }
                        })
                } else {
                    Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
                }
            }
            builder.setNegativeButton("Отмена", null)
            builder.show()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    "task_channel",
                    "Уведомления задач",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Уведомления о добавлении задач"
                }

                val notificationManager: NotificationManager =
                    getSystemService(NotificationManager::class.java)
                notificationManager.createNotificationChannel(channel)
            }
        }
    }

    private fun loadTasks() {
        apiService.getTasks().enqueue(object : Callback<List<Task>> {
            override fun onResponse(call: Call<List<Task>>, response: Response<List<Task>>) {
                if (response.isSuccessful && response.body() != null) {
                    val tasks = response.body()!!
                    adapter.updateData(tasks)

                } else {
                    Toast.makeText(this@MainActivity, "Ошибка загрузки данных", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<Task>>, t: Throwable) {
                Toast.makeText(this@MainActivity, "Ошибка подключения: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}
