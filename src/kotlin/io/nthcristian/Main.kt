package io.nthcristian

import io.nthcristian.client.ChatClient
import io.nthcristian.server.ChatServer

fun main(args: Array<String>) {
    val mode = args.firstOrNull()

    if (mode == null || mode.trim().lowercase() == "client") {
        ChatClient().start()
    } else {
        ChatServer().start()
    }
}