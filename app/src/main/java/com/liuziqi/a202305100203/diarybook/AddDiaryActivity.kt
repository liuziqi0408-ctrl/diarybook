package com.liuziqi.a202305100203.diarybook

import android.app.AlertDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.liuziqi.a202305100203.diarybook.viewmodel.DiaryViewModel
import com.liuziqi.a202305100203.diarybook.viewmodel.DiaryViewModelFactory
import java.util.Date

class AddDiaryActivity : AppCompatActivity() {

    private lateinit var viewModel: DiaryViewModel
    private lateinit var etTitle: TextInputEditText
    private lateinit var etContent: TextInputEditText
    private lateinit var fabSave: FloatingActionButton

    private var diaryId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_diary)

        setupViewModel()
        setupViews()
        loadDiaryData()
    }

    private fun setupViewModel() {
        val diaryDao = DiaryDatabase.getDatabase(this).diaryDao()
        val repository = DiaryRepository(diaryDao)
        val factory = DiaryViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[DiaryViewModel::class.java]
    }

    private fun setupViews() {
        etTitle = findViewById(R.id.etTitle)
        etContent = findViewById(R.id.etContent)
        fabSave = findViewById(R.id.fabSave)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar).setNavigationOnClickListener {
            onBackPressed()
        }

        fabSave.setOnClickListener {
            saveDiary()
        }
    }

    private fun loadDiaryData() {
        diaryId = intent.getIntExtra("diary_id", -1)
        if (diaryId != -1) {
            // 编辑现有日记
            viewModel.diaries.observe(this) { diaries ->
                diaries.find { it.id == diaryId }?.let { diary ->
                    etTitle.setText(diary.title)
                    etContent.setText(diary.content)
                }
            }
        }
    }

    private fun saveDiary() {
        val title = etTitle.text.toString().trim()
        val content = etContent.text.toString().trim()

        if (title.isEmpty()) {
            etTitle.error = "请输入标题"
            return
        }

        if (content.isEmpty()) {
            etContent.error = "请输入内容"
            return
        }

        val diary = if (diaryId != -1) {
            DiaryEntity(
                id = diaryId,
                title = title,
                content = content,
                updatedAt = Date()
            )
        } else {
            DiaryEntity(
                title = title,
                content = content
            )
        }

        if (diaryId != -1) {
            viewModel.update(diary)
            Toast.makeText(this, "日记已更新", Toast.LENGTH_SHORT).show()
        } else {
            viewModel.insert(diary)
            Toast.makeText(this, "日记已保存", Toast.LENGTH_SHORT).show()
        }

        finish()
    }

    override fun onBackPressed() {
        val title = etTitle.text.toString().trim()
        val content = etContent.text.toString().trim()

        if (title.isNotEmpty() || content.isNotEmpty()) {
            AlertDialog.Builder(this)
                .setTitle("保存日记")
                .setMessage("是否保存当前日记？")
                .setPositiveButton("保存") { _, _ ->
                    saveDiary()
                }
                .setNegativeButton("不保存") { _, _ ->
                    super.onBackPressed()
                }
                .setNeutralButton("取消", null)
                .show()
        } else {
            super.onBackPressed()
        }
    }
}