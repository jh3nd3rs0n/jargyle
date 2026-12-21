package com.github.jh3nd3rs0n.jargyle.server.internal.server.socks5;

import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.Method;
import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.MethodEncapsulation;
import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.MethodSubNegotiationException;
import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.gssapiauthmethod.*;
import com.github.jh3nd3rs0n.jargyle.server.Configuration;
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
     * {@code Socket} to the client.
     *
     * @param socket  the provided {@code Socket} to the client
     * @param context the provided {@code GSSContext} to be established
     * @throws IOException  if an I/O error occurs
     * @throws GSSException if a GSS-API error occurs
     */
    private void establishContext(
            final Socket socket, final GSSContext context)
            throws IOException, GSSException {
        InputStream inStream = socket.getInputStream();
        OutputStream outStream = socket.getOutputStream();
        byte[] token;
        while (!context.isEstablished()) {
            AuthenticationMessage message =
                    AuthenticationMessage.newInstanceFromClient(inStream);
            token = message.getToken().getBytes();
            try {
                token = context.acceptSecContext(token, 0, token.length);
            } catch (GSSException e) {
                outStream.write(AbortMessage.INSTANCE.toByteArray());
                outStream.flush();
                throw e;
            }
            if (token == null) {
                outStream.write(AuthenticationMessage.newInstance(
                        Token.newInstance(new byte[]{})).toByteArray());
                outStream.flush();
            } else {
                outStream.write(AuthenticationMessage.newInstance(
                        Token.newInstance(token)).toByteArray());
                outStream.flush();
            }
        }
    }

    /**
     * Returns the negotiated GSS-API authentication method protection level
     * from the provided {@code Socket} to the client using the provided
     * {@code GSSContext} and the provided {@code Configuration}.
     *
     * @param socket        the provided {@code Socket} to the client
     * @param context       the provided {@code GSSContext}
     * @param configuration the provided {@code Configuration}
     * @return the negotiated GSS-API authentication method protection level
     * @throws IOException  if an I/O error occurs
     * @throws GSSException if a GSS-API error occurs
     */
    private ProtectionLevel negotiateProtectionLevel(
            final Socket socket,
            final GSSContext context,
            final Configuration configuration)
            throws IOException, GSSException {
        InputStream inStream = socket.getInputStream();
        OutputStream outStream = socket.getOutputStream();
        ProtectionLevelNegotiationMessage message =
                ProtectionLevelNegotiationMessage.newInstanceFrom(
                        inStream);
        boolean necReferenceImpl =
                Socks5ValueDerivationHelper.getSocks5GssapiAuthMethodNecReferenceImplFrom(
                        configuration.getSettings());
        byte[] token = message.getToken().getBytes();
        if (!necReferenceImpl) {
            token = context.unwrap(token, 0, token.length,
                    new MessageProp(0, true));
        }
        ProtectionLevel protectionLevel;
        try {
            protectionLevel = ProtectionLevel.valueOfByte(token[0]);
        } catch (IllegalArgumentException e) {
            throw new MethodSubNegotiationException(this.getMethod(), e);
        }
        ProtectionLevels protectionLevels =
                Socks5ValueDerivationHelper.getSocks5GssapiAuthMethodProtectionLevelsFrom(
                        configuration.getSettings());
        ProtectionLevel protectionLevelChoice = protectionLevel;
        if (!protectionLevels.contains(protectionLevelChoice)) {
            protectionLevelChoice = protectionLevels.getFirst();
        }
        token = new byte[]{protectionLevelChoice.byteValue()};
        if (!necReferenceImpl) {
            token = context.wrap(token, 0, token.length,
                    new MessageProp(0, true));
        }
        outStream.write(ProtectionLevelNegotiationMessage.newInstance(
                Token.newInstance(token)).toByteArray());
        outStream.flush();
        return protectionLevelChoice;
    }

    /**
     * Returns a new {@code GSSContext}.
     *
     * @return a new {@code GSSContext}
     * @throws GSSException if a GSS-API error occurs
     */
    private GSSContext newContext() throws GSSException {
        GSSManager manager = GSSManager.getInstance();
        return manager.createContext((GSSCredential) null);
    }

    @Override
    public MethodSubNegotiationResults subNegotiate(
            final Socket socket,
            final Configuration configuration) throws IOException {
        GSSContext context = null;
        ProtectionLevel protectionLevelChoice;
        String user;
        try {
            context = this.newContext();
            this.establishContext(socket, context);
            protectionLevelChoice = this.negotiateProtectionLevel(
                    socket, context, configuration);
            user = context.getSrcName().toString();
        } catch (MethodSubNegotiationException e) {
            this.disposeContextIfAny(context);
            throw e;
        } catch (Throwable t) {
            this.disposeContextIfAny(context);
            throw new MethodSubNegotiationException(this.getMethod(), t);
        }
        MessageProp msgProp = protectionLevelChoice.newMessageProp(
                Socks5ValueDerivationHelper.getSocks5GssapiAuthMethodSuggestedIntegFrom(
                        configuration.getSettings()),
                Socks5ValueDerivationHelper.getSocks5GssapiAuthMethodSuggestedConfFrom(
                        configuration.getSettings()));
        MethodEncapsulation methodEncapsulation =
                new GssapiAuthMethodEncapsulation(socket, context, msgProp);
        return new MethodSubNegotiationResults(
                this.getMethod(), methodEncapsulation, user);
    }

}
