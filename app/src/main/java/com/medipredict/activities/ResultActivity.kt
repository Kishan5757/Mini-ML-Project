package com.medipredict.activities
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.medipredict.R
import com.medipredict.databinding.ActivityResultBinding
import com.medipredict.models.PredictionResponse
import com.medipredict.network.ApiClient
import com.medipredict.network.PredictionRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * ResultActivity — displays the ML prediction result including:
 * - Disease name + confidence bar
 * - Medicine recommendations
 * - Diet suggestions
 * - Precaution tips
 *
 * Shows a Lottie loading animation while the API call is in progress.
 * Shows a friendly error state if the API call fails.
 */
class ResultActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultBinding
    private var symptoms: List<String> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        symptoms = intent.getStringArrayListExtra(EXTRA_SYMPTOMS) ?: emptyList()

        binding.btnHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        binding.btnNewPrediction.setOnClickListener {
            startActivity(Intent(this, SymptomActivity::class.java))
            finish()
        }

        binding.btnRetry.setOnClickListener {
            callPredictionApi()
        }

        callPredictionApi()
    }

    // ─── API call ────────────────────────────────────────────────────────────

    private fun callPredictionApi() {
        showLoading()

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.apiService.predict(PredictionRequest(symptoms))
                }
                showResult(response)
            } catch (e: Exception) {
                showError(e.message ?: "Unknown error")
            }
        }
    }

    // ─── View state helpers ───────────────────────────────────────────────────

    private fun showLoading() {
        binding.layoutLoading.visibility = View.VISIBLE
        binding.layoutResult.visibility  = View.GONE
        binding.layoutError.visibility   = View.GONE
        binding.lottieLoading.playAnimation()
    }

    private fun showResult(response: PredictionResponse) {
        binding.layoutLoading.visibility = View.GONE
        binding.layoutResult.visibility  = View.VISIBLE
        binding.layoutError.visibility   = View.GONE
        binding.lottieLoading.cancelAnimation()

        // Disease name
        binding.tvDiseaseName.text = response.disease

        // Confidence bar (0–100)
        val pct = (response.confidence * 100).toInt().coerceIn(0, 100)
        binding.progressConfidence.progress = pct
        binding.tvConfidence.text = getString(R.string.confidence_pct, pct)

        // Confidence label + colour
        val (labelText, labelColor) = when {
            pct >= 75 -> Pair("High Confidence",   getColor(R.color.confidence_high))
            pct >= 50 -> Pair("Medium Confidence", getColor(R.color.confidence_medium))
            else      -> Pair("Low Confidence",    getColor(R.color.confidence_low))
        }
        binding.tvConfidenceLabel.text = labelText
        binding.tvConfidenceLabel.setTextColor(labelColor)

        // Populate bullet lists
        populateBulletList(binding.layoutMedicines,   response.medicines)
        populateBulletList(binding.layoutDiet,        response.diet)
        populateBulletList(binding.layoutPrecautions, response.precautions)

        // Animate result card in
        binding.layoutResult.alpha = 0f
        binding.layoutResult.animate().alpha(1f).setDuration(400).start()
    }

    private fun showError(message: String) {
        binding.layoutLoading.visibility = View.GONE
        binding.layoutResult.visibility  = View.GONE
        binding.layoutError.visibility   = View.VISIBLE
        binding.lottieLoading.cancelAnimation()

        binding.tvErrorDesc.text = when {
            message.contains("Unable to resolve host") ||
            message.contains("timeout", ignoreCase = true) ->
                getString(R.string.no_internet)
            else ->
                "Error: $message\n\nMake sure the backend server is running."
        }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    /**
     * Inflates item_bullet.xml rows and adds them to the given parent container.
     */
    private fun populateBulletList(container: android.widget.LinearLayout, items: List<String>) {
        container.removeAllViews()
        val inflater = LayoutInflater.from(this)
        items.forEach { item ->
            val row = inflater.inflate(R.layout.item_bullet, container, false)
            row.findViewById<TextView>(R.id.tvItem).text = item
            container.addView(row)
        }
    }

    companion object {
        const val EXTRA_SYMPTOMS = "extra_symptoms"
    }
}
