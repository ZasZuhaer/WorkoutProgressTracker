package com.progresser.workoutprogresstracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AdapterClass(private val cardList: ArrayList<DataClass>): RecyclerView.Adapter<AdapterClass.ViewHolderClass>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolderClass {
        val itemView = LayoutInflater.from(parent.context).inflate(R.layout.wod_card, parent, false)
        return ViewHolderClass(itemView)
    }

    override fun getItemCount(): Int {
        return cardList.size
    }

    override fun onBindViewHolder(holder: ViewHolderClass, position: Int) {
        val currentItem = cardList[position]
        holder.getImage1.setImageResource(currentItem.dataImage1)
        holder.getImage2.setImageResource(currentItem.dataImage2)
        holder.getTitle.text = currentItem.dataCardTitle
    }

    class ViewHolderClass(itemView: View): RecyclerView.ViewHolder(itemView) {
        val getImage1:ImageView = itemView.findViewById(R.id.image1)
        val getImage2:ImageView = itemView.findViewById(R.id.image2)
        val getTitle:TextView = itemView.findViewById(R.id.cardTitle)

    }
}
