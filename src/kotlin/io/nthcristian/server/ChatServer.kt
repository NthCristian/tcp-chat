package io.nthcristian.server

import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.ConcurrentHashMap
import kotlin.concurrent.thread

class ChatServer(val port: Int = 8080) {
    private val sock = ServerSocket(port)
    private val connections = ConcurrentHashMap.newKeySet<Socket>()

    fun start() {
        while (true) {
            val client = sock.accept()

            println("New connection: ${client.inetAddress}:${client.port}")

            connections.add(client)

            thread(start = true) {
                handleConnection(client)
            }
        }
    }

    private fun broadcast(message: String, client: Socket) {
        val preparedMessage = message + "\n"

        for (socket in connections) {
            if (socket != client) {
                val output = OutputStreamWriter(socket.getOutputStream())
                output.write(preparedMessage)
                output.flush()
            }
        }
    }


    private fun handleConnection(client: Socket) {
        val input = BufferedReader(InputStreamReader(client.getInputStream()))

        while (true) {
            val message = try {
                input.readLine() ?: break
            } catch (e: Exception) {
                println(e.message)
                break
            }

            broadcast(message, client)

            println("Received message: $message")
        }

        connections.remove(client)

        input.close()
        client.close()
    }
}