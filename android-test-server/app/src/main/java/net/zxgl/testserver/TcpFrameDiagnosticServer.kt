package net.zxgl.testserver

import android.content.Context
import java.io.EOFException
import java.io.InputStream
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.ConcurrentHashMap

/**
 * Passive TCP frame diagnostic endpoint.
 *
 * Frame layout confirmed from the client:
 *   uint32 big-endian total frame length (header included)
 *   uint32 big-endian message id
 *   protobuf payload bytes
 *
 * This endpoint intentionally does not send game-protocol replies.
 */
class TcpFrameDiagnosticServer(
    private val context: Context,
    private val port: Int = DEFAULT_PORT
) {
    companion object {
        const val DEFAULT_PORT = 19012
        private const val HEADER_SIZE = 8
        private const val MAX_FRAME_SIZE = 0x40000
        private const val MAX_CLIENTS = 8
    }

    private val running = AtomicBoolean(false)
    private val activeClients = ConcurrentHashMap.newKeySet<Socket>()
    private var serverSocket: ServerSocket? = null
    private var acceptThread: Thread? = null
    private val clients: ExecutorService = Executors.newFixedThreadPool(MAX_CLIENTS)

    @Synchronized
    fun start() {
        if (running.get()) return
        val socket = ServerSocket()
        socket.reuseAddress = true
        socket.bind(java.net.InetSocketAddress("0.0.0.0", port), MAX_CLIENTS)
        serverSocket = socket
        running.set(true)
        acceptThread = Thread({ acceptLoop(socket) }, "zx-tcp-frame-accept").apply {
            isDaemon = true
            start()
        }
        ServerLog.add(context, "TCP 帧诊断监听已启动：0.0.0.0:$port（只解析，不回包）")
    }

    @Synchronized
    fun stop() {
        if (!running.getAndSet(false)) return
        try { serverSocket?.close() } catch (_: Exception) { }
        serverSocket = null
        activeClients.toList().forEach { try { it.close() } catch (_: Exception) { } }
        activeClients.clear()
        clients.shutdownNow()
        ServerLog.add(context, "TCP 帧诊断监听已停止")
    }

    private fun acceptLoop(listener: ServerSocket) {
        while (running.get()) {
            try {
                val client = listener.accept()
                client.tcpNoDelay = true
                client.soTimeout = 60_000
                activeClients.add(client)
                ServerLog.add(context, "TCP 客户端接入：${client.inetAddress.hostAddress}:${client.port}")
                clients.execute { handleClient(client) }
            } catch (e: Exception) {
                if (running.get()) {
                    ServerLog.add(context, "TCP accept 异常：${e.javaClass.simpleName}: ${e.message}")
                }
                break
            }
        }
    }

    private fun handleClient(socket: Socket) {
        socket.use { client ->
            val input = client.getInputStream()
            try {
                while (running.get() && !client.isClosed) {
                    val first = readHeader(input, 4) ?: break
                    val frameLength = readUInt32(first, 0)
                    if (frameLength < HEADER_SIZE || frameLength > MAX_FRAME_SIZE) {
                        ServerLog.add(context, "TCP 非法帧长度：$frameLength，关闭 ${client.inetAddress.hostAddress}")
                        break
                    }
                    val restHeader = readHeader(input, 4) ?: throw EOFException("消息ID头不完整")
                    val messageId = readUInt32(restHeader, 0)
                    val payloadLength = (frameLength - HEADER_SIZE).toInt()
                    skipExactly(input, payloadLength)
                    ServerLog.add(
                        context,
                        "TCP 收到帧：msgId=$messageId，frameLength=$frameLength，protobufBytes=$payloadLength，来自 ${client.inetAddress.hostAddress}"
                    )
                }
            } catch (e: java.net.SocketTimeoutException) {
                ServerLog.add(context, "TCP 客户端空闲超时：${client.inetAddress.hostAddress}")
            } catch (e: Exception) {
                if (running.get()) {
                    ServerLog.add(context, "TCP 客户端读取异常：${e.javaClass.simpleName}: ${e.message}")
                }
            }
        }
        activeClients.remove(socket)
        ServerLog.add(context, "TCP 客户端断开")
    }

    private fun readHeader(input: InputStream, size: Int): ByteArray? {
        val bytes = ByteArray(size)
        var offset = 0
        while (offset < size) {
            val count = input.read(bytes, offset, size - offset)
            if (count < 0) {
                if (offset == 0) return null
                throw EOFException("TCP 帧头不完整")
            }
            offset += count
        }
        return bytes
    }

    private fun readUInt32(bytes: ByteArray, offset: Int): Long =
        ((bytes[offset].toLong() and 0xffL) shl 24) or
        ((bytes[offset + 1].toLong() and 0xffL) shl 16) or
        ((bytes[offset + 2].toLong() and 0xffL) shl 8) or
        (bytes[offset + 3].toLong() and 0xffL)

    private fun skipExactly(input: InputStream, count: Int) {
        var remaining = count
        val buffer = ByteArray(8192)
        while (remaining > 0) {
            val read = input.read(buffer, 0, minOf(buffer.size, remaining))
            if (read < 0) throw EOFException("TCP protobuf body 不完整")
            remaining -= read
        }
    }
}
