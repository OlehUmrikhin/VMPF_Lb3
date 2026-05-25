package com.example.kotlinapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CommentAdapter(
    private var comments: List<Comment>,
    private val currentUsername: String,
    private val onDeleteClick: (Comment) -> Unit
) : RecyclerView.Adapter<CommentAdapter.CommentViewHolder>() {

    class CommentViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCommentAuthor: TextView = view.findViewById(R.id.tvCommentAuthor)
        val tvCommentText: TextView = view.findViewById(R.id.tvCommentText)
        val btnDeleteComment: TextView = view.findViewById(R.id.btnDeleteComment)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_comment, parent, false)
        return CommentViewHolder(view)
    }

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        val comment = comments[position]
        holder.tvCommentAuthor.text = "${comment.author} • ${comment.date}"
        holder.tvCommentText.text = comment.text

        if (comment.author == currentUsername) {
            holder.btnDeleteComment.visibility = View.VISIBLE
        } else {
            holder.btnDeleteComment.visibility = View.GONE
        }

        holder.btnDeleteComment.setOnClickListener { onDeleteClick(comment) }
    }

    override fun getItemCount(): Int = comments.size

    fun updateComments(newComments: List<Comment>) {
        comments = newComments
        notifyDataSetChanged()
    }
}