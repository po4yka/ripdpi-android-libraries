package com.poyka.example

import com.poyka.ripdpi.core.DefaultRipDpiProxyFactory
import com.poyka.ripdpi.core.RipDpiProxyCmdPreferences
import com.poyka.ripdpi.core.RipDpiProxyNativeBindings
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket

class EngineClientTest {
    @Test(timeout = 30_000)
    fun nativeProxyAcceptsSocksGreetingAfterRestart() {
        val proxy = EngineClient().create(DefaultRipDpiProxyFactory(RipDpiProxyNativeBindings()))
        val loopback = InetAddress.getByName("127.0.0.1")
        val port = ServerSocket(0, 1, loopback).use { it.localPort }
        val config = RipDpiProxyCmdPreferences("--ip 127.0.0.1 --port $port --split host+1")
        runBlocking {
            repeat(2) {
                val session = async(start = CoroutineStart.UNDISPATCHED) { proxy.startProxy(config) }
                try {
                    proxy.awaitReady()
                    Socket().use { socket ->
                        socket.soTimeout = 5_000
                        socket.connect(InetSocketAddress(loopback, port), 5_000)
                        socket.getOutputStream().write(byteArrayOf(5, 1, 0))
                        assertEquals(5, socket.getInputStream().read())
                        assertEquals(0, socket.getInputStream().read())
                    }
                } finally {
                    proxy.stopProxy()
                }
                val status = session.await()
                assertTrue("Native exit status $status", status == 0 || status == 22)
            }
        }
    }
}
