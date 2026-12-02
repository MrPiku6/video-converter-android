package com.videoconverter.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object NetworkMonitor {
    private const val TAG = "NetworkMonitor"

    private val _isConnected = MutableStateFlow(true)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private var isMonitoringStarted = false

    fun startMonitoring(context: Context) {
        if (isMonitoringStarted) {
            checkAndUpdateConnection(context)
            return
        }
        isMonitoringStarted = true

        val appContext = context.applicationContext
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        if (cm == null) {
            _isConnected.value = true
            return
        }

        _isConnected.value = checkInternetConnection(cm)

        val networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                val online = checkInternetConnection(cm)
                Log.d(TAG, "Network available: $online")
                _isConnected.value = online
            }

            override fun onLost(network: Network) {
                val online = checkInternetConnection(cm)
                Log.d(TAG, "Network lost, remaining online: $online")
                _isConnected.value = online
            }

            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                val online = checkInternetConnection(cm)
                _isConnected.value = online
            }

            override fun onUnavailable() {
                _isConnected.value = false
            }
        }

        try {
            cm.registerDefaultNetworkCallback(networkCallback)
        } catch (e: Throwable) {
            try {
                val request = NetworkRequest.Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .build()
                cm.registerNetworkCallback(request, networkCallback)
            } catch (ex: Throwable) {
                Log.e(TAG, "Network callback registration failed", ex)
            }
        }

        try {
            val filter = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(c: Context?, intent: Intent?) {
                    val online = checkInternetConnection(cm)
                    _isConnected.value = online
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                appContext.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
            } else {
                appContext.registerReceiver(receiver, filter)
            }
        } catch (e: Throwable) {
            Log.w(TAG, "BroadcastReceiver registration failed", e)
        }
    }

    fun checkAndUpdateConnection(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val online = checkInternetConnection(cm)
        _isConnected.value = online
        return online
    }

    fun isNetworkConnected(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        return checkInternetConnection(cm)
    }

    private fun checkInternetConnection(cm: ConnectivityManager): Boolean {
        val activeNetwork = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(activeNetwork) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
