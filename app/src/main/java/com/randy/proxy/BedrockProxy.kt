
package com.randy.proxy

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.SocketException
import java.net.SocketTimeoutException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean

class BedrockProxy(
    private val listenPort: Int = 19132,
    private val targetHost: String,
    private val targetPort: Int = 19132,
    private val onStatus: (String) -> Unit = {}
) {
    private data class ClientSession(
        val socket: DatagramSocket
    )

    private val running = AtomicBoolean(false)

    private val sessions =
        ConcurrentHashMap<InetSocketAddress, ClientSession>()

    private var scope: CoroutineScope? = null
    private var listener: DatagramSocket? = null

    fun start() {
        if (!running.compareAndSet(false, true)) return

        val newScope = CoroutineScope(
            SupervisorJob() + Dispatchers.IO
        )
        scope = newScope

        newScope.launch {
            try {
                val target = InetAddress.getByName(targetHost)

                val serverSocket = DatagramSocket(listenPort).apply {
                    soTimeout = 1000
                }

                listener = serverSocket

                onStatus("UDP RELAY ACTIEF")

                val buffer = ByteArray(8192)

                while (running.get() && isActive) {
                    try {
                        val packet = DatagramPacket(
                            buffer,
                            buffer.size
                        )

                        serverSocket.receive(packet)

                        val client = packet.socketAddress
                            as InetSocketAddress

                        val session = sessions.computeIfAbsent(client) {
                            val socket = DatagramSocket().apply {
                                soTimeout = 1000
                            }

                            val newSession = ClientSession(socket)

                            newScope.launch {
                                receiveResponses(
                                    socket,
                                    serverSocket,
                                    client
                                )
                            }

                            newSession
                        }

                        val data = packet.data.copyOfRange(
                            packet.offset,
                            packet.offset + packet.length
                        )

                        val outgoing = DatagramPacket(
                            data,
                            data.size,
                            target,
                            targetPort
                        )

                        session.socket.send(outgoing)

                    } catch (_: SocketTimeoutException) {
                        // Keep listening.
                    }
                }

            } catch (e: Exception) {
                if (running.get()) {
                    onStatus("PROXY ERROR: ${e.message}")
                }
            } finally {
                stop()
            }
        }
    }

    private fun receiveResponses(
        upstream: DatagramSocket,
        serverSocket: DatagramSocket,
        client: InetSocketAddress
    ) {
        val buffer = ByteArray(8192)

        while (running.get() && !upstream.isClosed) {
            try {
                val response = DatagramPacket(
                    buffer,
                    buffer.size
                )

                upstream.receive(response)

                val data = response.data.copyOfRange(
                    response.offset,
                    response.offset + response.length
                )

                val outgoing = DatagramPacket(
                    data,
                    data.size,
                    client
                )

                serverSocket.send(outgoing)

            } catch (_: SocketTimeoutException) {
                // Continue waiting.
            } catch (_: SocketException) {
                break
            } catch (e: Exception) {
                if (running.get()) {
                    onStatus("RESPONSE ERROR: ${e.message}")
                }
                break
            }
        }
    }

    fun stop() {
        if (!running.getAndSet(false)) return

        listener?.close()
        listener = null

        sessions.values.forEach {
            it.socket.close()
        }

        sessions.clear()

        scope?.cancel()
        scope = null

        onStatus("PROXY OFFLINE")
    }
}
