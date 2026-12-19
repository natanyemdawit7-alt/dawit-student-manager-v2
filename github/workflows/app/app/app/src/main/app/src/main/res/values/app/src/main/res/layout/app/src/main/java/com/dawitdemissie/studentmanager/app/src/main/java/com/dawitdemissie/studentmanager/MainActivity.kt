package com.dawitdemissie.studentmanager

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class MainActivity : AppCompatActivity() {

    private val students = mutableListOf<Student>()
    private lateinit var storageFile: File

    private lateinit var etId: EditText
    private lateinit var etName: EditText
    private lateinit var etGrade: EditText
    private lateinit var etSearch: EditText
    private lateinit var tvList: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        storageFile = File(filesDir, "students_app.json")

        etId = findViewById(R.id.etId)
        etName = findViewById(R.id.etName)
        etGrade = findViewById(R.id.etGrade)
        etSearch = findViewById(R.id.etSearch)
        tvList = findViewById(R.id.tvList)

        val btnAdd: Button = findViewById(R.id.btnAdd)
        val btnDelete: Button = findViewById(R.id.btnDelete)
        val btnSort: Button = findViewById(R.id.btnSort)

        loadStudents()
        renderList()

        btnAdd.setOnClickListener {
            val id = etId.text.toString().trim()
            val name = etName.text.toString().trim()
            val grade = etGrade.text.toString().trim()

            if (id.isEmpty() || name.isEmpty() || grade.isEmpty()) {
                Toast.makeText(this, "Fill ID, Name, and Grade", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val index = students.indexOfFirst { it.id.equals(id, ignoreCase = true) }
            val student = Student(id, name, grade)
            if (index >= 0) {
                students[index] = student
                Toast.makeText(this, "Updated", Toast.LENGTH_SHORT).show()
            } else {
                students.add(student)
                Toast.makeText(this, "Added", Toast.LENGTH_SHORT).show()
            }

            saveStudents()
            renderList()
            clearInputs()
        }

        btnDelete.setOnClickListener {
            val id = etId.text.toString().trim()
            if (id.isEmpty()) {
                Toast.makeText(this, "Enter ID to delete", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val removed = students.removeAll { it.id.equals(id, ignoreCase = true) }
            if (removed) {
                saveStudents()
                renderList()
                clearInputs()
                Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Student not found", Toast.LENGTH_SHORT).show()
            }
        }

        btnSort.setOnClickListener {
            students.sortBy { it.name.lowercase() }
            saveStudents()
            renderList()
        }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                renderList(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun clearInputs() {
        etId.text.clear()
        etName.text.clear()
        etGrade.text.clear()
    }

    private fun renderList(query: String = "") {
        val q = query.trim().lowercase()
        val filtered = if (q.isEmpty()) {
            students
        } else {
            students.filter {
                it.id.lowercase().contains(q) || it.name.lowercase().contains(q)
            }
        }

        if (filtered.isEmpty()) {
            tvList.text = "No students found."
            return
        }

        tvList.text = filtered.joinToString("\n") {
            "• [${it.id}] ${it.name} — Grade ${it.grade}"
        }
    }

    private fun saveStudents() {
        val arr = JSONArray()
        for (s in students) {
            val obj = JSONObject()
            obj.put("id", s.id)
            obj.put("name", s.name)
            obj.put("grade", s.grade)
            arr.put(obj)
        }
        storageFile.writeText(arr.toString())
    }

    private fun loadStudents() {
        students.clear()
        if (!storageFile.exists()) return
        try {
            val arr = JSONArray(storageFile.readText())
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                students.add(
                    Student(
                        id = obj.optString("id"),
                        name = obj.optString("name"),
                        grade = obj.optString("grade")
                    )
                )
            }
        } catch (_: Exception) {
        }
    }
}
