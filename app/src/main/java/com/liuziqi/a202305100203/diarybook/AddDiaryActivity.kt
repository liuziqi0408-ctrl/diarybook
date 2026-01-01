package com.liuziqi.a202305100203.diarybook

import android.app.AlertDialog
import android.os.Bundle
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.liuziqi.a202305100203.diarybook.viewmodel.DiaryViewModel
import com.liuziqi.a202305100203.diarybook.viewmodel.DiaryViewModelFactory

class AddDiaryActivity : AppCompatActivity() {

    private lateinit var viewModel: DiaryViewModel
    private lateinit var etTitle: TextInputEditText
    private lateinit var etContent: TextInputEditText
    private lateinit var fabSave: FloatingActionButton

    private var diaryId: Int = -1
    private var hasUnsavedChanges = false

    private var originalCreatedAt: Long = System.currentTimeMillis()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_diary)

        setupViewModel()
        setupViews()
        setupBackPressHandler()
        loadDiaryData()

        // 监听文本变化
        setupTextChangeListeners()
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
            checkUnsavedChangesAndExit()
        }

        fabSave.setOnClickListener {
            saveDiary()
        }
    }

    private fun setupTextChangeListeners() {
        val textWatcher = object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                hasUnsavedChanges = true
            }
        }

        etTitle.addTextChangedListener(textWatcher)
        etContent.addTextChangedListener(textWatcher)
    }

    private fun setupBackPressHandler() {
        // 使用新的 OnBackPressedCallback API
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                checkUnsavedChangesAndExit()
            }
        })
    }

    private fun loadDiaryData() {
        diaryId = intent.getIntExtra("diary_id", -1)
        if (diaryId != -1) {
            // 编辑现有日记
            viewModel.diaries.observe(this) { diaries ->
                diaries.find { it.id == diaryId }?.let { diary ->
                    etTitle.setText(diary.title)
                    etContent.setText(diary.content)
                    originalCreatedAt = diary.createdAt
                    hasUnsavedChanges = false  // 初始加载时没有未保存的更改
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

        val currentTime = System.currentTimeMillis()

        val diary = if (diaryId != -1) {
            DiaryEntity(
                id = diaryId,
                title = title,
                content = content,
                createdAt = originalCreatedAt,  // 使用原始创建时间
                updatedAt = currentTime          // 更新修改时间
            )
        } else {
            DiaryEntity(
                title = title,
                content = content,
                createdAt = currentTime,
                updatedAt = currentTime
            )
        }

        if (diaryId != -1) {
            viewModel.update(diary)
            Toast.makeText(this, "日记已更新", Toast.LENGTH_SHORT).show()
        } else {
            viewModel.insert(diary)
            Toast.makeText(this, "日记已保存", Toast.LENGTH_SHORT).show()
        }

        hasUnsavedChanges = false
        finish()
    }

    private fun checkUnsavedChangesAndExit() {
        if (hasUnsavedChanges) {
            showSaveDialog()
        } else {
            finish()
        }
    }

    private fun showSaveDialog() {
        AlertDialog.Builder(this)
            .setTitle("保存日记")
            .setMessage("是否保存当前日记？")
            .setPositiveButton("保存") { _, _ ->
                saveDiary()
            }
            .setNegativeButton("不保存") { _, _ ->
                finish()
            }
            .setNeutralButton("取消", null)
            .show()
    }

    // 简单的文本变化监听器
    private inner class SimpleTextWatcher(
        private val onTextChanged: () -> Unit
    ) : android.text.TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        override fun afterTextChanged(s: android.text.Editable?) {
            onTextChanged()
        }
    }
}