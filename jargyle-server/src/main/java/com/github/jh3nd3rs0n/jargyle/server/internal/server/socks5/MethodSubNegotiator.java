package com.github.jh3nd3rs0n.jargyle.server.internal.server.socks5;

import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.Method;
import com.github.jh3nd3rs0n.jargyle.server.Configuration;

import java.io.IOException;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

/**
 * Performs further SOCKS5 method negotiation.
 */
abstract class MethodSubNegotiator {

    /**
     * The {@code Map} of {@code MethodSubNegotiator}s each associated by
     * their {@code Method}.
     */
    private static final Map<Method, MethodSubNegotiator> METHOD_SUB_NEGOTIATORS_MAP =
            new HashMap<>();

    /**
     * The {@code ReentrantLock} used for controlling access to
     * initialization.
     */
    private static final ReentrantLock REENTRANT_LOCK = new ReentrantLock();

    /**
     * The {@code boolean} value to indicate if initialization has been
     * completed.
     */
    private static boolean initialized = false;
    /**
     * The {@code Method}.
     */
    private final Method method;

    /**
     * Constructs a {@code MethodSubNegotiator} with the provided
     * {@code Method}.
     *
     * @param meth the provided {@code Method}
     */
    public MethodSubNegotiator(final Method meth) {
        this.method = meth;
    }

    /**
     * Returns the {@code MethodSubNegotiator} for the provided
     * {@code Method}. An {@code IllegalArgumentException} is thrown if there
     * is no {@code MethodSubNegotiator} for the provided {@code Method}.
     *
     * @param meth the provided {@code Method}
     * @return the {@code MethodSubNegotiator} for the provided
     * {@code Method}
     */
    public static MethodSubNegotiator getInstance(final Method meth) {
        Objects.requireNonNull(meth);
        initializeIfNotInitialized();
        MethodSubNegotiator methodSubNegotiator = METHOD_SUB_NEGOTIATORS_MAP.get(
                meth);
        if (methodSubNegotiator != null) {
            return methodSubNegotiator;
        }
        String str = METHOD_SUB_NEGOTIATORS_MAP.keySet().stream()
                .map(Method::toString)
                .collect(Collectors.joining(", "));
        throw new IllegalArgumentException(String.format(
                "expected method must be one of the following values: %s. "
                        + "actual value is %s",
                str,
                meth));
    }

    /**
     * Initialize static fields if they are not initialized.
     */
    private static void initializeIfNotInitialized() {
        REENTRANT_LOCK.lock();
        try {
            if (initialized) {
                return;
            }
            put(new GssapiAuthMethodSubNegotiator());
            put(new NoAcceptableMethodsMethodSubNegotiator());
            put(new NoAuthenticationRequiredMethodSubNegotiator());
            put(new UsernamePasswordAuthMethodSubNegotiator());
            initialized = true;
        } finally {
            REENTRANT_LOCK.unlock();
        }
    }

    /**
     * Puts the provided {@code MethodSubNegotiator} and its {@code Method} in
     * the {@code Map} of {@code MethodSubNegotiator}s each associated by
     * their {@code Method}.
     *
     * @param methodSubNegotiator the provided {@code MethodSubNegotiator}
     */
    private static void put(final MethodSubNegotiator methodSubNegotiator) {
        METHOD_SUB_NEGOTIATORS_MAP.put(
                methodSubNegotiator.getMethod(), methodSubNegotiator);
    }

    /**
     * Returns the {@code Method}.
     *
     * @return the {@code Method}
     */
    public Method getMethod() {
        return this.method;
    }

    /**
     * Performs further negotiation with the provided {@code Socket} to the
     * client and the provided {@code Configuration}. A
     * {@code MethodSubNegotiationResults} instance is returned from the
     * resulting negotiation.
     *
     * @param socket        the provided {@code Socket} to the client
     * @param configuration the provided {@code Configuration}
     * @return a {@code MethodSubNegotiationResults} instance from the
     * resulting negotiation
     * @throws IOException if an error occurs when performing further
     *                     negotiation
     */
    public abstract MethodSubNegotiationResults subNegotiate(
            final Socket socket,
            final Configuration configuration) throws IOException;

}
