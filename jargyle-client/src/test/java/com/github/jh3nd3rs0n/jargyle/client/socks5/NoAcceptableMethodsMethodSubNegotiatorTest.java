package com.github.jh3nd3rs0n.jargyle.client.socks5;

import com.github.jh3nd3rs0n.jargyle.client.Properties;
import com.github.jh3nd3rs0n.jargyle.common.net.Host;
import com.github.jh3nd3rs0n.jargyle.common.net.Port;
import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.MethodSubNegotiationException;
import org.junit.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;

import static org.junit.Assert.*;

public class NoAcceptableMethodsMethodSubNegotiatorTest {

    @Test(expected = MethodSubNegotiationException.class)
    public void testSubNegotiateSocketSocks5ClientAgentForMethodSubNegotiationException() throws IOException {
        Socks5ClientAgent socks5ClientAgent = new Socks5ClientAgent(
                new Socks5Client(
                        new Socks5ServerUri(
                                null,
                                Host.newInstance(InetAddress.getLoopbackAddress().getHostAddress()),
                                Port.valueOf(12345)),
                        Properties.of()));
        NoAcceptableMethodsMethodSubNegotiator noAcceptableMethodsMethodSubNegotiator =
                new NoAcceptableMethodsMethodSubNegotiator();
        try (Socket socket = new Socket()) {
            assertNotNull(noAcceptableMethodsMethodSubNegotiator.subNegotiate(
                    socket, socks5ClientAgent));
        }
    }

}