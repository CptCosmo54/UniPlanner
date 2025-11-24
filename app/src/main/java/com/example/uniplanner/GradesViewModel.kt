package com.example.uniplanner
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import java.util.UUID
import kotlinx.serialization.Serializable
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

@Serializable
data class SubjectGrade(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val partialCount: Int,
    val passMin: Double,
    val partials: MutableList<Double?> = mutableListOf()
) {
    init {
        if (partials.size != partialCount) {
            partials.clear()
            repeat(partialCount) { partials.add(null) }
        }
    }

    fun average(): Double {
        val valid = partials.filterNotNull()
        return if (valid.isEmpty()) 0.0 else valid.average()
    }

    fun isPassed(): Boolean = average() >= passMin
}

class GradesViewModel(private val store: UniPlannerDataStore) : ViewModel() {

    val subjects = mutableStateListOf<SubjectGrade>()

    init {
        viewModelScope.launch {
            store.subjectsFlow.collect { saved ->
                subjects.clear()
                subjects.addAll(saved)
            }
        }
    }

    fun addSubject(name: String, partialCount: Int, passMin: Double) {
        val subject = SubjectGrade(
            name = name,
            partialCount = partialCount,
            passMin = passMin,
            partials = MutableList(partialCount) { null }
        )
        subjects.add(subject)
        persist()
    }

    fun updatePartial(subjectId: String, index: Int, value: Double?) {
        val sIndex = subjects.indexOfFirst { it.id == subjectId }
        if (sIndex != -1) {
            val s = subjects[sIndex]
            if (index in 0 until s.partialCount) {
                s.partials[index] = value
                subjects[sIndex] = s.copy(partials = s.partials) // refresca UI
                persist()
            }
        }
    }

    fun deleteSubject(subjectId: String) {
        val index = subjects.indexOfFirst { it.id == subjectId }
        if (index != -1) {
            subjects.removeAt(index)
            persist()
        }
    }

    private fun persist() {
        viewModelScope.launch {
            store.saveSubjects(subjects.toList())
        }
    }
}
