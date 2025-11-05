package com.albani.postcapek

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import com.albani.postcapek.R
import com.albani.postcapek.PostModel

// INTERFACE-NYA HARUS ADA DI SINI
interface PostActionListener {
    fun onEditPost(post: PostModel)
    fun onDeletePost(post: PostModel)
}

// CLASS ADAPTER-NYA (TANPA 'private')
class PostAdapter(
    private val postList: MutableList<PostModel>,
    private val listener: PostActionListener
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    class PostViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val profileImage: de.hdodenhof.circleimageview.CircleImageView = itemView.findViewById(R.id.iv_profile_post)
        val username: TextView = itemView.findViewById(R.id.tv_username_post)
        val postImage: ImageView = itemView.findViewById(R.id.iv_post_image)
        val caption: TextView = itemView.findViewById(R.id.tv_caption_post)
        val menuButton: ImageView = itemView.findViewById(R.id.iv_menu_post)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = postList[position]
        holder.username.text = post.username
        holder.profileImage.setImageResource(post.profileImageResId)
        holder.caption.text = post.caption

        // Logika gambar (penting!)
        if (post.postImageUri != null) {
            holder.postImage.setImageURI(post.postImageUri)
        } else if (post.postImageResId != null) {
            holder.postImage.setImageResource(post.postImageResId)
        } else {
            holder.postImage.setImageResource(R.drawable.post_image_placeholder)
        }

        holder.menuButton.setOnClickListener {
            showPopupMenu(it, post)
        }
    }

    override fun getItemCount(): Int = postList.size

    // Fungsi PopUp Menu
    private fun showPopupMenu(view: View, post: PostModel) {
        val popup = PopupMenu(view.context, view)
        popup.menuInflater.inflate(R.menu.post_menu, popup.menu)
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_edit -> {
                    listener.onEditPost(post)
                    true
                }
                R.id.action_delete -> {
                    listener.onDeletePost(post)
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    // Fungsi helper (add, update, delete)
    fun addPost(post: PostModel) {
        postList.add(0, post)
        notifyItemInserted(0)
        notifyItemRangeChanged(0, postList.size)
    }

    fun updatePost(updatedPost: PostModel) {
        val index = postList.indexOfFirst { it.id == updatedPost.id }
        if (index != -1) {
            postList[index] = updatedPost
            notifyItemChanged(index)
        }
    }

    fun deletePost(deletedPost: PostModel) {
        val index = postList.indexOfFirst { it.id == deletedPost.id }
        if (index != -1) {
            postList.removeAt(index)
            notifyItemRemoved(index)
            notifyItemRangeChanged(index, postList.size)
        }
    }
}