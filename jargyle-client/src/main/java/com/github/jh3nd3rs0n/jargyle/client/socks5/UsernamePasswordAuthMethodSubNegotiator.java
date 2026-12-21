package com.github.jh3nd3rs0n.jargyle.client.socks5;

import com.github.jh3nd3rs0n.jargyle.client.UserInfo;
import com.github.jh3nd3rs0n.jargyle.common.number.UnsignedByte;
import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.Method;
import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.MethodEncapsulation;
import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.MethodSubNegotiationException;
import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.userpassauthmethod.Request;
import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.userpassauthmethod.Response;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

/**
 * Performs further SOCKS5 method negotiation of the SOCKS5 username/password
 * authentication method.
 */
final class UsernamePasswordAuthMethodSubNegotiator
        extends MethodSubNegotiator {

    /**
     * Constructs a {@code UsernamePasswordAuthMethodSubNegotiator}.
     */
    public UsernamePasswordAuthMethodSubNegotiator() {
        super(Method.USERNAME_PASSWORD);
    }

    /**
     * Returns the {@code UsernamePassword} from the provided
     * {@code Socks5ClientAgent}. If the username/password is present in the
     * user info of the SOCKS server URI of the provided
     * {@code Socks5ClientAgent}, a {@code UsernamePassword} from the user
     * info is returned. Otherwise, a {@code UsernamePassword} from the
     * properties of the provided {@code Socks5ClientAgent} is returned.
     *
     * @param socks5ClientAgent the provided {@code Socks5ClientAgent}
     * @return the {@code UsernamePassword} from the provided
     * {@code Socks5ClientAgent}
     */
    private UsernamePassword getUsernamePassword(
            final Socks5ClientAgent socks5ClientAgent) {
        UsernamePassword usernamePassword = UsernamePassword.newInstance(
                socks5ClientAgent.getUserpassAuthMethodUsername(),
                socks5ClientAgent.getUserpassAuthMethodPassword().getPassword());
        UserInfo userInfo = socks5ClientAgent.getSocksServerUri().getUserInfo();
        if (userInfo == null) {
            return usernamePassword;
        }
        UsernamePassword userPass = UsernamePassword.tryNewInstanceFrom(
                userInfo.toString());
        if (userPass == null) {
            return usernamePassword;
        }
        return userPass;
    }

    @Override
    public MethodEncapsulation subNegotiate(
            final Socket socket,
            final Socks5ClientAgent socks5ClientAgent) throws IOException {
        try {
            InputStream inputStream = socket.getInputStream();
            OutputStream outputStream = socket.getOutputStream();
            UsernamePassword usernamePassword = this.getUsernamePassword(
                    socks5ClientAgent);
            Request request = Request.newInstance(
                    usernamePassword.getUsername(),
                    usernamePassword.getPassword());
            outputStream.write(request.toByteArray());
            outputStream.flush();
            Response response = Response.newInstanceFrom(inputStream);
            UnsignedByte status = response.getStatus();
            if (!status.equals(Response.STATUS_SUCCESS)) {
                throw new MethodSubNegotiationException(
                        this.getMethod(), "invalid username password");
            }
        } catch (MethodSubNegotiationException e) {
            throw e;
        } catch (Throwable t) {
            throw new MethodSubNegotiationException(this.getMethod(), t);
        }
        return MethodEncapsulation.newNullInstance(socket);
    }

}
