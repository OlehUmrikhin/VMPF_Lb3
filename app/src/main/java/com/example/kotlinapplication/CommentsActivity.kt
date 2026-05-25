package com.example.kotlinapplication

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class CommentsActivity : AppCompatActivity() {

    private lateinit var apiService: ExpressApiService
    private lateinit var commentAdapter: CommentAdapter

    private var postId: Int = -1
    private var authToken: String = ""
    private var currentUser: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_comments)

        postId = intent.getIntExtra("POST_ID", -1)
        authToken = intent.getStringExtra("TOKEN") ?: ""
        currentUser = intent.getStringExtra("USERNAME") ?: ""

        val retrofit = Retrofit.Builder()
            .baseUrl("http://10.0.2.2:3000")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        apiService = retrofit.create(ExpressApiService::class.java)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewComments)
        recyclerView.layoutManager = LinearLayoutManager(this)

        commentAdapter = CommentAdapter(emptyList(), currentUser) { comment ->
            confirmDeleteComment(comment.id)
        }
        recyclerView.adapter = commentAdapter

        val btnSend = findViewById<Button>(R.id.btnSendComment)
        val etNewComment = findViewById<EditText>(R.id.etNewComment)

        btnSend.setOnClickListener {
            val text = etNewComment.text.toString().trim()
            if (text.isNotEmpty()) {
                addComment(text)
                etNewComment.text.clear()
            }
        }

        loadComments()
    }

    private fun loadComments() {
        lifecycleScope.launch {
            try {
                val response = apiService.getComments(postId)
                if (response.isSuccessful && response.body() != null) {
                    commentAdapter.updateComments(response.body()!!)
                }
            } catch (e: Exception) {
                Toast.makeText(this@CommentsActivity, "Помилка мережі", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun addComment(text: String) {
        lifecycleScope.launch {
            try {
                val request = CommentRequest(author = currentUser, text = text)
                val response = apiService.addComment(postId, request)
                if (response.isSuccessful) {
                    loadComments() // Оновлюємо список після додавання
                }
            } catch (e: Exception) {
                Toast.makeText(this@CommentsActivity, "Помилка відправки", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun confirmDeleteComment(commentId: Int) {
        AlertDialog.Builder(this)
            .setTitle("Видалити?")
            .setMessage("Ви впевнені?")
            .setPositiveButton("Так") { _, _ -> deleteComment(commentId) }
            .setNegativeButton("Ні", null)
            .show()
    }

    private fun deleteComment(commentId: Int) {
        lifecycleScope.launch {
            try {
                val response = apiService.deleteComment(authToken, commentId)
                if (response.isSuccessful) {
                    loadComments()
                } else {
                    Toast.makeText(this@CommentsActivity, "Немає прав", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@CommentsActivity, "Помилка мережі", Toast.LENGTH_SHORT).show()
            }
        }
    }
}