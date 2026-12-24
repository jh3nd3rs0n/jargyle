package com.github.jh3nd3rs0n.jargyle.server.internal.server.socks5;

import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.Method;
import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.MethodSubNegotiationException;
import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.Methods;
import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.gssapiauthmethod.*;
import com.github.jh3nd3rs0n.jargyle.server.Configuration;
import com.github.jh3nd3rs0n.jargyle.server.GssEnvironment;
import com.github.jh3nd3rs0n.jargyle.server.Settings;
import com.github.jh3nd3rs0n.jargyle.server.Socks5SettingSpecConstants;
import com.github.jh3nd3rs0n.jargyle.test.help.net.Server;
import org.ietf.jgss.*;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.Timeout;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.junit.Assert.assertNotNull;

public class GssapiAuthMethodSubNegotiatorIT {

    @Rule
    public Timeout globalTimeout = Timeout.builder()
            .withTimeout(60, TimeUnit.SECONDS)
            .withLookingForStuckThread(true)
            .build();

    private static Configuration newConfigurationUsingSocks5GssapiAuthMethod(
            final GssapiAuthMethodSubNegotiationParams params) {
        return Configuration.newUnmodifiableInstance(Settings.of(
                Socks5SettingSpecConstants.SOCKS5_METHODS.newSetting(
                        Methods.of(Method.GSSAPI)),
                Socks5SettingSpecConstants.SOCKS5_GSSAPIAUTHMETHOD_NEC_REFERENCE_IMPL.newSetting(
                        params.necReferenceImpl),
                Socks5SettingSpecConstants.SOCKS5_GSSAPIAUTHMETHOD_PROTECTION_LEVELS.newSetting(
                        params.protectionLevels),
                Socks5SettingSpecConstants.SOCKS5_GSSAPIAUTHMETHOD_SUGGESTED_INTEG.newSetting(
                        params.suggestedInteg),
                Socks5SettingSpecConstants.SOCKS5_GSSAPIAUTHMETHOD_SUGGESTED_CONF.newSetting(
                        params.suggestedConf)));
    }

    @BeforeClass
    public static void setUpBeforeClass() throws IOException {
        GssEnvironment.setUpBeforeClass(GssapiAuthMethodSubNegotiatorIT.class);
    }

    @AfterClass
    public static void tearDownAfterClass() throws IOException {
        GssEnvironment.tearDownAfterClass(GssapiAuthMethodSubNegotiatorIT.class);
    }

    private static void testClientServerGssapiAuthMethodSubNegotiation(
            final GssapiAuthMethodSubNegotiationTester clientGssapiAuthMethodSubNegotiationTester,
            final GssapiAuthMethodSubNegotiationTester serverGssapiAuthMethodSubNegotiationTester,
            final GssapiAuthMethodSubNegotiationResultsTester gssapiAuthMethodSubNegotiationResultsTester)
            throws IOException, ExecutionException, InterruptedException, TimeoutException {
        Server server = new Server(
                new Server.DefaultServerSocketFactory(),
                0,
                new GssapiAuthMethodSubNegotiationServerWorkerFactory(serverGssapiAuthMethodSubNegotiationTester));
        Socket socket = null;
        try {
            server.start();
            InetAddress serverInetAddress = server.getInetAddress();
            int serverPort = server.getPort();
            socket = new Socket(serverInetAddress, serverPort);
            clientGssapiAuthMethodSubNegotiationTester.testGssapiAuthMethodSubNegotiation(
                    socket);
            gssapiAuthMethodSubNegotiationResultsTester.testGssapiAuthMethodSubNegotiationResults();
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
    public void testSubNegotiateSocketConfiguration01() throws IOException, ExecutionException, InterruptedException, TimeoutException {
        CompletableFuture<MethodSubNegotiationResults> methodSubNegotiationResultsHolder = new CompletableFuture<>();
        GssapiAuthMethodSubNegotiationParams clientParams = new GssapiAuthMethodSubNegotiationParams();
        clientParams.necReferenceImpl = false;
        clientParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.SELECTIVE_INTEG_OR_CONF,
                ProtectionLevel.REQUIRED_INTEG_AND_CONF,
                ProtectionLevel.REQUIRED_INTEG,
                ProtectionLevel.NONE);
        clientParams.suggestedInteg = 1;
        clientParams.suggestedConf = true;
        GssapiAuthMethodSubNegotiationParams serverParams = new GssapiAuthMethodSubNegotiationParams();
        serverParams.necReferenceImpl = false;
        serverParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.SELECTIVE_INTEG_OR_CONF,
                ProtectionLevel.REQUIRED_INTEG_AND_CONF,
                ProtectionLevel.REQUIRED_INTEG,
                ProtectionLevel.NONE);
        serverParams.suggestedInteg = 1;
        serverParams.suggestedConf = true;
        testClientServerGssapiAuthMethodSubNegotiation(
                new ClientGssapiAuthMethodSubNegotiationTester(clientParams),
                (socket -> {
                    GssapiAuthMethodSubNegotiator gssapiAuthMethodSubNegotiator =
                            new GssapiAuthMethodSubNegotiator();
                    MethodSubNegotiationResults methodSubNegotiationResults =
                            gssapiAuthMethodSubNegotiator.subNegotiate(
                                    socket,
                                    newConfigurationUsingSocks5GssapiAuthMethod(serverParams));
                    methodSubNegotiationResultsHolder.complete(methodSubNegotiationResults);
                }),
                () -> assertNotNull(methodSubNegotiationResultsHolder.get(10, TimeUnit.SECONDS)));
    }

    @Test
    public void testSubNegotiateSocketConfiguration02() throws IOException, ExecutionException, InterruptedException, TimeoutException {
        CompletableFuture<MethodSubNegotiationResults> methodSubNegotiationResultsHolder = new CompletableFuture<>();
        GssapiAuthMethodSubNegotiationParams clientParams = new GssapiAuthMethodSubNegotiationParams();
        clientParams.necReferenceImpl = false;
        clientParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.SELECTIVE_INTEG_OR_CONF,
                ProtectionLevel.REQUIRED_INTEG_AND_CONF,
                ProtectionLevel.REQUIRED_INTEG,
                ProtectionLevel.NONE);
        clientParams.suggestedInteg = 1;
        clientParams.suggestedConf = true;
        GssapiAuthMethodSubNegotiationParams serverParams = new GssapiAuthMethodSubNegotiationParams();
        serverParams.necReferenceImpl = false;
        serverParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.NONE,
                ProtectionLevel.REQUIRED_INTEG,
                ProtectionLevel.REQUIRED_INTEG_AND_CONF,
                ProtectionLevel.SELECTIVE_INTEG_OR_CONF);
        serverParams.suggestedInteg = 1;
        serverParams.suggestedConf = true;
        testClientServerGssapiAuthMethodSubNegotiation(
                new ClientGssapiAuthMethodSubNegotiationTester(clientParams),
                (socket -> {
                    GssapiAuthMethodSubNegotiator gssapiAuthMethodSubNegotiator =
                            new GssapiAuthMethodSubNegotiator();
                    MethodSubNegotiationResults methodSubNegotiationResults =
                            gssapiAuthMethodSubNegotiator.subNegotiate(
                                    socket,
                                    newConfigurationUsingSocks5GssapiAuthMethod(serverParams));
                    methodSubNegotiationResultsHolder.complete(methodSubNegotiationResults);
                }),
                () -> assertNotNull(methodSubNegotiationResultsHolder.get(10, TimeUnit.SECONDS)));
    }

    @Test
    public void testSubNegotiateSocketConfiguration03() throws IOException, ExecutionException, InterruptedException, TimeoutException {
        CompletableFuture<MethodSubNegotiationResults> methodSubNegotiationResultsHolder = new CompletableFuture<>();
        GssapiAuthMethodSubNegotiationParams clientParams = new GssapiAuthMethodSubNegotiationParams();
        clientParams.necReferenceImpl = false;
        clientParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.NONE,
                ProtectionLevel.REQUIRED_INTEG,
                ProtectionLevel.REQUIRED_INTEG_AND_CONF,
                ProtectionLevel.SELECTIVE_INTEG_OR_CONF);
        clientParams.suggestedInteg = 1;
        clientParams.suggestedConf = true;
        GssapiAuthMethodSubNegotiationParams serverParams = new GssapiAuthMethodSubNegotiationParams();
        serverParams.necReferenceImpl = false;
        serverParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.SELECTIVE_INTEG_OR_CONF,
                ProtectionLevel.REQUIRED_INTEG_AND_CONF,
                ProtectionLevel.REQUIRED_INTEG,
                ProtectionLevel.NONE);
        serverParams.suggestedInteg = 1;
        serverParams.suggestedConf = true;
        testClientServerGssapiAuthMethodSubNegotiation(
                new ClientGssapiAuthMethodSubNegotiationTester(clientParams),
                (socket -> {
                    GssapiAuthMethodSubNegotiator gssapiAuthMethodSubNegotiator =
                            new GssapiAuthMethodSubNegotiator();
                    MethodSubNegotiationResults methodSubNegotiationResults =
                            gssapiAuthMethodSubNegotiator.subNegotiate(
                                    socket,
                                    newConfigurationUsingSocks5GssapiAuthMethod(serverParams));
                    methodSubNegotiationResultsHolder.complete(methodSubNegotiationResults);
                }),
                () -> assertNotNull(methodSubNegotiationResultsHolder.get(10, TimeUnit.SECONDS)));
    }

    @Test
    public void testSubNegotiateSocketConfiguration04() throws IOException, ExecutionException, InterruptedException, TimeoutException {
        CompletableFuture<MethodSubNegotiationResults> methodSubNegotiationResultsHolder = new CompletableFuture<>();
        GssapiAuthMethodSubNegotiationParams clientParams = new GssapiAuthMethodSubNegotiationParams();
        clientParams.necReferenceImpl = false;
        clientParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.SELECTIVE_INTEG_OR_CONF,
                ProtectionLevel.REQUIRED_INTEG_AND_CONF,
                ProtectionLevel.REQUIRED_INTEG,
                ProtectionLevel.NONE);
        clientParams.suggestedInteg = 1;
        clientParams.suggestedConf = true;
        GssapiAuthMethodSubNegotiationParams serverParams = new GssapiAuthMethodSubNegotiationParams();
        serverParams.necReferenceImpl = false;
        serverParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.REQUIRED_INTEG_AND_CONF,
                ProtectionLevel.REQUIRED_INTEG,
                ProtectionLevel.NONE);
        serverParams.suggestedInteg = 0;
        serverParams.suggestedConf = false;
        testClientServerGssapiAuthMethodSubNegotiation(
                new ClientGssapiAuthMethodSubNegotiationTester(clientParams),
                (socket -> {
                    GssapiAuthMethodSubNegotiator gssapiAuthMethodSubNegotiator =
                            new GssapiAuthMethodSubNegotiator();
                    MethodSubNegotiationResults methodSubNegotiationResults =
                            gssapiAuthMethodSubNegotiator.subNegotiate(
                                    socket,
                                    newConfigurationUsingSocks5GssapiAuthMethod(serverParams));
                    methodSubNegotiationResultsHolder.complete(methodSubNegotiationResults);
                }),
                () -> assertNotNull(methodSubNegotiationResultsHolder.get(10, TimeUnit.SECONDS)));
    }

    @Test
    public void testSubNegotiateSocketConfiguration05() throws IOException, ExecutionException, InterruptedException, TimeoutException {
        CompletableFuture<MethodSubNegotiationResults> methodSubNegotiationResultsHolder = new CompletableFuture<>();
        GssapiAuthMethodSubNegotiationParams clientParams = new GssapiAuthMethodSubNegotiationParams();
        clientParams.necReferenceImpl = true;
        clientParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.SELECTIVE_INTEG_OR_CONF,
                ProtectionLevel.REQUIRED_INTEG_AND_CONF,
                ProtectionLevel.REQUIRED_INTEG,
                ProtectionLevel.NONE);
        clientParams.suggestedInteg = 1;
        clientParams.suggestedConf = true;
        GssapiAuthMethodSubNegotiationParams serverParams = new GssapiAuthMethodSubNegotiationParams();
        serverParams.necReferenceImpl = true;
        serverParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.SELECTIVE_INTEG_OR_CONF,
                ProtectionLevel.REQUIRED_INTEG_AND_CONF,
                ProtectionLevel.REQUIRED_INTEG,
                ProtectionLevel.NONE);
        serverParams.suggestedInteg = 1;
        serverParams.suggestedConf = true;
        testClientServerGssapiAuthMethodSubNegotiation(
                new ClientGssapiAuthMethodSubNegotiationTester(clientParams),
                (socket -> {
                    GssapiAuthMethodSubNegotiator gssapiAuthMethodSubNegotiator =
                            new GssapiAuthMethodSubNegotiator();
                    MethodSubNegotiationResults methodSubNegotiationResults =
                            gssapiAuthMethodSubNegotiator.subNegotiate(
                                    socket,
                                    newConfigurationUsingSocks5GssapiAuthMethod(serverParams));
                    methodSubNegotiationResultsHolder.complete(methodSubNegotiationResults);
                }),
                () -> assertNotNull(methodSubNegotiationResultsHolder.get(10, TimeUnit.SECONDS)));
    }

    @Test
    public void testSubNegotiateSocketConfiguration06() throws IOException, ExecutionException, InterruptedException, TimeoutException {
        CompletableFuture<MethodSubNegotiationResults> methodSubNegotiationResultsHolder = new CompletableFuture<>();
        GssapiAuthMethodSubNegotiationParams clientParams = new GssapiAuthMethodSubNegotiationParams();
        clientParams.necReferenceImpl = true;
        clientParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.SELECTIVE_INTEG_OR_CONF,
                ProtectionLevel.REQUIRED_INTEG_AND_CONF,
                ProtectionLevel.REQUIRED_INTEG,
                ProtectionLevel.NONE);
        clientParams.suggestedInteg = 1;
        clientParams.suggestedConf = true;
        GssapiAuthMethodSubNegotiationParams serverParams = new GssapiAuthMethodSubNegotiationParams();
        serverParams.necReferenceImpl = true;
        serverParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.NONE,
                ProtectionLevel.REQUIRED_INTEG,
                ProtectionLevel.REQUIRED_INTEG_AND_CONF,
                ProtectionLevel.SELECTIVE_INTEG_OR_CONF);
        serverParams.suggestedInteg = 1;
        serverParams.suggestedConf = true;
        testClientServerGssapiAuthMethodSubNegotiation(
                new ClientGssapiAuthMethodSubNegotiationTester(clientParams),
                (socket -> {
                    GssapiAuthMethodSubNegotiator gssapiAuthMethodSubNegotiator =
                            new GssapiAuthMethodSubNegotiator();
                    MethodSubNegotiationResults methodSubNegotiationResults =
                            gssapiAuthMethodSubNegotiator.subNegotiate(
                                    socket,
                                    newConfigurationUsingSocks5GssapiAuthMethod(serverParams));
                    methodSubNegotiationResultsHolder.complete(methodSubNegotiationResults);
                }),
                () -> assertNotNull(methodSubNegotiationResultsHolder.get(10, TimeUnit.SECONDS)));
    }

    @Test
    public void testSubNegotiateSocketConfiguration07() throws IOException, ExecutionException, InterruptedException, TimeoutException {
        CompletableFuture<MethodSubNegotiationResults> methodSubNegotiationResultsHolder = new CompletableFuture<>();
        GssapiAuthMethodSubNegotiationParams clientParams = new GssapiAuthMethodSubNegotiationParams();
        clientParams.necReferenceImpl = true;
        clientParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.NONE,
                ProtectionLevel.REQUIRED_INTEG,
                ProtectionLevel.REQUIRED_INTEG_AND_CONF,
                ProtectionLevel.SELECTIVE_INTEG_OR_CONF);
        clientParams.suggestedInteg = 1;
        clientParams.suggestedConf = true;
        GssapiAuthMethodSubNegotiationParams serverParams = new GssapiAuthMethodSubNegotiationParams();
        serverParams.necReferenceImpl = true;
        serverParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.SELECTIVE_INTEG_OR_CONF,
                ProtectionLevel.REQUIRED_INTEG_AND_CONF,
                ProtectionLevel.REQUIRED_INTEG,
                ProtectionLevel.NONE);
        serverParams.suggestedInteg = 1;
        serverParams.suggestedConf = true;
        testClientServerGssapiAuthMethodSubNegotiation(
                new ClientGssapiAuthMethodSubNegotiationTester(clientParams),
                (socket -> {
                    GssapiAuthMethodSubNegotiator gssapiAuthMethodSubNegotiator =
                            new GssapiAuthMethodSubNegotiator();
                    MethodSubNegotiationResults methodSubNegotiationResults =
                            gssapiAuthMethodSubNegotiator.subNegotiate(
                                    socket,
                                    newConfigurationUsingSocks5GssapiAuthMethod(serverParams));
                    methodSubNegotiationResultsHolder.complete(methodSubNegotiationResults);
                }),
                () -> assertNotNull(methodSubNegotiationResultsHolder.get(10, TimeUnit.SECONDS)));
    }

    @Test
    public void testSubNegotiateSocketConfiguration08() throws IOException, ExecutionException, InterruptedException, TimeoutException {
        CompletableFuture<MethodSubNegotiationResults> methodSubNegotiationResultsHolder = new CompletableFuture<>();
        GssapiAuthMethodSubNegotiationParams clientParams = new GssapiAuthMethodSubNegotiationParams();
        clientParams.necReferenceImpl = true;
        clientParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.SELECTIVE_INTEG_OR_CONF,
                ProtectionLevel.REQUIRED_INTEG_AND_CONF,
                ProtectionLevel.REQUIRED_INTEG,
                ProtectionLevel.NONE);
        clientParams.suggestedInteg = 1;
        clientParams.suggestedConf = true;
        GssapiAuthMethodSubNegotiationParams serverParams = new GssapiAuthMethodSubNegotiationParams();
        serverParams.necReferenceImpl = true;
        serverParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.REQUIRED_INTEG_AND_CONF,
                ProtectionLevel.REQUIRED_INTEG,
                ProtectionLevel.NONE);
        serverParams.suggestedInteg = 0;
        serverParams.suggestedConf = false;
        testClientServerGssapiAuthMethodSubNegotiation(
                new ClientGssapiAuthMethodSubNegotiationTester(clientParams),
                (socket -> {
                    GssapiAuthMethodSubNegotiator gssapiAuthMethodSubNegotiator =
                            new GssapiAuthMethodSubNegotiator();
                    MethodSubNegotiationResults methodSubNegotiationResults =
                            gssapiAuthMethodSubNegotiator.subNegotiate(
                                    socket,
                                    newConfigurationUsingSocks5GssapiAuthMethod(serverParams));
                    methodSubNegotiationResultsHolder.complete(methodSubNegotiationResults);
                }),
                () -> assertNotNull(methodSubNegotiationResultsHolder.get(10, TimeUnit.SECONDS)));
    }

    @Test(expected = MethodSubNegotiationException.class)
    public void testSubNegotiateSocketConfigurationForMethodSubNegotiationException01() throws IOException, ExecutionException, InterruptedException, TimeoutException {
        CompletableFuture<MethodSubNegotiationException> methodSubNegotiationExceptionHolder = new CompletableFuture<>();
        GssapiAuthMethodSubNegotiationParams clientParams = new GssapiAuthMethodSubNegotiationParams();
        clientParams.necReferenceImpl = false;
        clientParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.SELECTIVE_INTEG_OR_CONF,
                ProtectionLevel.REQUIRED_INTEG_AND_CONF,
                ProtectionLevel.REQUIRED_INTEG,
                ProtectionLevel.NONE);
        clientParams.suggestedInteg = 1;
        clientParams.suggestedConf = true;
        GssapiAuthMethodSubNegotiationParams serverParams = new GssapiAuthMethodSubNegotiationParams();
        serverParams.necReferenceImpl = false;
        serverParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.SELECTIVE_INTEG_OR_CONF,
                ProtectionLevel.REQUIRED_INTEG_AND_CONF,
                ProtectionLevel.REQUIRED_INTEG,
                ProtectionLevel.NONE);
        serverParams.suggestedInteg = 1;
        serverParams.suggestedConf = true;
        testClientServerGssapiAuthMethodSubNegotiation(
                (socket -> {
                    OutputStream outStream = socket.getOutputStream();
                    outStream.write(AuthenticationMessage.newInstance(
                            Token.newInstance(new byte[]{})).toByteArray());
                    outStream.flush();
                }),
                (socket -> {
                    GssapiAuthMethodSubNegotiator gssapiAuthMethodSubNegotiator =
                            new GssapiAuthMethodSubNegotiator();
                    try {
                        gssapiAuthMethodSubNegotiator.subNegotiate(
                                socket,
                                newConfigurationUsingSocks5GssapiAuthMethod(serverParams));
                        methodSubNegotiationExceptionHolder.completeExceptionally(
                                new AssertionError(
                                        "expected method sub-negotiation to fail"));
                    } catch (MethodSubNegotiationException e) {
                        methodSubNegotiationExceptionHolder.complete(e);
                    } catch (Throwable t) {
                        methodSubNegotiationExceptionHolder.completeExceptionally(t);
                    }
                }),
                () -> {
                    throw methodSubNegotiationExceptionHolder.get(10, TimeUnit.SECONDS);
                });
    }

    @Test(expected = MethodSubNegotiationException.class)
    public void testSubNegotiateSocketConfigurationForMethodSubNegotiationException02() throws IOException, ExecutionException, InterruptedException, TimeoutException {
        CompletableFuture<MethodSubNegotiationException> methodSubNegotiationExceptionHolder = new CompletableFuture<>();
        GssapiAuthMethodSubNegotiationParams clientParams = new GssapiAuthMethodSubNegotiationParams();
        clientParams.necReferenceImpl = false;
        clientParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.SELECTIVE_INTEG_OR_CONF,
                ProtectionLevel.REQUIRED_INTEG_AND_CONF,
                ProtectionLevel.REQUIRED_INTEG,
                ProtectionLevel.NONE);
        clientParams.suggestedInteg = 1;
        clientParams.suggestedConf = true;
        GssapiAuthMethodSubNegotiationParams serverParams = new GssapiAuthMethodSubNegotiationParams();
        serverParams.necReferenceImpl = false;
        serverParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.SELECTIVE_INTEG_OR_CONF,
                ProtectionLevel.REQUIRED_INTEG_AND_CONF,
                ProtectionLevel.REQUIRED_INTEG,
                ProtectionLevel.NONE);
        serverParams.suggestedInteg = 1;
        serverParams.suggestedConf = true;
        testClientServerGssapiAuthMethodSubNegotiation(
                (socket -> {
                    GSSContext context = null;
                    GSSException contextDisposeException = null;
                    try {
                        GSSManager manager = GSSManager.getInstance();
                        String server = GssEnvironment.SERVICE_NAME;
                        GSSName serverName = manager.createName(server, null);
                        Oid mechanismOid = new Oid(GssEnvironment.MECHANISM_OID);
                        context = manager.createContext(
                                serverName,
                                mechanismOid,
                                null,
                                GSSContext.DEFAULT_LIFETIME);
                        context.requestMutualAuth(true);
                        context.requestConf(true);
                        context.requestInteg(true);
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
                                    throw new IOException(
                                            "server aborted process of context "
                                                    + "establishment");
                                }
                                token = message.getToken().getBytes();
                            }
                        }
                        boolean necReferenceImpl = clientParams.necReferenceImpl;
                        token = new byte[]{(byte) 0xff};
                        if (!necReferenceImpl) {
                            token = context.wrap(token, 0, token.length,
                                    new MessageProp(0, true));
                        }
                        outStream.write(ProtectionLevelNegotiationMessage.newInstance(
                                Token.newInstance(token)).toByteArray());
                        outStream.flush();
                    } catch (IOException e) {
                        throw e;
                    } catch (Throwable t) {
                        throw new IOException(t);
                    } finally {
                        if (context != null) {
                            try {
                                context.dispose();
                            } catch (GSSException e) {
                                contextDisposeException = e;
                            }
                        }
                    }
                    if (contextDisposeException != null) {
                        throw new IOException(contextDisposeException);
                    }
                }),
                (socket -> {
                    GssapiAuthMethodSubNegotiator gssapiAuthMethodSubNegotiator =
                            new GssapiAuthMethodSubNegotiator();
                    try {
                        gssapiAuthMethodSubNegotiator.subNegotiate(
                                socket,
                                newConfigurationUsingSocks5GssapiAuthMethod(serverParams));
                        methodSubNegotiationExceptionHolder.completeExceptionally(
                                new AssertionError(
                                        "expected method sub-negotiation to fail"));
                    } catch (MethodSubNegotiationException e) {
                        methodSubNegotiationExceptionHolder.complete(e);
                    } catch (Throwable t) {
                        methodSubNegotiationExceptionHolder.completeExceptionally(t);
                    }
                }),
                () -> {
                    throw methodSubNegotiationExceptionHolder.get(10, TimeUnit.SECONDS);
                });
    }

    @FunctionalInterface
    private interface GssapiAuthMethodSubNegotiationResultsTester {

        void testGssapiAuthMethodSubNegotiationResults() throws IOException, ExecutionException, InterruptedException, TimeoutException;

    }

    @FunctionalInterface
    private interface GssapiAuthMethodSubNegotiationTester {

        void testGssapiAuthMethodSubNegotiation(
                final Socket socket) throws IOException;

    }

    private static final class ClientGssapiAuthMethodSubNegotiationTester implements GssapiAuthMethodSubNegotiationTester {

        private final GssapiAuthMethodSubNegotiationParams gssapiAuthMethodSubNegotiationParams;

        public ClientGssapiAuthMethodSubNegotiationTester(
                final GssapiAuthMethodSubNegotiationParams params) {
            this.gssapiAuthMethodSubNegotiationParams = params;
        }

        @Override
        public void testGssapiAuthMethodSubNegotiation(
                final Socket socket) throws IOException {
            GSSContext context = null;
            GSSException contextDisposeException = null;
            try {
                GSSManager manager = GSSManager.getInstance();
                String server = GssEnvironment.SERVICE_NAME;
                GSSName serverName = manager.createName(server, null);
                Oid mechanismOid = new Oid(GssEnvironment.MECHANISM_OID);
                context = manager.createContext(
                        serverName,
                        mechanismOid,
                        null,
                        GSSContext.DEFAULT_LIFETIME);
                context.requestMutualAuth(true);
                context.requestConf(true);
                context.requestInteg(true);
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
                            throw new IOException(
                                    "server aborted process of context "
                                            + "establishment");
                        }
                        token = message.getToken().getBytes();
                    }
                }
                boolean necReferenceImpl =
                        this.gssapiAuthMethodSubNegotiationParams.necReferenceImpl;
                ProtectionLevels protectionLevels =
                        this.gssapiAuthMethodSubNegotiationParams.protectionLevels;
                token = new byte[]{protectionLevels.getFirst().byteValue()};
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
                    throw new MethodSubNegotiationException(Method.GSSAPI, e);
                }
                if (!protectionLevels.contains(protectionLevelSelection)) {
                    throw new IOException(
                            String.format(
                                    "server selected %s which is not acceptable "
                                            + "by this socket",
                                    protectionLevelSelection));
                }
            } catch (IOException e) {
                throw e;
            } catch (Throwable t) {
                throw new IOException(t);
            } finally {
                if (context != null) {
                    try {
                        context.dispose();
                    } catch (GSSException e) {
                        contextDisposeException = e;
                    }
                }
            }
            if (contextDisposeException != null) {
                throw new IOException(contextDisposeException);
            }
        }

    }

    private static final class GssapiAuthMethodSubNegotiationParams {

        private boolean necReferenceImpl = false;
        private ProtectionLevels protectionLevels = ProtectionLevels.of(
                ProtectionLevel.SELECTIVE_INTEG_OR_CONF,
                ProtectionLevel.REQUIRED_INTEG_AND_CONF,
                ProtectionLevel.REQUIRED_INTEG,
                ProtectionLevel.NONE);
        private int suggestedInteg = 0;
        private boolean suggestedConf = false;

    }

    private static final class GssapiAuthMethodSubNegotiationServerWorker extends Server.Worker {

        private final GssapiAuthMethodSubNegotiationTester serverGssapiAuthMethodSubNegotiationTester;

        public GssapiAuthMethodSubNegotiationServerWorker(
                final Socket clientSock,
                final GssapiAuthMethodSubNegotiationTester gssapiAuthMethodSubNegotiationTester) {
            super(clientSock);
            this.serverGssapiAuthMethodSubNegotiationTester = gssapiAuthMethodSubNegotiationTester;
        }

        @Override
        protected void doWork() throws IOException {
            this.serverGssapiAuthMethodSubNegotiationTester.testGssapiAuthMethodSubNegotiation(
                    this.getClientSocket());
        }

    }

    private static final class GssapiAuthMethodSubNegotiationServerWorkerFactory extends Server.WorkerFactory {

        private final GssapiAuthMethodSubNegotiationTester serverGssapiAuthMethodSubNegotiationTester;

        public GssapiAuthMethodSubNegotiationServerWorkerFactory(
                final GssapiAuthMethodSubNegotiationTester gssapiAuthMethodSubNegotiationTester) {
            this.serverGssapiAuthMethodSubNegotiationTester = gssapiAuthMethodSubNegotiationTester;
        }

        @Override
        public Server.Worker newWorker(final Socket clientSocket) {
            return new GssapiAuthMethodSubNegotiationServerWorker(
                    clientSocket,
                    this.serverGssapiAuthMethodSubNegotiationTester);
        }

    }

}