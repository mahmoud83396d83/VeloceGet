package com.example.ui

import android.app.Application
import android.os.Environment
import android.util.Log
import android.webkit.URLUtil
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File

enum class DownloadFilter(val title: String) {
    ALL("All Files"),
    DOWNLOADING("Active"),
    COMPLETED("Completed"),
    PAUSED("Paused"),
    FAILED("Failed"),
    AUDIO("Audio MP3")
}

enum class VideoQuality(val label: String, val badge: String, val estBitrate: String) {
    UHD_1080P("1080p Ultra HD", "FHD", "8.5 Mbps"),
    HD_720P("720p HD", "HD", "4.2 Mbps"),
    SD_480P("480p SD (Data Saver)", "SD", "1.8 Mbps"),
    AUDIO_MP3("Audio Only (MP3 320kbps)", "MP3", "320 kbps")
}

data class WebVideoSnip(
    val title: String,
    val videoUrl: String,
    val resolution: String,
    val mimeType: String
)

class DownloadViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = DownloadRepository(application, database.downloadDao())

    val rawDownloads: StateFlow<List<DownloadEntity>> = repository.allDownloads
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _inputUrl = MutableStateFlow("")
    val inputUrl: StateFlow<String> = _inputUrl.asStateFlow()

    private val _analyzerState = MutableStateFlow<AnalyzerState>(AnalyzerState.Idle)
    val analyzerState: StateFlow<AnalyzerState> = _analyzerState.asStateFlow()

    private val _selectedTab = MutableStateFlow(0) // 0: Downloader, 1: Browser, 2: History, 3: Settings
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    // Search and Filter states
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedFilter = MutableStateFlow(DownloadFilter.ALL)
    val selectedFilter: StateFlow<DownloadFilter> = _selectedFilter.asStateFlow()

    // Quality selection
    private val _selectedQuality = MutableStateFlow(VideoQuality.HD_720P)
    val selectedQuality: StateFlow<VideoQuality> = _selectedQuality.asStateFlow()

    // In-App Video Player active state
    private val _playingVideo = MutableStateFlow<DownloadEntity?>(null)
    val playingVideo: StateFlow<DownloadEntity?> = _playingVideo.asStateFlow()

    // Turbo & App Settings
    private val _isTurboEnabled = MutableStateFlow(true)
    val isTurboEnabled: StateFlow<Boolean> = _isTurboEnabled.asStateFlow()

    private val _isWifiOnly = MutableStateFlow(false)
    val isWifiOnly: StateFlow<Boolean> = _isWifiOnly.asStateFlow()

    private val _autoPlayOnComplete = MutableStateFlow(true)
    val autoPlayOnComplete: StateFlow<Boolean> = _autoPlayOnComplete.asStateFlow()

    // In-App Web Browser State
    private val _browserUrl = MutableStateFlow("https://commondatastorage.googleapis.com")
    val browserUrl: StateFlow<String> = _browserUrl.asStateFlow()

    private val _detectedWebVideos = MutableStateFlow<List<WebVideoSnip>>(
        listOf(
            WebVideoSnip("Big Buck Bunny 1080p", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4", "1080p", "video/mp4"),
            WebVideoSnip("Tears of Steel SciFi", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4", "720p", "video/mp4"),
            WebVideoSnip("For Bigger Blazes 4K", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4", "1080p", "video/mp4")
        )
    )
    val detectedWebVideos: StateFlow<List<WebVideoSnip>> = _detectedWebVideos.asStateFlow()

    // Filtered Downloads Flow
    val filteredDownloads: StateFlow<List<DownloadEntity>> = combine(
        rawDownloads, searchQuery, selectedFilter
    ) { list, query, filter ->
        list.filter { item ->
            val matchesQuery = query.isBlank() || item.fileName.contains(query, ignoreCase = true) || item.url.contains(query, ignoreCase = true)
            val matchesFilter = when (filter) {
                DownloadFilter.ALL -> true
                DownloadFilter.DOWNLOADING -> item.status == "DOWNLOADING" || item.status == "PENDING"
                DownloadFilter.COMPLETED -> item.status == "COMPLETED"
                DownloadFilter.PAUSED -> item.status == "PAUSED"
                DownloadFilter.FAILED -> item.status == "FAILED"
                DownloadFilter.AUDIO -> item.fileName.endsWith(".mp3", ignoreCase = true) || item.mimeType?.contains("audio", ignoreCase = true) == true
            }
            matchesQuery && matchesFilter
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _downloadCompletionEvent = MutableSharedFlow<DownloadEntity>(extraBufferCapacity = 5)
    val downloadCompletionEvent: SharedFlow<DownloadEntity> = _downloadCompletionEvent.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.resetInterruptedDownloads()
        }

        viewModelScope.launch {
            var previousCompletedIds: Set<Int>? = null
            rawDownloads.collect { list ->
                val currentCompleted = list.filter { it.status == "COMPLETED" }
                val currentCompletedIds = currentCompleted.map { it.id }.toSet()
                if (previousCompletedIds != null) {
                    val newlyCompleted = currentCompleted.filter { it.id !in previousCompletedIds!! }
                    newlyCompleted.forEach { completedItem ->
                        _downloadCompletionEvent.emit(completedItem)
                    }
                }
                previousCompletedIds = currentCompletedIds
            }
        }
    }

    fun handleSharedLink(link: String) {
        if (link.isNotBlank() && URLUtil.isValidUrl(link)) {
            setInputUrl(link)
            _selectedTab.value = 0
        }
    }

    fun setInputUrl(url: String) {
        _inputUrl.value = url
        if (url.isBlank()) {
            _analyzerState.value = AnalyzerState.Idle
        } else if (URLUtil.isValidUrl(url)) {
            analyzeUrl(url)
        } else {
            _analyzerState.value = AnalyzerState.Error("Invalid URL format")
        }
    }

    fun selectTab(tab: Int) {
        _selectedTab.value = tab
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilter(filter: DownloadFilter) {
        _selectedFilter.value = filter
    }

    fun setQuality(quality: VideoQuality) {
        _selectedQuality.value = quality
    }

    fun setPlayingVideo(video: DownloadEntity?) {
        _playingVideo.value = video
    }

    fun toggleTurbo() {
        _isTurboEnabled.value = !_isTurboEnabled.value
    }

    fun toggleWifiOnly() {
        _isWifiOnly.value = !_isWifiOnly.value
    }

    fun toggleAutoPlay() {
        _autoPlayOnComplete.value = !_autoPlayOnComplete.value
    }

    fun setBrowserUrl(url: String) {
        _browserUrl.value = url
    }

    private fun analyzeUrl(url: String) {
        _analyzerState.value = AnalyzerState.Analyzing
        viewModelScope.launch {
            val metadata = repository.fetchUrlMetadata(url)
            if (metadata != null) {
                _analyzerState.value = AnalyzerState.Success(metadata)
            } else {
                _analyzerState.value = AnalyzerState.Error("Could not retrieve file details. You can still force download if it's a direct media stream!")
            }
        }
    }

    fun startNewDownload(url: String, customName: String? = null) {
        viewModelScope.launch {
            val metadata = (analyzerState.value as? AnalyzerState.Success)?.metadata
            val selectedQ = selectedQuality.value
            val isAudioOnly = selectedQ == VideoQuality.AUDIO_MP3
            
            var rawName = customName ?: metadata?.fileName ?: "video_${System.currentTimeMillis()}.mp4"
            if (isAudioOnly && !rawName.endsWith(".mp3", ignoreCase = true)) {
                rawName = rawName.substringBeforeLast(".") + ".mp3"
            }

            val totalSize = metadata?.contentLength ?: -1L
            val contentType = if (isAudioOnly) "audio/mp3" else (metadata?.contentType ?: "video/mp4")
            
            val moviesDir = getApplication<Application>().getExternalFilesDir(
                if (isAudioOnly) Environment.DIRECTORY_MUSIC else Environment.DIRECTORY_MOVIES
            )
            val file = File(moviesDir, rawName)
            
            val download = DownloadEntity(
                url = url,
                fileName = rawName,
                filePath = file.absolutePath,
                totalBytes = totalSize,
                downloadedBytes = 0,
                status = "PENDING",
                downloadSpeed = 0,
                mimeType = contentType,
                thumbnailUrl = null
            )
            
            val insertedId = repository.insert(download).toInt()
            repository.startDownload(insertedId, viewModelScope)
            
            // Switch to History tab (2)
            _selectedTab.value = 2
            _inputUrl.value = ""
            _analyzerState.value = AnalyzerState.Idle
        }
    }

    fun pauseOrResumeDownload(download: DownloadEntity) {
        if (download.status == "DOWNLOADING") {
            repository.cancelDownload(download.id)
            viewModelScope.launch {
                val updated = download.copy(status = "PAUSED", downloadSpeed = 0)
                repository.update(updated)
            }
        } else {
            repository.startDownload(download.id, viewModelScope)
        }
    }

    fun deleteDownload(id: Int) {
        viewModelScope.launch {
            repository.cancelDownload(id)
            repository.delete(id)
        }
    }

    fun clearAllCompleted() {
        viewModelScope.launch {
            val list = rawDownloads.value
            list.filter { it.status == "COMPLETED" }.forEach {
                repository.delete(it.id)
            }
        }
    }

    fun pauseAllActive() {
        viewModelScope.launch {
            val list = rawDownloads.value
            list.filter { it.status == "DOWNLOADING" }.forEach {
                repository.cancelDownload(it.id)
                repository.update(it.copy(status = "PAUSED", downloadSpeed = 0))
            }
        }
    }

    fun resumeAllPaused() {
        viewModelScope.launch {
            val list = rawDownloads.value
            list.filter { it.status == "PAUSED" || it.status == "FAILED" }.forEach {
                repository.startDownload(it.id, viewModelScope)
            }
        }
    }
}

sealed class AnalyzerState {
    object Idle : AnalyzerState()
    object Analyzing : AnalyzerState()
    data class Success(val metadata: UrlMetadata) : AnalyzerState()
    data class Error(val message: String) : AnalyzerState()
}
