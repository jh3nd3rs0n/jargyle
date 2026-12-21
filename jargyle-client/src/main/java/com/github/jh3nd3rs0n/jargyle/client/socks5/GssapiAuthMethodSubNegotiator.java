package com.github.jh3nd3rs0n.jargyle.client.socks5;

import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.Method;
import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.MethodEncapsulation;
import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.MethodSubNegotiationException;
import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.gssapiauthmethod.*;
import org.ietf.jgss.*;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

/**
 * Performs further SOCKS5 method negotiation of the SOCKS5 GSS-API
 * authentication method.
 */
final class GssapiAuthMethodSubNegotiator
        extends MethodSubNegotiator {

    /**
     * Constructs a {@code GssapiAuthMethodSubNegotiator}.
     */
    public GssapiAuthMethodSubNegotiator() {
        super(Method.GSSAPI);
    }

    /**
     * Calls {@code org.ietf.jgss.GSSContext.dispose()} on the provided
     * {@code GSSContext} if not {@code null}.
     *
     * @param context the provided {@code GSSContext} (can be {@code null})
     * @throws MethodSubNegotiationException if an error occurs when calling
     *                                       {@code org.ietf.jgss.GSSContext.dispose()}
     *                                       on the provided
     *                                       {@code GSSContext} if not
     *                                       {@code null}
     */
    private void disposeContextIfAny(
            final GSSContext context) throws MethodSubNegotiationException {
        if (context != null) {
            try {
                context.dispose();
            } catch (GSSException e) {
                throw new MethodSubNegotiationException(this.getMethod(), e);
            }
        }
    }

    /**
     * Establishes the provided {@code GSSContext} through the provided
     * {@code Socket} to the SOCKS server.
     *
     * @param socket  the provided {@code Socket} to the SOCKS server
     * @param context the provided {@code GSSContext} to be established
     * @throws IOException  if an I/O error occurs
     * @throws GSSException if a GSS-API error occurs
     */
    private void establishContext(
            final Socket socket, final GSSContext context)
            throws IOException, GSSException {
        InputStream inStream = socket.getInputStream();
        OutputStream outStream = socket.getOutputStream();
        byte[] token = null;
        while (!context.isEstablished()) {
            if (token == null) {
                token = new byte[]{};
            }
            token = context.initSecContext(token, 0, token.length);
            if (token != null) {
                outStream.write(AuthenticationMessage.newInstance(
                        Token.newInstance(token)).toByteArray());
                outStream.flush();
            }
            if (!context.isEstablished()) {
                AuthenticationMessage message;
                try {
                    message = AuthenticationMessage.newInstanceFromServer(
                            inStream);
                } catch (AbortMessageException e) {
                    throw new MethodSubNegotiationException(
                            this.getMethod(),
                            "server aborted process of context "
                                    + "establishment");
                }
                token = message.getToken().getBytes();
            }
        }
    }

    /**
     * Returns the negotiated GSS-API authentication method protection level
     * from the provided {@code Socket} to the SOCKS server using the provided
     * {@code GSSContext} and the provided {@code Socks5ClientAgent}.
     *
     * @param socket            the provided {@code Socket} to the SOCKS server
     * @param context           the provided {@code GSSContext}
     * @param socks5ClientAgent the provided {@code Socks5ClientAgent}
     * @return the negotiated GSS-API authentication method protection level
     * @throws IOException  if an I/O error occurs
     * @throws GSSException if a GSS-API error occurs
     */
    private ProtectionLevel negotiateProtectionLevel(
            final Socket socket,
            final GSSContext context,
            final Socks5ClientAgent socks5ClientAgent)
            throws IOException, GSSException {
        InputStream inStream = socket.getInputStream();
        OutputStream outStream = socket.getOutputStream();
        boolean necReferenceImpl =
                socks5ClientAgent.getGssapiAuthMethodNecReferenceImpl();
        ProtectionLevels protectionLevels = ProtectionLevels.newInstanceFrom(
                socks5ClientAgent.getGssapiAuthMethodProtectionLevels().toString());
        byte[] token = new byte[]{protectionLevels.getFirst().byteValue()};
        if (!necReferenceImpl) {
            token = context.wrap(token, 0, token.length,
                    new MessageProp(0, true));
        }
        outStream.write(ProtectionLevelNegotiationMessage.newInstance(
                Token.newInstance(token)).toByteArray());
        outStream.flush();
        ProtectionLevelNegotiationMessage message =
                ProtectionLevelNegotiationMessage.newInstanceFrom(
                        inStream);
        token = message.getToken().getBytes();
        if (!necReferenceImpl) {
            token = context.unwrap(token, 0, token.length,
                    new MessageProp(0, true));
        }
        ProtectionLevel protectionLevelSelection;
        try {
            protectionLevelSelection = ProtectionLevel.valueOfByte(
                    token[0]);
        } catch (IllegalArgumentException e) {
            throw new MethodSubNegotiationException(this.getMethod(), e);
        }
        if (!protectionLevels.contains(protectionLevelSelection)) {
            throw new MethodSubNegotiationException(
                    this.getMethod(),
                    String.format(
                            "server selected %s which is not acceptable "
                                    + "by this socket",
                            protectionLevelSelection));
        }
        return protectionLevelSelection;
    }

    /**
     * Returns a new {@code GSSContext} using the provided
     * {@code Socks5ClientAgent}.
     *
     * @param socks5ClientAgent the provided {@code Socks5ClientAgent}
     * @return a new {@code GSSContext}
     * @throws GSSException if a GSS-API error occurs
     */
    private GSSContext newContext(
            final Socks5ClientAgent socks5ClientAgent) throws GSSException {
        GSSManager manager = GSSManager.getInstance();
        String server = socks5ClientAgent.getGssapiAuthMethodServiceName();
        GSSName serverName = manager.createName(server, null);
        Oid mechanismOid = socks5ClientAgent.getGssapiAuthMethodMechanismOid();
        GSSContext context = manager.createContext(
                serverName,
                mechanismOid,
                null,
                GSSContext.DEFAULT_LIFETIME);
        context.requestMutualAuth(true);
        context.requestConf(true);
        context.requestInteg(true);
        return context;
    }

    @Override
    public MethodEncapsulation subNegotiate(
            final Socket socket,
            final Socks5ClientAgent socks5ClientAgent) throws IOException {
        GSSContext context = null;
        ProtectionLevel protectionLevelSelection;
        try {
            context = this.newContext(socks5ClientAgent);
            this.establishContext(socket, context);
            protectionLevelSelection = this.negotiateProtectionLevel(
                    socket, context, socks5ClientAgent);
        } catch (MethodSubNegotiationException e) {
            this.disposeContextIfAny(context);
            throw e;
        } catch (Throwable t) {
            this.disposeContextIfAny(context);
            throw new MethodSubNegotiationException(this.getMethod(), t);
        }
        MessageProp msgProp = protectionLevelSelection.newMessageProp(
                socks5ClientAgent.getGssapiAuthMethodSuggestedInteg(),
                socks5ClientAgent.getGssapiAuthMethodSuggestedConf());
        return new GssapiAuthMethodEncapsulation(socket, context, msgProp);
    }

}
