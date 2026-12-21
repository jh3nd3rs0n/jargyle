package com.github.jh3nd3rs0n.jargyle.client.socks5;

import com.github.jh3nd3rs0n.jargyle.client.Properties;
import com.github.jh3nd3rs0n.jargyle.common.net.Host;
import com.github.jh3nd3rs0n.jargyle.common.net.Port;
import org.junit.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;

import static org.junit.Assert.*;

public class NoAuthenticationRequiredMethodSubNegotiatorTest {

    @Test
    public void testSubNegotiateSocketSocks5ClientAgent() throws IOException {
        Socks5ClientAgent socks5ClientAgent = new Socks5ClientAgent(
                new Socks5Client(
                        new Socks5ServerUri(
                                null,
                                Host.newInstance(InetAddress.getLoopbackAddress().getHostAddress()),
                                Port.valueOf(12345)),
                        Properties.of()));
        NoAuthenticationRequiredMethodSubNegotiator noAuthenticationRequiredMethodSubNegotiator =
                new NoAuthenticationRequiredMethodSubNegotiator();
        try (Socket socket = new Socket()) {
            assertNotNull(noAuthenticationRequiredMethodSubNegotiator.subNegotiate(socket, socks5ClientAgent));
        }
    }

}