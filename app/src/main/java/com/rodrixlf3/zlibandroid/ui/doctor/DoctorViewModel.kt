package com.rodrixlf3.zlibandroid.ui.doctor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rodrixlf3.zlibandroid.AppContainer
import com.rodrixlf3.zlibandroid.data.remote.DEFAULT_DOMAIN
import com.rodrixlf3.zlibandroid.data.remote.DomainProbe
import com.rodrixlf3.zlibandroid.data.remote.normalizeDomain
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DoctorViewModel(private val container: AppContainer) : ViewModel() {

    private val client = container.eapiClient

    val customDomain = MutableStateFlow("")

    private val _probes = MutableStateFlow<List<DomainProbe>>(emptyList())
    val probes: StateFlow<List<DomainProbe>> = _probes

    val busy = MutableStateFlow(false)

    fun candidates(): List<String> {
        val custom = customDomain.value.trim()
        return (listOf(DEFAULT_DOMAIN, client.domain) +
            if (custom.isNotEmpty()) listOf(normalizeDomain(custom)) else emptyList())
            .distinct()
    }

    fun probeAll() {
        if (busy.value) return
        busy.value = true
        viewModelScope.launch {
            _probes.value = candidates().map { client.probeDomain(it) }
            busy.value = false
        }
    }

    fun useDomain(probe: DomainProbe) {
        val session = client.session ?: return
        client.domain = probe.domain
        container.sessionStore.save(probe.domain, session)
    }
}
