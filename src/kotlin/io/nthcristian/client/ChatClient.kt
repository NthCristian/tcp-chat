package io.nthcristian.client

import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.Socket
import kotlin.concurrent.thread

class ChatClient(val host: String? = null, val port: Int = 8080) {
    val connection: Socket = Socket(host, port)

    fun start() {
        thread(start = true) {
            listenForIncomingMessages()
        }

        val output = BufferedWriter(OutputStreamWriter(connection.getOutputStream()))

        while (true) {
            print("> ")
            val message = readlnOrNull() ?: break

            output.write(message + '\n')
            output.flush()
        }

        output.close()
    }

    fun listenForIncomingMessages() {
        val input = BufferedReader(InputStreamReader(connection.getInputStream()))

        while (true) {
            val message = try {
                input.readLine() ?: break
            } catch (e: Exception) {
                println(e.message)
                break
            }

            print("\r$message\n> ")
        }

        input.close()
    }
}