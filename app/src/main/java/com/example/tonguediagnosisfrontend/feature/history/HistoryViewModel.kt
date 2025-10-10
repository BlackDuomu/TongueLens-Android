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
import com.example.tonguediagnosisfrontend.net.LocalImageStore
import java.io.File

data class HistoryUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val reports: List<ReportDTO> = emptyList(),
    // Map from tongueImageId -> remote objectUrl
    val imageUrls: Map<Long, String> = emptyMap(),
    // Map from tongueImageId -> local absolute path
    val localPaths: Map<Long, String> = emptyMap()
)

class HistoryViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = ReportRepository(app)
    private val tongueRepo = TongueRepository(app)
    private val localStore = LocalImageStore(app)

    private val _ui = MutableStateFlow(HistoryUiState())
    val ui = _ui.asStateFlow()

    fun load() {
        _ui.value = _ui.value.copy(loading = true, error = null)
        viewModelScope.launch {
            try {
                val page = repo.listReports(0, 20)
                val reports = page.content

                val distinctIds = reports.map { it.tongueImageId }.distinct()

                // Load local paths and validate existence
                val localPairs = mutableListOf<Pair<Long, String>>()
                val missingIds = mutableListOf<Long>()
                for (id in distinctIds) {
                    val p = localStore.getPath(id)
                    if (p != null) {
                        val f = File(p)
                        if (f.exists()) {
                            localPairs += id to p
                        } else {
                            // Clean up stale mapping
                            localStore.remove(id)
                            missingIds += id
                        }
                    } else {
                        missingIds += id
                    }
                }
                val localMap = localPairs.toMap()

                // Only fetch remote URLs for those without local files
                val remotePairs = missingIds.map { id ->
                    async {
                        runCatching { id to tongueRepo.getImage(id).objectUrl }.getOrNull()
                    }
                }.awaitAll().filterNotNull()
                val urlMap = remotePairs.toMap()

                _ui.value = HistoryUiState(
                    loading = false,
                    reports = reports,
                    imageUrls = urlMap,
                    localPaths = localMap
                )
            } catch (e: Throwable) {
                _ui.value = HistoryUiState(loading = false, error = e.message)
            }
        }
    }
}
