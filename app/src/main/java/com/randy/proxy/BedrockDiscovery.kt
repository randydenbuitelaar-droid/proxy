
package com.randy.proxy

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.util.concurrent.atomic.AtomicBoolean

class BedrockDiscovery(
    private val port: Int = 19132,
    private val onStatus: (String) -> Unit = {}
) {
    private val running = AtomicBoolean(false)
    private var socket: DatagramSocket? = null
    private var scope: CoroutineScope? = null

    fun start() {
        if (!running.compareAndSet(false, true)) return

        val newScope = CoroutineScope(Dispatchers.IO)
        scope = newScope

        newScope.launch {
            try {
                val udpSocket = DatagramSocket().apply {
                    broadcast = true
                }

                socket = udpSocket

                val broadcastAddress =
                    InetAddress.getByName("255.255.255.255")

                onStatus("LAN DISCOVERY ACTIEF")

                while (running.get() && isActive) {
                    val message = "RB CLIENT DISCOVERY"

                    val data = message.toByteArray(Charsets.UTF_8)

                    val packet = DatagramPacket(
                        data,
                        data.size,
                        broadcastAddress,
                        port
                    )

                    udpSocket.send(packet)

                    delay(3000)
                }

            } catch (e: Exception) {
                if (running.get()) {
                    onStatus("DISCOVERY ERROR: ${e.message}")
                }
                stop()
            }
        }
    }

    fun stop() {
        if (!running.getAndSet(false)) return

        socket?.close()
        socket = null

        scope?.cancel()
        scope = null

        onStatus("DISCOVERY OFFLINE")
    }
}
