package com.medipredict.models

/**
 * Symptom — represents a single selectable symptom item in the list.
 *
 * @param name      Display name shown to the user.
 * @param category  Category used for the tab filter (e.g. "Respiratory").
 * @param isSelected Whether the user has checked this symptom.
 */
data class Symptom(
    val name: String,
    val category: String,
    var isSelected: Boolean = false
)
