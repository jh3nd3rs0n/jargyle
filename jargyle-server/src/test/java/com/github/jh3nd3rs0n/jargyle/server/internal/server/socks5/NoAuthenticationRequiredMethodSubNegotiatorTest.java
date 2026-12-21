package com.github.jh3nd3rs0n.jargyle.server.internal.server.socks5;

import com.github.jh3nd3rs0n.jargyle.server.Configuration;
import com.github.jh3nd3rs0n.jargyle.server.Settings;
import org.junit.Test;

import java.io.IOException;
import java.net.Socket;

import static org.junit.Assert.*;

public class NoAuthenticationRequiredMethodSubNegotiatorTest {

    @Test
    public void testSubNegotiateSocketConfiguration() throws IOException {
        Configuration configuration = Configuration.newUnmodifiableInstance(Settings.of());
        NoAuthenticationRequiredMethodSubNegotiator noAuthenticationRequiredMethodSubNegotiator =
                new NoAuthenticationRequiredMethodSubNegotiator();
        try (Socket socket = new Socket()) {
            assertNotNull(noAuthenticationRequiredMethodSubNegotiator.subNegotiate(
                    socket, configuration));
        }
    }

}