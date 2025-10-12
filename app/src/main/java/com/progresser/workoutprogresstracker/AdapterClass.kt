package com.progresser.workoutprogresstracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class AdapterClass(private val cardList: ArrayList<DataClass>) :
    RecyclerView.Adapter<AdapterClass.ViewHolderClass>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolderClass {
        val itemView =
            LayoutInflater.from(parent.context).inflate(R.layout.wod_card, parent, false)
        return ViewHolderClass(itemView)
    }

    override fun getItemCount(): Int {
        return cardList.size
    }

    override fun onBindViewHolder(holder: ViewHolderClass, position: Int) {
        val currentItem = cardList[position]
        holder.getTitle.text = currentItem.title

        // 🔥 Use Glide to load images from Firestore URLs
        Glide.with(holder.itemView.context)
            .load(currentItem.image1Url)
            .into(holder.getImage1)

        Glide.with(holder.itemView.context)
            .load(currentItem.image2Url)
            .into(holder.getImage2)
    }

    class ViewHolderClass(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val getImage1: ImageView = itemView.findViewById(R.id.image1)
        val getImage2: ImageView = itemView.findViewById(R.id.image2)
        val getTitle: TextView = itemView.findViewById(R.id.cardTitle)
    }
}
