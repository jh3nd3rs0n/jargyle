package com.github.jh3nd3rs0n.jargyle.client.socks5;

import com.github.jh3nd3rs0n.jargyle.client.GssEnvironment;
import com.github.jh3nd3rs0n.jargyle.client.Properties;
import com.github.jh3nd3rs0n.jargyle.client.Socks5PropertySpecConstants;
import com.github.jh3nd3rs0n.jargyle.common.net.Host;
import com.github.jh3nd3rs0n.jargyle.common.net.Port;
import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.Method;
import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.MethodEncapsulation;
import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.MethodSubNegotiationException;
import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.Methods;
import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.gssapiauthmethod.*;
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

import static org.junit.Assert.assertNotNull;

public class GssapiAuthMethodSubNegotiatorIT {

    @Rule
    public Timeout globalTimeout = Timeout.builder()
            .withTimeout(60, TimeUnit.SECONDS)
            .withLookingForStuckThread(true)
            .build();

    private static Socks5ClientAgent newSocks5ClientAgentUsingSocks5GssapiAuthMethod(
            final Socket socket,
            final GssapiAuthMethodSubNegotiationParams params) {
        Properties properties = Properties.of(
                Socks5PropertySpecConstants.SOCKS5_METHODS.newProperty(
                        Methods.of(Method.GSSAPI)),
                Socks5PropertySpecConstants.SOCKS5_GSSAPIAUTHMETHOD_MECHANISM_OID.newPropertyWithParsedValue(
                        GssEnvironment.MECHANISM_OID),
                Socks5PropertySpecConstants.SOCKS5_GSSAPIAUTHMETHOD_SERVICE_NAME.newProperty(
                        GssEnvironment.SERVICE_NAME),
                Socks5PropertySpecConstants.SOCKS5_GSSAPIAUTHMETHOD_NEC_REFERENCE_IMPL.newProperty(
                        params.necReferenceImpl),
                Socks5PropertySpecConstants.SOCKS5_GSSAPIAUTHMETHOD_PROTECTION_LEVELS.newProperty(
                        params.protectionLevels),
                Socks5PropertySpecConstants.SOCKS5_GSSAPIAUTHMETHOD_SUGGESTED_INTEG.newProperty(
                        params.suggestedInteg),
                Socks5PropertySpecConstants.SOCKS5_GSSAPIAUTHMETHOD_SUGGESTED_CONF.newProperty(
                        params.suggestedConf));
        return new Socks5ClientAgent(
                new Socks5Client(
                        new Socks5ServerUri(
                                null,
                                Host.newInstance(socket.getInetAddress().getHostAddress()),
                                Port.valueOf(socket.getPort())),
                        properties));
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
            final GssapiAuthMethodSubNegotiationTester serverGssapiAuthMethodSubNegotiationTester)
            throws IOException {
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
    public void testSubNegotiateSocketSocks5ClientAgent01() throws IOException, ExecutionException, InterruptedException {
        CompletableFuture<MethodEncapsulation> methodEncapsulationHolder = new CompletableFuture<>();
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
                (socket) -> {
                    GssapiAuthMethodSubNegotiator gssapiAuthMethodSubNegotiator =
                            new GssapiAuthMethodSubNegotiator();
                    MethodEncapsulation methodEncapsulation = gssapiAuthMethodSubNegotiator.subNegotiate(
                            socket,
                            newSocks5ClientAgentUsingSocks5GssapiAuthMethod(
                                    socket,
                                    clientParams));
                    methodEncapsulationHolder.complete(methodEncapsulation);
                },
                new ServerGssapiAuthMethodSubNegotiationTester(serverParams));
        assertNotNull(methodEncapsulationHolder.get());
    }

    @Test
    public void testSubNegotiateSocketSocks5ClientAgent02() throws IOException, ExecutionException, InterruptedException {
        CompletableFuture<MethodEncapsulation> methodEncapsulationHolder = new CompletableFuture<>();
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
                (socket) -> {
                    GssapiAuthMethodSubNegotiator gssapiAuthMethodSubNegotiator =
                            new GssapiAuthMethodSubNegotiator();
                    MethodEncapsulation methodEncapsulation = gssapiAuthMethodSubNegotiator.subNegotiate(
                            socket,
                            newSocks5ClientAgentUsingSocks5GssapiAuthMethod(
                                    socket,
                                    clientParams));
                    methodEncapsulationHolder.complete(methodEncapsulation);
                },
                new ServerGssapiAuthMethodSubNegotiationTester(serverParams));
        assertNotNull(methodEncapsulationHolder.get());
    }

    @Test
    public void testSubNegotiateSocketSocks5ClientAgent03() throws IOException, ExecutionException, InterruptedException {
        CompletableFuture<MethodEncapsulation> methodEncapsulationHolder = new CompletableFuture<>();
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
                (socket) -> {
                    GssapiAuthMethodSubNegotiator gssapiAuthMethodSubNegotiator =
                            new GssapiAuthMethodSubNegotiator();
                    MethodEncapsulation methodEncapsulation = gssapiAuthMethodSubNegotiator.subNegotiate(
                            socket,
                            newSocks5ClientAgentUsingSocks5GssapiAuthMethod(
                                    socket,
                                    clientParams));
                    methodEncapsulationHolder.complete(methodEncapsulation);
                },
                new ServerGssapiAuthMethodSubNegotiationTester(serverParams));
        assertNotNull(methodEncapsulationHolder.get());
    }

    @Test
    public void testSubNegotiateSocketSocks5ClientAgent04() throws IOException, ExecutionException, InterruptedException {
        CompletableFuture<MethodEncapsulation> methodEncapsulationHolder = new CompletableFuture<>();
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
                (socket) -> {
                    GssapiAuthMethodSubNegotiator gssapiAuthMethodSubNegotiator =
                            new GssapiAuthMethodSubNegotiator();
                    MethodEncapsulation methodEncapsulation = gssapiAuthMethodSubNegotiator.subNegotiate(
                            socket,
                            newSocks5ClientAgentUsingSocks5GssapiAuthMethod(
                                    socket,
                                    clientParams));
                    methodEncapsulationHolder.complete(methodEncapsulation);
                },
                new ServerGssapiAuthMethodSubNegotiationTester(serverParams));
        assertNotNull(methodEncapsulationHolder.get());
    }

    @Test
    public void testSubNegotiateSocketSocks5ClientAgent05() throws IOException, ExecutionException, InterruptedException {
        CompletableFuture<MethodEncapsulation> methodEncapsulationHolder = new CompletableFuture<>();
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
                (socket) -> {
                    GssapiAuthMethodSubNegotiator gssapiAuthMethodSubNegotiator =
                            new GssapiAuthMethodSubNegotiator();
                    MethodEncapsulation methodEncapsulation = gssapiAuthMethodSubNegotiator.subNegotiate(
                            socket,
                            newSocks5ClientAgentUsingSocks5GssapiAuthMethod(
                                    socket,
                                    clientParams));
                    methodEncapsulationHolder.complete(methodEncapsulation);
                },
                new ServerGssapiAuthMethodSubNegotiationTester(serverParams));
        assertNotNull(methodEncapsulationHolder.get());
    }

    @Test
    public void testSubNegotiateSocketSocks5ClientAgent06() throws IOException, ExecutionException, InterruptedException {
        CompletableFuture<MethodEncapsulation> methodEncapsulationHolder = new CompletableFuture<>();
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
                (socket) -> {
                    GssapiAuthMethodSubNegotiator gssapiAuthMethodSubNegotiator =
                            new GssapiAuthMethodSubNegotiator();
                    MethodEncapsulation methodEncapsulation = gssapiAuthMethodSubNegotiator.subNegotiate(
                            socket,
                            newSocks5ClientAgentUsingSocks5GssapiAuthMethod(
                                    socket,
                                    clientParams));
                    methodEncapsulationHolder.complete(methodEncapsulation);
                },
                new ServerGssapiAuthMethodSubNegotiationTester(serverParams));
        assertNotNull(methodEncapsulationHolder.get());
    }

    @Test(expected = MethodSubNegotiationException.class)
    public void testSubNegotiateSocketSocks5ClientAgentForMethodSubNegotiationException01() throws IOException, ExecutionException, InterruptedException {
        CompletableFuture<MethodEncapsulation> methodEncapsulationHolder = new CompletableFuture<>();
        GssapiAuthMethodSubNegotiationParams clientParams = new GssapiAuthMethodSubNegotiationParams();
        clientParams.necReferenceImpl = false;
        clientParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.NONE);
        clientParams.suggestedInteg = 0;
        clientParams.suggestedConf = false;
        GssapiAuthMethodSubNegotiationParams serverParams = new GssapiAuthMethodSubNegotiationParams();
        serverParams.necReferenceImpl = false;
        serverParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.REQUIRED_INTEG,
                ProtectionLevel.REQUIRED_INTEG_AND_CONF,
                ProtectionLevel.SELECTIVE_INTEG_OR_CONF);
        serverParams.suggestedInteg = 0;
        serverParams.suggestedConf = false;
        testClientServerGssapiAuthMethodSubNegotiation(
                (socket) -> {
                    GssapiAuthMethodSubNegotiator gssapiAuthMethodSubNegotiator =
                            new GssapiAuthMethodSubNegotiator();
                    MethodEncapsulation methodEncapsulation = gssapiAuthMethodSubNegotiator.subNegotiate(
                            socket,
                            newSocks5ClientAgentUsingSocks5GssapiAuthMethod(
                                    socket,
                                    clientParams));
                    methodEncapsulationHolder.complete(methodEncapsulation);
                },
                new ServerGssapiAuthMethodSubNegotiationTester(serverParams));
        assertNotNull(methodEncapsulationHolder.get());
    }

    @Test(expected = MethodSubNegotiationException.class)
    public void testSubNegotiateSocketSocks5ClientAgentForMethodSubNegotiationException02() throws IOException, ExecutionException, InterruptedException {
        CompletableFuture<MethodEncapsulation> methodEncapsulationHolder = new CompletableFuture<>();
        GssapiAuthMethodSubNegotiationParams clientParams = new GssapiAuthMethodSubNegotiationParams();
        clientParams.necReferenceImpl = false;
        clientParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.REQUIRED_INTEG);
        clientParams.suggestedInteg = 0;
        clientParams.suggestedConf = false;
        GssapiAuthMethodSubNegotiationParams serverParams = new GssapiAuthMethodSubNegotiationParams();
        serverParams.necReferenceImpl = false;
        serverParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.NONE,
                ProtectionLevel.REQUIRED_INTEG_AND_CONF,
                ProtectionLevel.SELECTIVE_INTEG_OR_CONF);
        serverParams.suggestedInteg = 0;
        serverParams.suggestedConf = false;
        testClientServerGssapiAuthMethodSubNegotiation(
                (socket) -> {
                    GssapiAuthMethodSubNegotiator gssapiAuthMethodSubNegotiator =
                            new GssapiAuthMethodSubNegotiator();
                    MethodEncapsulation methodEncapsulation = gssapiAuthMethodSubNegotiator.subNegotiate(
                            socket,
                            newSocks5ClientAgentUsingSocks5GssapiAuthMethod(
                                    socket,
                                    clientParams));
                    methodEncapsulationHolder.complete(methodEncapsulation);
                },
                new ServerGssapiAuthMethodSubNegotiationTester(serverParams));
        assertNotNull(methodEncapsulationHolder.get());
    }

    @Test(expected = MethodSubNegotiationException.class)
    public void testSubNegotiateSocketSocks5ClientAgentForMethodSubNegotiationException03() throws IOException, ExecutionException, InterruptedException {
        CompletableFuture<MethodEncapsulation> methodEncapsulationHolder = new CompletableFuture<>();
        GssapiAuthMethodSubNegotiationParams clientParams = new GssapiAuthMethodSubNegotiationParams();
        clientParams.necReferenceImpl = false;
        clientParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.REQUIRED_INTEG_AND_CONF);
        clientParams.suggestedInteg = 0;
        clientParams.suggestedConf = false;
        GssapiAuthMethodSubNegotiationParams serverParams = new GssapiAuthMethodSubNegotiationParams();
        serverParams.necReferenceImpl = false;
        serverParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.NONE,
                ProtectionLevel.REQUIRED_INTEG,
                ProtectionLevel.SELECTIVE_INTEG_OR_CONF);
        serverParams.suggestedInteg = 0;
        serverParams.suggestedConf = false;
        testClientServerGssapiAuthMethodSubNegotiation(
                (socket) -> {
                    GssapiAuthMethodSubNegotiator gssapiAuthMethodSubNegotiator =
                            new GssapiAuthMethodSubNegotiator();
                    MethodEncapsulation methodEncapsulation = gssapiAuthMethodSubNegotiator.subNegotiate(
                            socket,
                            newSocks5ClientAgentUsingSocks5GssapiAuthMethod(
                                    socket,
                                    clientParams));
                    methodEncapsulationHolder.complete(methodEncapsulation);
                },
                new ServerGssapiAuthMethodSubNegotiationTester(serverParams));
        assertNotNull(methodEncapsulationHolder.get());
    }

    @Test(expected = MethodSubNegotiationException.class)
    public void testSubNegotiateSocketSocks5ClientAgentForMethodSubNegotiationException04() throws IOException, ExecutionException, InterruptedException {
        CompletableFuture<MethodEncapsulation> methodEncapsulationHolder = new CompletableFuture<>();
        GssapiAuthMethodSubNegotiationParams clientParams = new GssapiAuthMethodSubNegotiationParams();
        clientParams.necReferenceImpl = false;
        clientParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.SELECTIVE_INTEG_OR_CONF);
        clientParams.suggestedInteg = 0;
        clientParams.suggestedConf = false;
        GssapiAuthMethodSubNegotiationParams serverParams = new GssapiAuthMethodSubNegotiationParams();
        serverParams.necReferenceImpl = false;
        serverParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.NONE,
                ProtectionLevel.REQUIRED_INTEG,
                ProtectionLevel.REQUIRED_INTEG_AND_CONF);
        serverParams.suggestedInteg = 0;
        serverParams.suggestedConf = false;
        testClientServerGssapiAuthMethodSubNegotiation(
                (socket) -> {
                    GssapiAuthMethodSubNegotiator gssapiAuthMethodSubNegotiator =
                            new GssapiAuthMethodSubNegotiator();
                    MethodEncapsulation methodEncapsulation = gssapiAuthMethodSubNegotiator.subNegotiate(
                            socket,
                            newSocks5ClientAgentUsingSocks5GssapiAuthMethod(
                                    socket,
                                    clientParams));
                    methodEncapsulationHolder.complete(methodEncapsulation);
                },
                new ServerGssapiAuthMethodSubNegotiationTester(serverParams));
        assertNotNull(methodEncapsulationHolder.get());
    }

    @Test(expected = MethodSubNegotiationException.class)
    public void testSubNegotiateSocketSocks5ClientAgentForMethodSubNegotiationException05() throws IOException, ExecutionException, InterruptedException {
        CompletableFuture<MethodEncapsulation> methodEncapsulationHolder = new CompletableFuture<>();
        GssapiAuthMethodSubNegotiationParams clientParams = new GssapiAuthMethodSubNegotiationParams();
        clientParams.necReferenceImpl = false;
        clientParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.NONE,
                ProtectionLevel.REQUIRED_INTEG,
                ProtectionLevel.REQUIRED_INTEG_AND_CONF,
                ProtectionLevel.SELECTIVE_INTEG_OR_CONF);
        clientParams.suggestedInteg = 0;
        clientParams.suggestedConf = false;
        GssapiAuthMethodSubNegotiationParams serverParams = new GssapiAuthMethodSubNegotiationParams();
        serverParams.necReferenceImpl = false;
        serverParams.protectionLevels = ProtectionLevels.of(
                ProtectionLevel.NONE,
                ProtectionLevel.REQUIRED_INTEG,
                ProtectionLevel.REQUIRED_INTEG_AND_CONF,
                ProtectionLevel.SELECTIVE_INTEG_OR_CONF);
        serverParams.suggestedInteg = 0;
        serverParams.suggestedConf = false;
        testClientServerGssapiAuthMethodSubNegotiation(
                (socket) -> {
                    GssapiAuthMethodSubNegotiator gssapiAuthMethodSubNegotiator =
                            new GssapiAuthMethodSubNegotiator();
                    MethodEncapsulation methodEncapsulation = gssapiAuthMethodSubNegotiator.subNegotiate(
                            socket,
                            newSocks5ClientAgentUsingSocks5GssapiAuthMethod(
                                    socket,
                                    clientParams));
                    methodEncapsulationHolder.complete(methodEncapsulation);
                },
                (socket) -> {
                    GSSContext context = null;
                    GSSException contextDisposeException = null;
                    try {
                        GSSManager manager = GSSManager.getInstance();
                        context = manager.createContext((GSSCredential) null);
                        InputStream inStream = socket.getInputStream();
                        OutputStream outStream = socket.getOutputStream();
                        byte[] token;
                        AuthenticationMessage message =
                                AuthenticationMessage.newInstanceFromClient(inStream);
                        token = message.getToken().getBytes();
                        try {
                            context.acceptSecContext(token, 0, token.length);
                        } catch (GSSException e) {
                            outStream.write(AbortMessage.INSTANCE.toByteArray());
                            outStream.flush();
                            throw e;
                        }
                        outStream.write(AbortMessage.INSTANCE.toByteArray());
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
                });
        assertNotNull(methodEncapsulationHolder.get());
    }

    @Test(expected = MethodSubNegotiationException.class)
    public void testSubNegotiateSocketSocks5ClientAgentForMethodSubNegotiationException06() throws IOException, ExecutionException, InterruptedException {
        CompletableFuture<MethodEncapsulation> methodEncapsulationHolder = new CompletableFuture<>();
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
                (socket) -> {
                    GssapiAuthMethodSubNegotiator gssapiAuthMethodSubNegotiator =
                            new GssapiAuthMethodSubNegotiator();
                    MethodEncapsulation methodEncapsulation = gssapiAuthMethodSubNegotiator.subNegotiate(
                            socket,
                            newSocks5ClientAgentUsingSocks5GssapiAuthMethod(
                                    socket,
                                    clientParams));
                    methodEncapsulationHolder.complete(methodEncapsulation);
                },
                (socket) -> {
                    GSSContext context = null;
                    GSSException contextDisposeException = null;
                    try {
                        GSSManager manager = GSSManager.getInstance();
                        context = manager.createContext((GSSCredential) null);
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
                        ProtectionLevelNegotiationMessage message =
                                ProtectionLevelNegotiationMessage.newInstanceFrom(
                                        inStream);
                        token = message.getToken().getBytes();
                        boolean necReferenceImpl =
                                serverParams.necReferenceImpl;
                        if (!necReferenceImpl) {
                            token = context.unwrap(token, 0, token.length,
                                    new MessageProp(0, true));
                        }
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
                });
        assertNotNull(methodEncapsulationHolder.get());
    }

    @Test(expected = MethodSubNegotiationException.class)
    public void testSubNegotiateSocketSocks5ClientAgentForMethodSubNegotiationException07() throws IOException, ExecutionException, InterruptedException {
        CompletableFuture<MethodEncapsulation> methodEncapsulationHolder = new CompletableFuture<>();
        testClientServerGssapiAuthMethodSubNegotiation(
                (socket) -> {
                    GssapiAuthMethodSubNegotiator gssapiAuthMethodSubNegotiator =
                            new GssapiAuthMethodSubNegotiator();
                    MethodEncapsulation methodEncapsulation = gssapiAuthMethodSubNegotiator.subNegotiate(
                            socket,
                            null);
                    methodEncapsulationHolder.complete(methodEncapsulation);
                },
                Socket::shutdownOutput);
        assertNotNull(methodEncapsulationHolder.get());
    }

    @FunctionalInterface
    private interface GssapiAuthMethodSubNegotiationTester {

        void testGssapiAuthMethodSubNegotiation(
                final Socket socket) throws IOException;

    }

    private static final class GssapiAuthMethodSubNegotiationParams {

        private boolean necReferenceImpl = false;
        private ProtectionLevels protectionLevels = ProtectionLevels.of(
                ProtectionLevel.SELECTIVE_INTEG_OR_CONF,
                ProtectionLevel.REQUIRED_INTEG_AND_CONF,
                ProtectionLevel.REQUIRED_INTEG,
                ProtectionLevel.NONE);
        private int suggestedInteg = 1;
        private boolean suggestedConf = true;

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

    private static final class ServerGssapiAuthMethodSubNegotiationTester implements GssapiAuthMethodSubNegotiationTester {

        private final GssapiAuthMethodSubNegotiationParams gssapiAuthMethodSubNegotiationParams;

        public ServerGssapiAuthMethodSubNegotiationTester(
                final GssapiAuthMethodSubNegotiationParams params) {
            this.gssapiAuthMethodSubNegotiationParams = params;
        }

        @Override
        public void testGssapiAuthMethodSubNegotiation(Socket socket) throws IOException {
            GSSContext context = null;
            GSSException contextDisposeException = null;
            try {
                GSSManager manager = GSSManager.getInstance();
                context = manager.createContext((GSSCredential) null);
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
                ProtectionLevelNegotiationMessage message =
                        ProtectionLevelNegotiationMessage.newInstanceFrom(
                                inStream);
                token = message.getToken().getBytes();
                boolean necReferenceImpl =
                        this.gssapiAuthMethodSubNegotiationParams.necReferenceImpl;
                if (!necReferenceImpl) {
                    token = context.unwrap(token, 0, token.length,
                            new MessageProp(0, true));
                }
                ProtectionLevel protectionLevel = ProtectionLevel.valueOfByte(token[0]);
                ProtectionLevels protectionLevels =
                        this.gssapiAuthMethodSubNegotiationParams.protectionLevels;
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

}