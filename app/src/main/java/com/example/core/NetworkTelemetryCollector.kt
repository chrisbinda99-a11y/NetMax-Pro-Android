// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Tiktakticus

package com.example.core

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import java.net.Inet4Address

data class NetworkTelemetrySnapshot(
    val transportLabel: String = "Offline",
    val isCellular: Boolean = false,
    val isWifi: Boolean = false,
    val isVpnActiveInOs: Boolean = false,
    val interfaceName: String = "–",
    val interfaceMtu: Int? = null,
    val downstreamMbps: Int? = null,
    val upstreamMbps: Int? = null,
    val signalStrengthDbm: Int? = null,
    val gatewayAddress: String = "–",
    val dnsServers: List<String> = emptyList(),
    val isIgnoringBatteryOptimizations: Boolean = false
)

/**
 * Collects real Android system networking & Anti-Doze Guard status exclusively
 * via standard ConnectivityManager and PowerManager APIs (no fake tweaks).
 */
class NetworkTelemetryCollector(private val context: Context) {

    fun collect(): NetworkTelemetrySnapshot {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager

        val isIgnoringDoze = runCatching {
            pm?.isIgnoringBatteryOptimizations(context.packageName) ?: false
        }.getOrDefault(false)

        if (cm == null) {
            return NetworkTelemetrySnapshot(isIgnoringBatteryOptimizations = isIgnoringDoze)
        }

        val activeNetwork = cm.activeNetwork
        val caps = activeNetwork?.let { cm.getNetworkCapabilities(it) }
        val linkProps = activeNetwork?.let { cm.getLinkProperties(it) }

        val allNetworksVpnActive = runCatching {
            cm.allNetworks.any { net ->
                cm.getNetworkCapabilities(net)?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true
            }
        }.getOrDefault(caps?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true)

        // Pick underlying physical network if active network is the VPN itself
        val physicalNetwork = if (caps?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true) {
            runCatching {
                cm.allNetworks.firstOrNull { net ->
                    val c = cm.getNetworkCapabilities(net)
                    c != null && !c.hasTransport(NetworkCapabilities.TRANSPORT_VPN) &&
                        c.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                }
            }.getOrNull() ?: activeNetwork
        } else {
            activeNetwork
        }

        val physCaps = physicalNetwork?.let { cm.getNetworkCapabilities(it) } ?: caps
        val physProps = physicalNetwork?.let { cm.getLinkProperties(it) } ?: linkProps

        val isWifi = physCaps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val isCellular = physCaps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
        val isEthernet = physCaps?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true

        val transportLabel = when {
            isWifi -> "WLAN (Wi-Fi)"
            isCellular -> {
                val downMbps = (physCaps?.linkDownstreamBandwidthKbps ?: 0) / 1000
                if (downMbps >= 100) "Mobilfunk (5G / LTE+)" else "Mobilfunk (4G/LTE)"
            }
            isEthernet -> "Ethernet"
            physCaps != null -> "Verbunden"
            else -> "Offline"
        }

        val mtu = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            physProps?.mtu?.takeIf { it > 0 }
        } else {
            null
        }

        val signalDbm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            physCaps?.signalStrength?.takeIf { it != NetworkCapabilities.SIGNAL_STRENGTH_UNSPECIFIED && it < 0 }
        } else {
            null
        }

        val downMbps = physCaps?.linkDownstreamBandwidthKbps?.takeIf { it > 0 }?.let { it / 1000 }
        val upMbps = physCaps?.linkUpstreamBandwidthKbps?.takeIf { it > 0 }?.let { it / 1000 }

        val gateway = physProps?.routes
            ?.firstOrNull { it.isDefaultRoute && it.gateway != null }
            ?.gateway?.hostAddress
            ?: physProps?.routes?.firstOrNull { it.gateway is Inet4Address }?.gateway?.hostAddress
            ?: "–"

        val dns = physProps?.dnsServers?.mapNotNull { it.hostAddress }.orEmpty()

        return NetworkTelemetrySnapshot(
            transportLabel = transportLabel,
            isCellular = isCellular,
            isWifi = isWifi,
            isVpnActiveInOs = allNetworksVpnActive,
            interfaceName = physProps?.interfaceName ?: "–",
            interfaceMtu = mtu,
            downstreamMbps = downMbps,
            upstreamMbps = upMbps,
            signalStrengthDbm = signalDbm,
            gatewayAddress = gateway,
            dnsServers = dns,
            isIgnoringBatteryOptimizations = isIgnoringDoze
        )
    }

    fun openBatteryOptimizationSettings(): Boolean {
        return try {
            val intent = Intent(
                Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            try {
                val fallback = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(fallback)
                true
            } catch (_: Exception) {
                false
            }
        }
    }

    fun openAndroidVpnSettings(): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_VPN_SETTINGS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
