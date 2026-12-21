package com.github.jh3nd3rs0n.jargyle.client.socks5;

import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.Reply;

/**
 * Thrown when receiving a failure {@code Reply} from the SOCKS server.
 */
public final class FailureReplyException extends Socks5ClientIOException {

    /**
     * The default serial version UID.
     */
    private static final long serialVersionUID = 1L;

    /**
     * The failure {@code Reply}.
     */
    private final Reply failureReply;

    /**
     * Constructs a {@code FailureReplyException} with the provided
     * {@code SocksClient} and the provided failure {@code Reply}.
     *
     * @param client     the provided {@code SocksClient}
     * @param failureRep the provided failure {@code Reply}
     */
    public FailureReplyException(
            final Socks5Client client, final Reply failureRep) {
        super(
                client,
                String.format(
                        "received failure reply: %s",
                        failureRep));
        this.failureReply = failureRep;
    }

    /**
     * Returns the failure {@code Reply}.
     *
     * @return the failure {@code Reply}
     */
    public Reply getFailureReply() {
        return this.failureReply;
    }

}
