package com.liuziqi.a202305100203.diarybook

import android.app.AlertDialog
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.liuziqi.a202305100203.diarybook.viewmodel.DiaryViewModel
import com.liuziqi.a202305100203.diarybook.viewmodel.DiaryViewModelFactory

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: DiaryViewModel
    private lateinit var adapter: DiaryAdapter
    private lateinit var rvDiaries: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var fabAdd: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setupViewModel()
        setupViews()
        setupRecyclerView()
        setupObservers()
        setupSearch()
    }

    private fun setupViewModel() {
        val diaryDao = DiaryDatabase.getDatabase(this).diaryDao()
        val repository = DiaryRepository(diaryDao)
        val factory = DiaryViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[DiaryViewModel::class.java]
    }

    private fun setupViews() {
        rvDiaries = findViewById(R.id.rvDiaries)
        tvEmpty = findViewById(R.id.tvEmpty)
        fabAdd = findViewById(R.id.fabAdd)

        fabAdd.setOnClickListener {
            val intent = Intent(this, AddDiaryActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupRecyclerView() {
        adapter = DiaryAdapter(
            onItemClick = { diary ->
                // 点击查看详情（可选功能）
                showDiaryDetail(diary)
            },
            onItemDelete = { diary ->
                // 左滑删除
                showDeleteDialog(diary)
            }
        )

        rvDiaries.layoutManager = LinearLayoutManager(this)
        rvDiaries.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.diaries.observe(this) { diaries ->
            adapter.updateData(diaries)
            if (diaries.isEmpty()) {
                tvEmpty.visibility = View.VISIBLE
                rvDiaries.visibility = View.GONE
            } else {
                tvEmpty.visibility = View.GONE
                rvDiaries.visibility = View.VISIBLE
            }
        }
    }

    private fun setupSearch() {
        val etSearch = findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etSearch)
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                viewModel.setSearchQuery(s.toString())
            }
        })
    }

    private fun showDiaryDetail(diary: DiaryEntity) {
        // 可选：实现查看详情功能
        val intent = Intent(this, AddDiaryActivity::class.java).apply {
            putExtra("diary_id", diary.id)
        }
        startActivity(intent)
    }

    private fun showDeleteDialog(diary: DiaryEntity) {
        AlertDialog.Builder(this)
            .setTitle("删除日记")
            .setMessage("确定删除这篇日记吗？")
            .setPositiveButton("删除") { _, _ ->
                viewModel.delete(diary)
            }
            .setNegativeButton("取消", null)
            .show()
    }
}