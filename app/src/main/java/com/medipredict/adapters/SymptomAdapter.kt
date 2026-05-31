package com.medipredict.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.medipredict.databinding.ItemSymptomBinding
import com.medipredict.models.Symptom

/**
 * SymptomAdapter — binds Symptom items to item_symptom.xml rows.
 * Toggling a row flips isSelected and notifies the host Activity via [onSelectionChanged].
 */
class SymptomAdapter(
    private val symptoms: List<Symptom>,
    private val onSelectionChanged: () -> Unit
) : RecyclerView.Adapter<SymptomAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemSymptomBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(symptom: Symptom) {
            binding.tvSymptomName.text = symptom.name
            binding.tvCategory.text    = symptom.category
            binding.cbSymptom.isChecked = symptom.isSelected

            // Highlight selected card
            binding.cardSymptom.setCardBackgroundColor(
                if (symptom.isSelected)
                    itemView.context.getColor(com.medipredict.R.color.primary_light)
                else
                    itemView.context.getColor(com.medipredict.R.color.bg_card)
            )

            binding.root.setOnClickListener {
                symptom.isSelected = !symptom.isSelected
                notifyItemChanged(adapterPosition)
                onSelectionChanged()
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSymptomBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) =
        holder.bind(symptoms[position])

    override fun getItemCount(): Int = symptoms.size
}
