package com.github.jh3nd3rs0n.jargyle.server.internal.server.socks5;

import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.MethodSubNegotiationException;
import com.github.jh3nd3rs0n.jargyle.server.Configuration;
import com.github.jh3nd3rs0n.jargyle.server.Settings;
import org.junit.Test;

import java.io.IOException;
import java.net.Socket;

import static org.junit.Assert.*;

public class NoAcceptableMethodsMethodSubNegotiatorTest {

    @Test(expected = MethodSubNegotiationException.class)
    public void testSubNegotiateSocketConfigurationForMethodSubNegotiationException() throws IOException {
        Configuration configuration = Configuration.newUnmodifiableInstance(Settings.of());
        NoAcceptableMethodsMethodSubNegotiator noAcceptableMethodsMethodSubNegotiator =
                new NoAcceptableMethodsMethodSubNegotiator();
        try (Socket socket = new Socket()) {
            assertNotNull(noAcceptableMethodsMethodSubNegotiator.subNegotiate(
                    socket, configuration));
        }
    }

}