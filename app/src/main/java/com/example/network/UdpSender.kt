package com.example.network

import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress

object UdpSender {
    private const val TAG = "UdpSender"
    private var socket: DatagramSocket? = null

    private val _logs = MutableSharedFlow<String>(replay = 1, extraBufferCapacity = 100)
    val logs: SharedFlow<String> = _logs

    fun sendCommand(ip: String, port: Int, command: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (socket == null || socket?.isClosed == true) {
                    socket = DatagramSocket()
                }
                
                if (ip.isBlank()) {
                    _logs.emit("Error: Empty PC IP address")
                    return@launch
                }
                
                val address = InetAddress.getByName(ip.trim())
                val buffer = command.toByteArray()
                val packet = DatagramPacket(buffer, buffer.size, address, port)
                
                socket?.send(packet)
                _logs.emit("UDP ➜ $command")
                Log.d(TAG, "Sent raw UDP: $command")
            } catch (e: Exception) {
                Log.e(TAG, "Error sending UDP pack: ${e.message}", e)
                _logs.emit("Error ➜ ${e.message ?: "Socket Send Failed"}")
            }
        }
    }
    
    fun close() {
        socket?.close()
        socket = null
    }
}
