package com.github.jh3nd3rs0n.jargyle.client.socks5;

import com.github.jh3nd3rs0n.jargyle.client.Properties;
import com.github.jh3nd3rs0n.jargyle.client.Socks5PropertySpecConstants;
import com.github.jh3nd3rs0n.jargyle.client.UserInfo;
import com.github.jh3nd3rs0n.jargyle.common.net.Host;
import com.github.jh3nd3rs0n.jargyle.common.net.Port;
import com.github.jh3nd3rs0n.jargyle.common.number.UnsignedByte;
import com.github.jh3nd3rs0n.jargyle.common.security.EncryptedPassword;
import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.MethodEncapsulation;
import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.MethodSubNegotiationException;
import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.userpassauthmethod.Request;
import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.userpassauthmethod.Response;
import com.github.jh3nd3rs0n.jargyle.test.help.net.Server;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.Timeout;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertNotNull;

public class UsernamePasswordAuthMethodSubNegotiatorIT {

    @Rule
    public Timeout globalTimeout = Timeout.builder()
            .withTimeout(60, TimeUnit.SECONDS)
            .withLookingForStuckThread(true)
            .build();

    private static void testClientServerUsernamePasswordAuthMethodSubNegotiation(
            final UsernamePasswordAuthMethodSubNegotiationTester clientUsernamePasswordAuthMethodSubNegotiationTester,
            final UsernamePasswordAuthMethodSubNegotiationTester serverUsernamePasswordAuthMethodSubNegotiationTester)
            throws IOException {
        Server server = new Server(
                new Server.DefaultServerSocketFactory(),
                0,
                new UsernamePasswordAuthMethodSubNegotiationServerWorkerFactory(serverUsernamePasswordAuthMethodSubNegotiationTester));
        Socket socket = null;
        try {
            server.start();
            InetAddress serverInetAddress = server.getInetAddress();
            int serverPort = server.getPort();
            socket = new Socket(serverInetAddress, serverPort);
            clientUsernamePasswordAuthMethodSubNegotiationTester.testUsernamePasswordAuthMethodSubNegotiation(
                    socket);
        } finally {
            if (socket != null) {
                socket.close();
            }
            if (!server.getState().equals(Server.State.STOPPED)) {
                server.stop();
            }
        }
    }

    @Test
    public void testSubNegotiateSocketSocks5Client01() throws IOException, ExecutionException, InterruptedException {
        CompletableFuture<MethodEncapsulation> methodEncapsulationHolder = new CompletableFuture<>();
        UsernamePasswordAuthMethodSubNegotiationParams clientParams = new UsernamePasswordAuthMethodSubNegotiationParams(
                "Aladdin", "opensesame".toCharArray());
        UsernamePasswordAuthMethodSubNegotiationParams serverParams = new UsernamePasswordAuthMethodSubNegotiationParams(
                "Aladdin", "opensesame".toCharArray());
        testClientServerUsernamePasswordAuthMethodSubNegotiation(
                (socket -> {
                    Socks5ClientAgent socks5ClientAgent = new Socks5ClientAgent(
                            new Socks5Client(
                                    new Socks5ServerUri(
                                            UserInfo.newInstance(
                                                    String.format("%s:%s",
                                                            clientParams.username,
                                                            new String(clientParams.password))),
                                            Host.newInstance(socket.getInetAddress().getHostAddress()),
                                            Port.valueOf(socket.getPort())),
                                    Properties.of()));
                    UsernamePasswordAuthMethodSubNegotiator usernamePasswordAuthMethodSubNegotiator =
                            new UsernamePasswordAuthMethodSubNegotiator();
                    MethodEncapsulation methodEncapsulation = usernamePasswordAuthMethodSubNegotiator.subNegotiate(
                            socket, socks5ClientAgent);
                    methodEncapsulationHolder.complete(methodEncapsulation);
                }),
                new ServerUsernamePasswordAuthMethodSubNegotiationTester(serverParams));
        assertNotNull(methodEncapsulationHolder.get());
    }

    @Test
    public void testSubNegotiateSocketSocks5Client02() throws IOException, ExecutionException, InterruptedException {
        CompletableFuture<MethodEncapsulation> methodEncapsulationHolder = new CompletableFuture<>();
        UsernamePasswordAuthMethodSubNegotiationParams clientParams = new UsernamePasswordAuthMethodSubNegotiationParams(
                "Aladdin", "opensesame".toCharArray());
        UsernamePasswordAuthMethodSubNegotiationParams serverParams = new UsernamePasswordAuthMethodSubNegotiationParams(
                "Aladdin", "opensesame".toCharArray());
        testClientServerUsernamePasswordAuthMethodSubNegotiation(
                (socket -> {
                    Socks5ClientAgent socks5ClientAgent = new Socks5ClientAgent(
                            new Socks5Client(
                                    new Socks5ServerUri(
                                            null,
                                            Host.newInstance(socket.getInetAddress().getHostAddress()),
                                            Port.valueOf(socket.getPort())),
                                    Properties.of(
                                            Socks5PropertySpecConstants.SOCKS5_USERPASSAUTHMETHOD_USERNAME.newProperty(
                                                    clientParams.username),
                                            Socks5PropertySpecConstants.SOCKS5_USERPASSAUTHMETHOD_PASSWORD.newProperty(
                                                    EncryptedPassword.newInstance(clientParams.password)))));
                    UsernamePasswordAuthMethodSubNegotiator usernamePasswordAuthMethodSubNegotiator =
                            new UsernamePasswordAuthMethodSubNegotiator();
                    MethodEncapsulation methodEncapsulation = usernamePasswordAuthMethodSubNegotiator.subNegotiate(
                            socket, socks5ClientAgent);
                    methodEncapsulationHolder.complete(methodEncapsulation);
                }),
                new ServerUsernamePasswordAuthMethodSubNegotiationTester(serverParams));
        assertNotNull(methodEncapsulationHolder.get());
    }

    @Test
    public void testSubNegotiateSocketSocks5Client03() throws IOException, ExecutionException, InterruptedException {
        CompletableFuture<MethodEncapsulation> methodEncapsulationHolder = new CompletableFuture<>();
        UsernamePasswordAuthMethodSubNegotiationParams clientParams = new UsernamePasswordAuthMethodSubNegotiationParams(
                "Aladdin", "opensesame".toCharArray());
        UsernamePasswordAuthMethodSubNegotiationParams serverParams = new UsernamePasswordAuthMethodSubNegotiationParams(
                "Aladdin", "opensesame".toCharArray());
        testClientServerUsernamePasswordAuthMethodSubNegotiation(
                (socket -> {
                    Socks5ClientAgent socks5ClientAgent = new Socks5ClientAgent(
                            new Socks5Client(
                                    new Socks5ServerUri(
                                            UserInfo.newInstance(""),
                                            Host.newInstance(socket.getInetAddress().getHostAddress()),
                                            Port.valueOf(socket.getPort())),
                                    Properties.of(
                                            Socks5PropertySpecConstants.SOCKS5_USERPASSAUTHMETHOD_USERNAME.newProperty(
                                                    clientParams.username),
                                            Socks5PropertySpecConstants.SOCKS5_USERPASSAUTHMETHOD_PASSWORD.newProperty(
                                                    EncryptedPassword.newInstance(clientParams.password)))));
                    UsernamePasswordAuthMethodSubNegotiator usernamePasswordAuthMethodSubNegotiator =
                            new UsernamePasswordAuthMethodSubNegotiator();
                    MethodEncapsulation methodEncapsulation = usernamePasswordAuthMethodSubNegotiator.subNegotiate(
                            socket, socks5ClientAgent);
                    methodEncapsulationHolder.complete(methodEncapsulation);
                }),
                new ServerUsernamePasswordAuthMethodSubNegotiationTester(serverParams));
        assertNotNull(methodEncapsulationHolder.get());
    }

    @Test(expected = MethodSubNegotiationException.class)
    public void testSubNegotiateSocketSocks5ClientForMethodSubNegotiationException01() throws IOException, ExecutionException, InterruptedException {
        CompletableFuture<MethodEncapsulation> methodEncapsulationHolder = new CompletableFuture<>();
        UsernamePasswordAuthMethodSubNegotiationParams clientParams = new UsernamePasswordAuthMethodSubNegotiationParams(
                "Jafar", "opensesame".toCharArray());
        UsernamePasswordAuthMethodSubNegotiationParams serverParams = new UsernamePasswordAuthMethodSubNegotiationParams(
                "Aladdin", "opensesame".toCharArray());
        testClientServerUsernamePasswordAuthMethodSubNegotiation(
                (socket -> {
                    Socks5ClientAgent socks5ClientAgent = new Socks5ClientAgent(
                            new Socks5Client(
                                    new Socks5ServerUri(
                                            UserInfo.newInstance(
                                                    String.format("%s:%s",
                                                            clientParams.username,
                                                            new String(clientParams.password))),
                                            Host.newInstance(socket.getInetAddress().getHostAddress()),
                                            Port.valueOf(socket.getPort())),
                                    Properties.of()));
                    UsernamePasswordAuthMethodSubNegotiator usernamePasswordAuthMethodSubNegotiator =
                            new UsernamePasswordAuthMethodSubNegotiator();
                    MethodEncapsulation methodEncapsulation = usernamePasswordAuthMethodSubNegotiator.subNegotiate(
                            socket, socks5ClientAgent);
                    methodEncapsulationHolder.complete(methodEncapsulation);
                }),
                new ServerUsernamePasswordAuthMethodSubNegotiationTester(serverParams));
        assertNotNull(methodEncapsulationHolder.get());
    }

    @Test(expected = MethodSubNegotiationException.class)
    public void testSubNegotiateSocketSocks5ClientForMethodSubNegotiationException02() throws IOException, ExecutionException, InterruptedException {
        CompletableFuture<MethodEncapsulation> methodEncapsulationHolder = new CompletableFuture<>();
        UsernamePasswordAuthMethodSubNegotiationParams clientParams = new UsernamePasswordAuthMethodSubNegotiationParams(
                "Aladdin", "opensesame".toCharArray());
        testClientServerUsernamePasswordAuthMethodSubNegotiation(
                (socket -> {
                    Socks5ClientAgent socks5ClientAgent = new Socks5ClientAgent(
                            new Socks5Client(
                                    new Socks5ServerUri(
                                            UserInfo.newInstance(
                                                    String.format("%s:%s",
                                                            clientParams.username,
                                                            new String(clientParams.password))),
                                            Host.newInstance(socket.getInetAddress().getHostAddress()),
                                            Port.valueOf(socket.getPort())),
                                    Properties.of()));
                    UsernamePasswordAuthMethodSubNegotiator usernamePasswordAuthMethodSubNegotiator =
                            new UsernamePasswordAuthMethodSubNegotiator();
                    MethodEncapsulation methodEncapsulation = usernamePasswordAuthMethodSubNegotiator.subNegotiate(
                            socket, socks5ClientAgent);
                    methodEncapsulationHolder.complete(methodEncapsulation);
                }),
                (Socket::shutdownOutput));
        assertNotNull(methodEncapsulationHolder.get());
    }

    @FunctionalInterface
    private interface UsernamePasswordAuthMethodSubNegotiationTester {

        void testUsernamePasswordAuthMethodSubNegotiation(
                final Socket socket) throws IOException;

    }

    private static final class ServerUsernamePasswordAuthMethodSubNegotiationTester
            implements UsernamePasswordAuthMethodSubNegotiationTester {

        private final UsernamePasswordAuthMethodSubNegotiationParams usernamePasswordAuthMethodSubNegotiationParams;

        public ServerUsernamePasswordAuthMethodSubNegotiationTester(
                final UsernamePasswordAuthMethodSubNegotiationParams params) {
            this.usernamePasswordAuthMethodSubNegotiationParams = params;
        }

        @Override
        public void testUsernamePasswordAuthMethodSubNegotiation(
                final Socket socket) throws IOException {
            InputStream inStream = socket.getInputStream();
            OutputStream outStream = socket.getOutputStream();
            Request request = Request.newInstanceFrom(inStream);
            Response response;
            if (request.getUsername().equals(this.usernamePasswordAuthMethodSubNegotiationParams.username)
                    && Arrays.equals(request.getPassword(), this.usernamePasswordAuthMethodSubNegotiationParams.password)) {
                response = Response.newInstance(Response.STATUS_SUCCESS);
            } else {
                response = Response.newInstance(UnsignedByte.valueOf(1));
            }
            outStream.write(response.toByteArray());
            outStream.flush();
        }
    }

    private static final class UsernamePasswordAuthMethodSubNegotiationParams {

        private final String username;
        private final char[] password;

        public UsernamePasswordAuthMethodSubNegotiationParams(
                final String uname, final char[] psswrd) {
            username = uname;
            password = psswrd;
        }
    }

    private static final class UsernamePasswordAuthMethodSubNegotiationServerWorker extends Server.Worker {

        private final UsernamePasswordAuthMethodSubNegotiationTester serverUsernamePasswordAuthMethodSubNegotiationTester;

        public UsernamePasswordAuthMethodSubNegotiationServerWorker(
                final Socket clientSock,
                final UsernamePasswordAuthMethodSubNegotiationTester usernamePasswordAuthMethodSubNegotiationTester) {
            super(clientSock);
            this.serverUsernamePasswordAuthMethodSubNegotiationTester = usernamePasswordAuthMethodSubNegotiationTester;
        }

        @Override
        protected void doWork() throws IOException {
            this.serverUsernamePasswordAuthMethodSubNegotiationTester.testUsernamePasswordAuthMethodSubNegotiation(
                    this.getClientSocket());
        }

    }

    private static final class UsernamePasswordAuthMethodSubNegotiationServerWorkerFactory extends Server.WorkerFactory {

        private final UsernamePasswordAuthMethodSubNegotiationTester serverUsernamePasswordAuthMethodSubNegotiationTester;

        public UsernamePasswordAuthMethodSubNegotiationServerWorkerFactory(
                final UsernamePasswordAuthMethodSubNegotiationTester usernamePasswordAuthMethodSubNegotiationTester) {
            this.serverUsernamePasswordAuthMethodSubNegotiationTester = usernamePasswordAuthMethodSubNegotiationTester;
        }

        @Override
        public Server.Worker newWorker(final Socket clientSocket) {
            return new UsernamePasswordAuthMethodSubNegotiationServerWorker(
                    clientSocket,
                    this.serverUsernamePasswordAuthMethodSubNegotiationTester);
        }

    }

}