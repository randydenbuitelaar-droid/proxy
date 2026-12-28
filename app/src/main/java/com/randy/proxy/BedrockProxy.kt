
package com.randy.proxy

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.SocketException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean

class BedrockProxy(
    private val listenPort: Int = 19132,
    private val targetHost: String,
    private val targetPort: Int = 19132,
    private val onStatus: (String) -> Unit = {}
) {
    private val running = AtomicBoolean(false)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val clients = ConcurrentHashMap<String, InetSocketAddress>()

    private var listenSocket: DatagramSocket? = null
    private var upstreamSocket: DatagramSocket? = null

    fun start() {
        if (!running.compareAndSet(false, true)) return

        scope.launch {
            try {
                val target = InetAddress.getByName(targetHost)

                listenSocket = DatagramSocket(listenPort).apply {
                    soTimeout = 1000
                }

                upstreamSocket = DatagramSocket().apply {
                    soTimeout = 1000
                }

                onStatus("UDP proxy actief op poort $listenPort")

                val buffer = ByteArray(4096)

                while (running.get()) {
                    try {
                        val packet = DatagramPacket(buffer, buffer.size)
                        listenSocket?.receive(packet)

                        val client = InetSocketAddress(
                            packet.address,
                            packet.port
                        )

                        clients[client.toString()] = client

                        val outgoing = DatagramPacket(
                            packet.data.copyOfRange(
                                packet.offset,
                                packet.offset + packet.length
                            ),
                            packet.length,
                            target,
                            targetPort
                        )

                        upstreamSocket?.send(outgoing)
                    } catch (_: java.net.SocketTimeoutException) {
                        // Continue checking whether the proxy is running.
                    }
                }
            } catch (e: Exception) {
                onStatus("Proxyfout: ${e.message}")
                stop()
            }
        }

        scope.launch {
            val buffer = ByteArray(4096)

            while (running.get()) {
                try {
                    val packet = DatagramPacket(buffer, buffer.size)
                    upstreamSocket?.receive(packet)

                    val client = clients.values.firstOrNull()
                        ?: continue

                    val response = DatagramPacket(
                        packet.data.copyOfRange(
                            packet.offset,
                            packet.offset + packet.length
                        ),
                        packet.length,
                        client.address,
                        client.port
                    )

                    listenSocket?.send(response)
                } catch (_: java.net.SocketTimeoutException) {
                    // No response yet.
                } catch (_: SocketException) {
                    break
                }
            }
        }
    }

    fun stop() {
        if (!running.getAndSet(false)) return

        listenSocket?.close()
        upstreamSocket?.close()

        listenSocket = null
        upstreamSocket = null
        clients.clear()

        onStatus("Proxy gestopt")
    }
}
