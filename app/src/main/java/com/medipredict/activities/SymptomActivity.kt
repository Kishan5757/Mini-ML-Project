package com.medipredict.activities

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.medipredict.R
import com.medipredict.adapters.SymptomAdapter
import com.medipredict.databinding.ActivitySymptomBinding
import com.medipredict.models.Symptom
import com.medipredict.utils.SymptomData

/**
 * SymptomActivity — lets the user search and select symptoms.
 * Filters by category tab and free-text search.
 * Requires at least 3 symptoms before enabling the Analyze button.
 */
class SymptomActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySymptomBinding
    private lateinit var adapter: SymptomAdapter

    private val allSymptoms: List<Symptom> = SymptomData.getAllSymptoms()
    private var filteredSymptoms: MutableList<Symptom> = allSymptoms.toMutableList()
    private var activeCategory = "All"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySymptomBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        setupCategoryTabs()
        setupSearch()
        setupAnalyzeButton()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }

    private fun setupRecyclerView() {
        adapter = SymptomAdapter(filteredSymptoms) { updateSelectionCount() }
        binding.rvSymptoms.layoutManager = LinearLayoutManager(this)
        binding.rvSymptoms.adapter = adapter
    }

    private fun setupCategoryTabs() {
        val categories = listOf("All") + SymptomData.getCategories()
        categories.forEach { cat ->
            val chip = Chip(this).apply {
                text = cat
                isCheckable = true
                isChecked = cat == "All"
                setChipBackgroundColorResource(
                    if (cat == "All") R.color.primary else R.color.chip_bg
                )
                setTextColor(
                    if (cat == "All") getColor(R.color.white) else getColor(R.color.chip_text)
                )
                chipStrokeWidth = 1f
                setChipStrokeColorResource(R.color.chip_stroke)
            }
            chip.setOnClickListener {
                activeCategory = cat
                refreshChipStyles(categories)
                applyFilters()
            }
            binding.chipGroupCategories.addView(chip)
        }
    }

    private fun refreshChipStyles(categories: List<String>) {
        for (i in 0 until binding.chipGroupCategories.childCount) {
            val chip = binding.chipGroupCategories.getChildAt(i) as? Chip ?: continue
            val isActive = chip.text == activeCategory
            chip.setChipBackgroundColorResource(if (isActive) R.color.primary else R.color.chip_bg)
            chip.setTextColor(if (isActive) getColor(R.color.white) else getColor(R.color.chip_text))
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                applyFilters()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun applyFilters() {
        val query = binding.etSearch.text.toString().trim().lowercase()
        filteredSymptoms.clear()
        filteredSymptoms.addAll(
            allSymptoms.filter { symptom ->
                val matchesCategory = activeCategory == "All" || symptom.category == activeCategory
                val matchesQuery = query.isEmpty() || symptom.name.lowercase().contains(query)
                matchesCategory && matchesQuery
            }
        )
        adapter.notifyDataSetChanged()
    }

    private fun setupAnalyzeButton() {
        binding.btnAnalyze.setOnClickListener {
            val selected = allSymptoms.filter { it.isSelected }.map { it.name }
            if (selected.size < 3) {
                Toast.makeText(this, getString(R.string.select_at_least), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val intent = Intent(this, ResultActivity::class.java)
            intent.putStringArrayListExtra(ResultActivity.EXTRA_SYMPTOMS, ArrayList(selected))
            startActivity(intent)
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }
    }

    private fun updateSelectionCount() {
        val count = allSymptoms.count { it.isSelected }
        binding.tvSelectedCount.text = "$count selected"
        binding.btnAnalyze.isEnabled = count >= 3
    }
}
