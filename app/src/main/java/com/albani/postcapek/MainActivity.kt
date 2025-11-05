package com.albani.postcapek

import androidx.activity.result.PickVisualMediaRequest // <--- INI BENAR
import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
// import androidx.activity.result.PickVisualMedia  // <-- INI DIHAPUS
import androidx.activity.result.contract.ActivityResultContracts // <-- INI DIPAKAI
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.util.UUID

// import com.albani.postcapek.R // <-- INI DIHAPUS, INI BIANG KEROKNYA

// INI SEMUA IMPORT YANG BENAR
import com.albani.postcapek.StoryModel
import com.albani.postcapek.StoryAdapter
import com.albani.postcapek.PostModel
import com.albani.postcapek.PostAdapter
import com.albani.postcapek.PostActionListener

class MainActivity : AppCompatActivity(), PostActionListener {

    private lateinit var rvStories: RecyclerView
    private lateinit var storyAdapter: StoryAdapter

    private lateinit var rvPosts: RecyclerView
    private lateinit var postAdapter: PostAdapter
    private val postDataList = mutableListOf<PostModel>()

    private lateinit var fabAddPost: FloatingActionButton

    // Variabel untuk pengambil gambar
    private var tempSelectedImageUri: Uri? = null
    private var dialogImageView: ImageView? = null

    private val pickMedia = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            tempSelectedImageUri = uri
            dialogImageView?.setImageURI(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main) // Ini akan otomatis benar setelah import R dihapus

        // --- Inisialisasi Story RecyclerView ---
        rvStories = findViewById(R.id.rv_stories) // Ini juga akan benar
        rvStories.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        val storyData = ArrayList<StoryModel>()
        storyData.add(StoryModel("intan_dwi", R.drawable.profil1))
        storyData.add(StoryModel("minda_04", R.drawable.profil2))
        storyData.add(StoryModel("rubi_community", R.drawable.profil3))
        storyData.add(StoryModel("rizka", R.drawable.profil4))
        storyData.add(StoryModel("amel", R.drawable.profil5))
        storyData.add(StoryModel("dwi", R.drawable.profil1))
        storyData.add(StoryModel("mixzel", R.drawable.profil2))


        storyAdapter = StoryAdapter(storyData)
        rvStories.adapter = storyAdapter

        // --- Inisialisasi Post RecyclerView (Feed) ---
        rvPosts = findViewById(R.id.rv_posts) // Ini juga akan benar
        rvPosts.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        // Dummy data (sesuai PostModel baru)
        postDataList.add(PostModel(UUID.randomUUID().toString(), "intan_dwi", R.drawable.profil1, "Liburan ke pantai", postImageResId = R.drawable.post1))
        postDataList.add(PostModel(UUID.randomUUID().toString(), "minda_04", R.drawable.profil2, "Hari yang menyenangkan!", postImageResId = R.drawable.post2))
        postDataList.add(PostModel(UUID.randomUUID().toString(), "rubi_community", R.drawable.profil3, "Edukasi anak SD ❤️", postImageResId = R.drawable.post3))

        postAdapter = PostAdapter(postDataList, this)
        rvPosts.adapter = postAdapter

        // --- Floating Action Button ---
        fabAddPost = findViewById(R.id.fab_add_post) // Ini juga akan benar
        fabAddPost.setOnClickListener {
            showAddEditPostDialog(null)
        }
    }

    // --- Implementasi dari PostActionListener ---
    override fun onEditPost(post: PostModel) {
        showAddEditPostDialog(post)
    }

    override fun onDeletePost(post: PostModel) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Post")
            .setMessage("Anda yakin ingin menghapus post ini?")
            .setPositiveButton("Hapus") { _, _ ->
                postAdapter.deletePost(post)
                Toast.makeText(this, "Post berhasil dihapus", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // --- Fungsi Dialog Tambah/Edit Post ---
    private fun showAddEditPostDialog(postToEdit: PostModel?) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_edit_post, null)

        val etUsername = dialogView.findViewById<EditText>(R.id.et_dialog_username)
        val etCaption = dialogView.findViewById<EditText>(R.id.et_dialog_caption)
        val ivSelectedImage = dialogView.findViewById<ImageView>(R.id.iv_dialog_selected_image)
        val btnAddImage = dialogView.findViewById<Button>(R.id.btn_dialog_add_image)
        val btnSimpan = dialogView.findViewById<Button>(R.id.btn_dialog_simpan)
        val btnBatal = dialogView.findViewById<Button>(R.id.btn_dialog_batal)

        dialogImageView = ivSelectedImage
        tempSelectedImageUri = null
        val isEditMode = (postToEdit != null)

        if (isEditMode) {
            etUsername.setText(postToEdit!!.username)
            etCaption.setText(postToEdit.caption)
            if (postToEdit.postImageUri != null) {
                ivSelectedImage.setImageURI(postToEdit.postImageUri)
                tempSelectedImageUri = postToEdit.postImageUri
            } else if (postToEdit.postImageResId != null) {
                ivSelectedImage.setImageResource(postToEdit.postImageResId)
            } else {
                ivSelectedImage.setImageResource(R.drawable.post_image_placeholder)
            }
        } else {
            ivSelectedImage.setImageResource(R.drawable.post_image_placeholder)
        }

        btnAddImage.setOnClickListener {
            // INI DIA PERBAIKAN KEDUA
            pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle(if (isEditMode) "Edit Post" else "Buat Post Baru")
            .setView(dialogView)
            .create()

        btnSimpan.setOnClickListener {
            val username = etUsername.text.toString()
            val caption = etCaption.text.toString()

            if (username.isBlank() || caption.isBlank()) {
                Toast.makeText(this, "Username dan caption wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!isEditMode && tempSelectedImageUri == null) {
                Toast.makeText(this, "Pilih gambar dulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (isEditMode) {
                val updatedPost = postToEdit!!.copy(
                    username = username,
                    caption = caption,
                    postImageUri = tempSelectedImageUri ?: postToEdit.postImageUri,
                    postImageResId = if (tempSelectedImageUri != null) null else postToEdit.postImageResId
                )
                postAdapter.updatePost(updatedPost)
                Toast.makeText(this, "Post diperbarui", Toast.LENGTH_SHORT).show()
            } else {
                val newPost = PostModel(
                    id = UUID.randomUUID().toString(),
                    username = username,
                    profileImageResId = R.drawable.profil1,
                    caption = caption,
                    postImageResId = null,
                    postImageUri = tempSelectedImageUri
                )
                postAdapter.addPost(newPost)
                Toast.makeText(this, "Post berhasil dibuat", Toast.LENGTH_SHORT).show()
            }
            dialog.dismiss()
        }

        btnBatal.setOnClickListener {
            dialog.dismiss()
        }

        dialog.setOnDismissListener {
            dialogImageView = null
            tempSelectedImageUri = null
        }
        dialog.show()
    }
}