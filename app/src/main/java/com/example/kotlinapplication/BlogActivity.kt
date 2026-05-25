package com.example.kotlinapplication

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import android.content.Intent
import android.text.Editable
import android.text.TextWatcher

class BlogActivity : AppCompatActivity() {

    private lateinit var apiService: ExpressApiService
    private lateinit var postAdapter: PostAdapter
    private var isFirstLoad = true
    private var authToken: String = ""
    private var currentUser: String = ""
    private var allPostsList: List<Post> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_blog)
        authToken = intent.getStringExtra("TOKEN") ?: ""
        currentUser = intent.getStringExtra("USERNAME") ?: ""

        val retrofit = Retrofit.Builder()
            .baseUrl("http://10.0.2.2:3000")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        apiService = retrofit.create(ExpressApiService::class.java)

        val recyclerViewPosts = findViewById<RecyclerView>(R.id.recyclerViewPosts)
        recyclerViewPosts.layoutManager = LinearLayoutManager(this)
        postAdapter = PostAdapter(emptyList(), currentUser,
            onEditClick = { post -> showPostDialog(post) },
            onDeleteClick = { post -> deletePost(post.id) },
            onCommentsClick = { post ->
                val intent = Intent(this@BlogActivity, CommentsActivity::class.java)
                intent.putExtra("POST_ID", post.id)
                intent.putExtra("TOKEN", authToken)
                intent.putExtra("USERNAME", currentUser)
                startActivity(intent)
            }
        )
        recyclerViewPosts.adapter = postAdapter

        val btnAddPost = findViewById<Button>(R.id.btnAddPost)
        btnAddPost.setOnClickListener { showPostDialog(null) }
        val spinnerCategory = findViewById<Spinner>(R.id.spinnerCategory)
        val categories = arrayOf("Всі категорії", "Node.js", "Express", "React")

        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategory.adapter = spinnerAdapter

        spinnerCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (isFirstLoad) { isFirstLoad = false; return }
                val selectedCategory = categories[position]
                loadPosts(if (selectedCategory == "Всі категорії") null else selectedCategory)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        val etSearch = findViewById<EditText>(R.id.etSearch)
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().lowercase()

                val filteredList = allPostsList.filter {
                    it.title.lowercase().contains(query)
                }
                postAdapter.updatePosts(filteredList)
            }
        })

        loadPosts(null)
    }

    private fun loadPosts(category: String?) {
        lifecycleScope.launch {
            try {
                val response = apiService.getPosts(category)
                if (response.isSuccessful && response.body() != null) {

                    allPostsList = response.body()!!
                    postAdapter.updatePosts(allPostsList)

                }
            } catch (e: Exception) {
                Toast.makeText(this@BlogActivity, "Помилка завантаження", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showPostDialog(post: Post?) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 40, 50, 10)
        }

        val etTitle = EditText(this).apply { hint = "Заголовок"; setText(post?.title) }
        val etContent = EditText(this).apply { hint = "Текст статті"; setText(post?.content) }
        val etCategory = EditText(this).apply { hint = "Категорія"; setText(post?.category ?: "Node.js") }

        layout.addView(etTitle)
        layout.addView(etContent)
        layout.addView(etCategory)

        val title = if (post == null) "Створити пост" else "Редагувати пост"

        AlertDialog.Builder(this)
            .setTitle(title)
            .setView(layout)
            .setPositiveButton("Зберегти") { _, _ ->
                val request = PostRequest(
                    title = etTitle.text.toString(),
                    content = etContent.text.toString(),
                    category = etCategory.text.toString(),
                    author = post?.author ?: currentUser
                )

                lifecycleScope.launch {
                    try {
                        val response = if (post == null) {
                            apiService.createPost(authToken, request)
                        } else {
                            apiService.updatePost(authToken, post.id, request)
                        }

                        if (response.isSuccessful) {
                            Toast.makeText(this@BlogActivity, "Збережено!", Toast.LENGTH_SHORT).show()
                            loadPosts(null)
                        } else {
                            Toast.makeText(this@BlogActivity, "Помилка (можливо немає прав)", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(this@BlogActivity, "Помилка мережі", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Скасувати", null)
            .show()
    }

    private fun deletePost(postId: Int) {
        AlertDialog.Builder(this)
            .setTitle("Підтвердження")
            .setMessage("Ви дійсно хочете видалити цей пост?")
            .setPositiveButton("Видалити") { _, _ ->
                lifecycleScope.launch {
                    try {
                        val response = apiService.deletePost(authToken, postId)
                        if (response.isSuccessful) {
                            Toast.makeText(this@BlogActivity, "Видалено!", Toast.LENGTH_SHORT).show()
                            loadPosts(null)
                        } else {
                            Toast.makeText(this@BlogActivity, "Немає прав для видалення", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(this@BlogActivity, "Помилка мережі", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Скасувати", null)
            .show()
    }
}