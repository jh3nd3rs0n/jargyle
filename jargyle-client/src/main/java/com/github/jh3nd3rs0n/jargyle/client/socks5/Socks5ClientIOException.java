package com.github.jh3nd3rs0n.jargyle.client.socks5;

import com.github.jh3nd3rs0n.jargyle.client.SocksClientIOException;

/**
 * Thrown when an I/O error occurs associated with the {@code Socks5Client}.
 */
public class Socks5ClientIOException extends SocksClientIOException {

    /**
     * The default serial version UID.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Constructs a {@code Socks5ClientIOException} with the provided
     * {@code SocksClient} and the provided message.
     *
     * @param client  the provided {@code Socks5Client}
     * @param message the provided message
     */
    public Socks5ClientIOException(
            final Socks5Client client, final String message) {
        super(client, message);
    }

    /**
     * Constructs a {@code Socks5ClientIOException} with the provided
     * {@code Socks5Client} and the provided cause.
     *
     * @param client the provided {@code Socks5Client}
     * @param cause  the provided cause
     */
    public Socks5ClientIOException(
            final Socks5Client client, final Throwable cause) {
        super(client, cause);
    }

}
