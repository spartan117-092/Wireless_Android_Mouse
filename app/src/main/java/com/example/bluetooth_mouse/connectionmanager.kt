package com.example.bluetooth_mouse

import android.content.Context
import android.net.wifi.WifiManager
import android.text.format.Formatter
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress

class ConnectionManager(private val context: Context) {

    companion object {
        private const val SERVER_PORT = 5051
    }

    private var socket: DatagramSocket? = null
    private var serverAddress: InetAddress? = null

    init {
        initializeConnection()
    }

    private fun initializeConnection() {

        try {

            val wifiManager =
                context.applicationContext
                    .getSystemService(Context.WIFI_SERVICE) as WifiManager

            // Gateway IP = PC hotspot IP
            val gatewayInt = wifiManager.dhcpInfo.gateway

            val gatewayIp =
                Formatter.formatIpAddress(gatewayInt)
            Log.d(
                "CONNECTION_MANAGER",
                "Detected Gateway IP: $gatewayIp"
            )

            serverAddress = InetAddress.getByName(gatewayIp)

            socket = DatagramSocket()

        } catch (e: Exception) {

            Log.e(
                "CONNECTION_MANAGER",
                "Connection initialization failed",
                e
            )
        }
    }

    fun sendMotionData(dX: Int, dY: Int) {

        CoroutineScope(Dispatchers.IO).launch {

            try {

                val message = "$dX,$dY"

                val data = message.toByteArray()

                val packet = DatagramPacket(
                    data,
                    data.size,
                    serverAddress,
                    SERVER_PORT
                )
                Log.d("UDP_SEND", "Sending: $dX,$dY")

                socket?.send(packet)

            } catch (e: Exception) {

                Log.e(
                    "CONNECTION_MANAGER",
                    "Failed to send packet",
                    e
                )
            }
        }
    }

    fun closeConnection() {

        try {

            socket?.close()

        } catch (e: Exception) {

            Log.e(
                "CONNECTION_MANAGER",
                "Failed to close socket",
                e
            )
        }
    }
}