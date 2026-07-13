package com.vinz.appfirewall.ui.picker

import android.app.Application
import android.content.pm.PackageManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vinz.appfirewall.data.PrefsManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AppInfo(
    val packageName: String,
    val appName: String
)

class AppPickerViewModel(application: Application) : AndroidViewModel(application) {

    val prefs = PrefsManager(application)

    private val _apps = MutableStateFlow<List<AppInfo>>(emptyList())
    val apps: StateFlow<List<AppInfo>> = _apps.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _selectedPackages = MutableStateFlow<Set<String>>(emptySet())
    val selectedPackages: StateFlow<Set<String>> = _selectedPackages.asStateFlow()

    private var allApps: List<AppInfo> = emptyList()

    init {
        _selectedPackages.value = prefs.targetPackages
        loadApps()
    }

    private fun loadApps() {
        viewModelScope.launch(Dispatchers.IO) {
            val pm = getApplication<Application>().packageManager
            // ponytail: no flags — GET_META_DATA loads unused manifest XML for every
            // app and thrashes GC while scrolling the picker.
            val installedApps = pm.getInstalledApplications(0)

            // ponytail: include system apps; only exclude self (would loop the VPN tunnel)
            val ownPackage = getApplication<Application>().packageName
            allApps = installedApps
                .filter { it.packageName != ownPackage }
                .map { appInfo ->
                    AppInfo(
                        packageName = appInfo.packageName,
                        appName = pm.getApplicationLabel(appInfo).toString()
                    )
                }
                .sortedBy { it.appName.lowercase() }

            _apps.value = allApps
            _isLoading.value = false
        }
    }

    private var searchJob: kotlinx.coroutines.Job? = null

    fun updateSearch(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        searchJob = viewModelScope.launch(Dispatchers.Default) {
            val filtered = if (query.isBlank()) {
                allApps
            } else {
                allApps.filter {
                    it.appName.contains(query, ignoreCase = true) ||
                            it.packageName.contains(query, ignoreCase = true)
                }
            }
            _apps.value = filtered
        }
    }

    fun toggleApp(app: AppInfo) {
        val current = _selectedPackages.value
        val next = if (app.packageName in current) current - app.packageName else current + app.packageName
        _selectedPackages.value = next
        val nameMap = _selectedNames.value
        _selectedNames.value = if (app.packageName in current) nameMap - app.packageName
        else nameMap + (app.packageName to app.appName)
        persistSelection()
    }

    fun selectAll() {
        _selectedPackages.value = allApps.mapTo(HashSet(allApps.size)) { it.packageName }
        _selectedNames.value = allApps.associate { it.packageName to it.appName }
        persistSelection()
    }

    fun unselectAll() {
        _selectedPackages.value = emptySet()
        _selectedNames.value = emptyMap()
        persistSelection()
    }

    private val _selectedNames = MutableStateFlow<Map<String, String>>(prefs.targetAppNames)

    // Batched write: single SharedPreferences round-trip, no per-app read-modify-write.
    // Cheap enough for the UI thread even at 500+ apps (one Set + one Map serialization).
    private fun persistSelection() {
        prefs.targetPackages = _selectedPackages.value
        prefs.targetAppNames = _selectedNames.value
    }

    fun isSelected(packageName: String): Boolean {
        return packageName in _selectedPackages.value
    }
}
