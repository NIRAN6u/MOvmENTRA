package com.example.core.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class NetworkTransport(val label: String) {
  WIFI("Wi-Fi"),
  CELLULAR("Cellular"),
  ETHERNET("Ethernet"),
  OTHER("Connected"),
  NONE("Offline"),
}

data class NetworkState(
  val isOnline: Boolean = false,
  val isValidated: Boolean = false,
  val isMetered: Boolean = false,
  val transport: NetworkTransport = NetworkTransport.NONE,
  val reconnectedEventId: Long = 0L,
  val lastUpdatedMillis: Long = System.currentTimeMillis(),
) {
  val statusLabel: String
    get() = when {
      !isOnline -> "Offline"
      !isValidated -> "No Internet"
      isMetered && transport == NetworkTransport.CELLULAR -> "Online · Metered"
      else -> "Online · ${transport.label}"
    }
}

/**
 * Lifecycle-safe reactive connectivity observer backed by Android ConnectivityManager.
 * Verifies NET_CAPABILITY_INTERNET and NET_CAPABILITY_VALIDATED to avoid captive-portal false positives.
 */
class NetworkMonitor(context: Context) {
  private val connectivityManager =
    context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

  private val _state = MutableStateFlow(readCurrentState(previousOnline = false, prevEventId = 0L))
  val state: StateFlow<NetworkState> = _state.asStateFlow()

  private var registered = false

  private val callback = object : ConnectivityManager.NetworkCallback() {
    override fun onAvailable(network: Network) = refresh()
    override fun onLost(network: Network) = refresh()
    override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
      refresh()
    }
  }

  fun start() {
    if (registered) return
    runCatching {
      connectivityManager.registerDefaultNetworkCallback(callback)
      registered = true
    }
    refresh()
  }

  fun stop() {
    if (!registered) return
    runCatching { connectivityManager.unregisterNetworkCallback(callback) }
    registered = false
  }

  fun refresh() {
    val prev = _state.value
    _state.value = readCurrentState(
      previousOnline = prev.isOnline && prev.isValidated,
      prevEventId = prev.reconnectedEventId,
    )
  }

  private fun readCurrentState(previousOnline: Boolean, prevEventId: Long): NetworkState {
    val active = connectivityManager.activeNetwork
    val caps = active?.let { connectivityManager.getNetworkCapabilities(it) }
    if (caps == null) {
      return NetworkState(
        isOnline = false,
        isValidated = false,
        isMetered = false,
        transport = NetworkTransport.NONE,
        reconnectedEventId = prevEventId,
      )
    }

    val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    val isValidated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    val isMetered = !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
    val transport = when {
      caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkTransport.WIFI
      caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkTransport.CELLULAR
      caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> NetworkTransport.ETHERNET
      else -> NetworkTransport.OTHER
    }

    val nowOnline = hasInternet && isValidated
    val reconnectedId = if (!previousOnline && nowOnline) prevEventId + 1L else prevEventId

    return NetworkState(
      isOnline = hasInternet,
      isValidated = isValidated,
      isMetered = isMetered,
      transport = if (hasInternet) transport else NetworkTransport.NONE,
      reconnectedEventId = reconnectedId,
    )
  }
}
