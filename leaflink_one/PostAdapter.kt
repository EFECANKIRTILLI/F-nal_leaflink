package msku.ceng.madlab.leaflink_one

import com.bumptech.glide.Glide
import android.view.View
import android.view.ViewGroup
import android.view.LayoutInflater
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PostAdapter(private val postList: List<Post>) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    class PostViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val userTv: TextView = view.findViewById(R.id.tv_post_user)
        val titleTv: TextView = view.findViewById(R.id.tv_post_title)
        val descTv: TextView = view.findViewById(R.id.tv_post_desc)
        val imageView: ImageView = view.findViewById(R.id.iv_post_image)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = postList[position]
        holder.userTv.text = post.userName
        holder.titleTv.text = post.plantName
        holder.descTv.text = post.description

        // Resmi Glide kütüphanesi ile yüklüyoruz
        if (!post.imageUrl.isNullOrEmpty()) {
            Glide.with(holder.itemView.context)
                .load(post.imageUrl)
                .into(holder.imageView)
        }
    }

    override fun getItemCount() = postList.size
}