package com.github.jh3nd3rs0n.jargyle.server.internal.server.socks5;

import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.MethodSubNegotiationException;
import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.userpassauthmethod.Request;
import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.userpassauthmethod.Response;
import com.github.jh3nd3rs0n.jargyle.server.Configuration;
import com.github.jh3nd3rs0n.jargyle.server.Settings;
import com.github.jh3nd3rs0n.jargyle.server.Socks5SettingSpecConstants;
import com.github.jh3nd3rs0n.jargyle.server.socks5.userpassauthmethod.UserRepositorySpecConstants;
import com.github.jh3nd3rs0n.jargyle.test.help.net.Server;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.Timeout;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.junit.Assert.assertNotNull;

public class UsernamePasswordAuthMethodSubNegotiatorIT {

    @Rule
    public Timeout globalTimeout = Timeout.builder()
            .withTimeout(60, TimeUnit.SECONDS)
            .withLookingForStuckThread(true)
            .build();

    private static <T> T getLateNonNullFrom(final Holder<T> holder) throws TimeoutException {
        final long iterationWait = 100;
        final long timeout = 60000;
        long startTime = System.currentTimeMillis();
        long currentTime = System.currentTimeMillis();
        do {
            if (holder.get() != null) {
                break;
            }
            try {
                Thread.sleep(iterationWait);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            currentTime = System.currentTimeMillis();
        } while (currentTime - startTime < timeout);
        if (currentTime - startTime >= timeout) {
            throw new TimeoutException();
        }
        return holder.get();
    }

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
    public void testSubNegotiateSocketConfiguration01() throws IOException, TimeoutException {
        Holder<MethodSubNegotiationResults> methodSubNegotiationResultsHolder = new Holder<>();
        UsernamePasswordAuthMethodSubNegotiationParams clientParams = new UsernamePasswordAuthMethodSubNegotiationParams(
                "Aladdin", "opensesame".toCharArray());
        UsernamePasswordAuthMethodSubNegotiationParams serverParams = new UsernamePasswordAuthMethodSubNegotiationParams(
                "Aladdin", "opensesame".toCharArray());
        testClientServerUsernamePasswordAuthMethodSubNegotiation(
                new ClientUsernamePasswordAuthMethodSubNegotiationTester(clientParams),
                (socket -> {
                    Configuration configuration = Configuration.newUnmodifiableInstance(Settings.of(
                            Socks5SettingSpecConstants.SOCKS5_USERPASSAUTHMETHOD_USER_REPOSITORY.newSetting(
                                    UserRepositorySpecConstants.STRING_SOURCE_USER_REPOSITORY.newUserRepository(
                                            String.format(
                                                    "%s:%s",
                                                    serverParams.username,
                                                    new String(serverParams.password))))));
                    UsernamePasswordAuthMethodSubNegotiator usernamePasswordAuthMethodSubNegotiator =
                            new UsernamePasswordAuthMethodSubNegotiator();
                    MethodSubNegotiationResults methodSubNegotiationResults = usernamePasswordAuthMethodSubNegotiator.subNegotiate(
                            socket, configuration);
                    methodSubNegotiationResultsHolder.set(methodSubNegotiationResults);
                }));
        assertNotNull(getLateNonNullFrom(methodSubNegotiationResultsHolder));
    }

    @Test(expected = MethodSubNegotiationException.class)
    public void testSubNegotiateSocketConfigurationForMethodSubNegotiationException01() throws IOException, TimeoutException {
        Holder<MethodSubNegotiationException> methodSubNegotiationExceptionHolder = new Holder<>();
        UsernamePasswordAuthMethodSubNegotiationParams clientParams = new UsernamePasswordAuthMethodSubNegotiationParams(
                "Jafar", "opensesame".toCharArray());
        UsernamePasswordAuthMethodSubNegotiationParams serverParams = new UsernamePasswordAuthMethodSubNegotiationParams(
                "Aladdin", "opensesame".toCharArray());
        testClientServerUsernamePasswordAuthMethodSubNegotiation(
                new ClientUsernamePasswordAuthMethodSubNegotiationTester(clientParams),
                (socket -> {
                    Configuration configuration = Configuration.newUnmodifiableInstance(Settings.of(
                            Socks5SettingSpecConstants.SOCKS5_USERPASSAUTHMETHOD_USER_REPOSITORY.newSetting(
                                    UserRepositorySpecConstants.STRING_SOURCE_USER_REPOSITORY.newUserRepository(
                                            String.format(
                                                    "%s:%s",
                                                    serverParams.username,
                                                    new String(serverParams.password))))));
                    UsernamePasswordAuthMethodSubNegotiator usernamePasswordAuthMethodSubNegotiator =
                            new UsernamePasswordAuthMethodSubNegotiator();
                    try {
                        usernamePasswordAuthMethodSubNegotiator.subNegotiate(
                                socket, configuration);
                    } catch (MethodSubNegotiationException e) {
                        methodSubNegotiationExceptionHolder.set(e);
                    }
                }));
        throw getLateNonNullFrom(methodSubNegotiationExceptionHolder);
    }

    @Test(expected = MethodSubNegotiationException.class)
    public void testSubNegotiateSocketConfigurationForMethodSubNegotiationException02() throws IOException, TimeoutException {
        Holder<MethodSubNegotiationException> methodSubNegotiationExceptionHolder = new Holder<>();
        UsernamePasswordAuthMethodSubNegotiationParams clientParams = new UsernamePasswordAuthMethodSubNegotiationParams(
                "Aladdin", "opensezme".toCharArray());
        UsernamePasswordAuthMethodSubNegotiationParams serverParams = new UsernamePasswordAuthMethodSubNegotiationParams(
                "Aladdin", "opensesame".toCharArray());
        testClientServerUsernamePasswordAuthMethodSubNegotiation(
                new ClientUsernamePasswordAuthMethodSubNegotiationTester(clientParams),
                (socket -> {
                    Configuration configuration = Configuration.newUnmodifiableInstance(Settings.of(
                            Socks5SettingSpecConstants.SOCKS5_USERPASSAUTHMETHOD_USER_REPOSITORY.newSetting(
                                    UserRepositorySpecConstants.STRING_SOURCE_USER_REPOSITORY.newUserRepository(
                                            String.format(
                                                    "%s:%s",
                                                    serverParams.username,
                                                    new String(serverParams.password))))));
                    UsernamePasswordAuthMethodSubNegotiator usernamePasswordAuthMethodSubNegotiator =
                            new UsernamePasswordAuthMethodSubNegotiator();
                    try {
                        usernamePasswordAuthMethodSubNegotiator.subNegotiate(
                                socket, configuration);
                    } catch (MethodSubNegotiationException e) {
                        methodSubNegotiationExceptionHolder.set(e);
                    }
                }));
        throw getLateNonNullFrom(methodSubNegotiationExceptionHolder);
    }

    @Test(expected = MethodSubNegotiationException.class)
    public void testSubNegotiateSocketConfigurationForMethodSubNegotiationException03() throws IOException, TimeoutException {
        Holder<MethodSubNegotiationException> methodSubNegotiationExceptionHolder = new Holder<>();
        UsernamePasswordAuthMethodSubNegotiationParams serverParams = new UsernamePasswordAuthMethodSubNegotiationParams(
                "Aladdin", "opensesame".toCharArray());
        testClientServerUsernamePasswordAuthMethodSubNegotiation(
                (socket -> {
                    try {
                        OutputStream outStream = socket.getOutputStream();
                        outStream.write(new byte[]{});
                        outStream.flush();
                    } catch (Throwable ignored) {
                    }
                }),
                (socket -> {
                    Configuration configuration = Configuration.newUnmodifiableInstance(Settings.of(
                            Socks5SettingSpecConstants.SOCKS5_USERPASSAUTHMETHOD_USER_REPOSITORY.newSetting(
                                    UserRepositorySpecConstants.STRING_SOURCE_USER_REPOSITORY.newUserRepository(
                                            String.format(
                                                    "%s:%s",
                                                    serverParams.username,
                                                    new String(serverParams.password))))));
                    UsernamePasswordAuthMethodSubNegotiator usernamePasswordAuthMethodSubNegotiator =
                            new UsernamePasswordAuthMethodSubNegotiator();
                    try {
                        usernamePasswordAuthMethodSubNegotiator.subNegotiate(
                                socket, configuration);
                    } catch (MethodSubNegotiationException e) {
                        methodSubNegotiationExceptionHolder.set(e);
                    }
                }));
        throw getLateNonNullFrom(methodSubNegotiationExceptionHolder);
    }

    @FunctionalInterface
    private interface UsernamePasswordAuthMethodSubNegotiationTester {

        void testUsernamePasswordAuthMethodSubNegotiation(
                final Socket socket) throws IOException;

    }

    private static final class ClientUsernamePasswordAuthMethodSubNegotiationTester
            implements UsernamePasswordAuthMethodSubNegotiationTester {

        private final UsernamePasswordAuthMethodSubNegotiationParams usernamePasswordAuthMethodSubNegotiationParams;

        public ClientUsernamePasswordAuthMethodSubNegotiationTester(final UsernamePasswordAuthMethodSubNegotiationParams params) {
            this.usernamePasswordAuthMethodSubNegotiationParams = params;
        }

        @Override
        public void testUsernamePasswordAuthMethodSubNegotiation(
                final Socket socket) throws IOException {
            try {
                InputStream inStream = socket.getInputStream();
                OutputStream outStream = socket.getOutputStream();
                outStream.write(Request.newInstance(
                        this.usernamePasswordAuthMethodSubNegotiationParams.username,
                        this.usernamePasswordAuthMethodSubNegotiationParams.password).toByteArray());
                outStream.flush();
                Response.newInstanceFrom(inStream);
            } catch (Throwable ignored) {
            }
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

    private static final class Holder<T> {

        private T object;

        public Holder() {
        }

        public T get() {
            return this.object;
        }

        public void set(final T obj) {
            this.object = obj;
        }

    }

}