package com.example.tonguediagnosisfrontend.feature.history

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tonguediagnosisfrontend.net.ReportDTO
import com.example.tonguediagnosisfrontend.repo.ReportRepository
import com.example.tonguediagnosisfrontend.repo.TongueRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HistoryUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val reports: List<ReportDTO> = emptyList(),
    // Map from tongueImageId -> objectUrl
    val imageUrls: Map<Long, String> = emptyMap()
)

class HistoryViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = ReportRepository(app)
    private val tongueRepo = TongueRepository(app)

    private val _ui = MutableStateFlow(HistoryUiState())
    val ui = _ui.asStateFlow()

    fun load() {
        _ui.value = _ui.value.copy(loading = true, error = null)
        viewModelScope.launch {
            try {
                val page = repo.listReports(0, 20)
                val reports = page.content

                // Try to fetch original image URLs in parallel; failures per item are tolerated
                val distinctIds = reports.map { it.tongueImageId }.distinct()
                val pairs = distinctIds.map { id ->
                    async {
                        runCatching { id to tongueRepo.getImage(id).objectUrl }.getOrNull()
                    }
                }.awaitAll().filterNotNull()
                val urlMap = pairs.toMap()

                _ui.value = HistoryUiState(
                    loading = false,
                    reports = reports,
                    imageUrls = urlMap
                )
            } catch (e: Throwable) {
                _ui.value = HistoryUiState(loading = false, error = e.message)
            }
        }
    }
}
