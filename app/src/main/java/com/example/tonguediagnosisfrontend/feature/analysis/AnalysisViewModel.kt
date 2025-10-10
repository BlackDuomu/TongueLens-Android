package com.example.tonguediagnosisfrontend.feature.analysis

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tonguediagnosisfrontend.net.UploadResultDTO
import com.example.tonguediagnosisfrontend.net.ReportDTO
import com.example.tonguediagnosisfrontend.repo.ReportRepository
import com.example.tonguediagnosisfrontend.repo.TongueRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import com.example.tonguediagnosisfrontend.net.LocalImageStore

data class AnalysisUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val step: String? = null,
    val uploaded: UploadResultDTO? = null,
    val report: ReportDTO? = null
)

class AnalysisViewModel(app: Application) : AndroidViewModel(app) {
    private val tongueRepo = TongueRepository(app)
    private val reportRepo = ReportRepository(app)
    private val localImageStore = LocalImageStore(app)

    private val _ui = MutableStateFlow(AnalysisUiState())
    val ui = _ui.asStateFlow()

    fun analyzeFrom(imagePath: String) {
        _ui.value = AnalysisUiState(loading = true, error = null, step = "正在上传")
        viewModelScope.launch {
            try {
                val file = File(imagePath)
                val upload = tongueRepo.upload(file)
                // Save mapping from backend image ID to local file path for history display
                localImageStore.savePath(upload.id, file.absolutePath)

                _ui.value = _ui.value.copy(step = "正在分析", uploaded = upload)
                val report = reportRepo.analyze(upload.id)
                _ui.value = AnalysisUiState(loading = false, uploaded = upload, report = report)
            } catch (e: Throwable) {
                _ui.value = AnalysisUiState(loading = false, error = e.message)
            }
        }
    }
}
