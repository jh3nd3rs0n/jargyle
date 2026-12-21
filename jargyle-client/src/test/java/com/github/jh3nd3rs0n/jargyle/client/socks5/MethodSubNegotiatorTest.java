package com.github.jh3nd3rs0n.jargyle.client.socks5;

import com.github.jh3nd3rs0n.jargyle.protocolbase.socks5.Method;
import org.junit.Assert;
import org.junit.Test;

import static org.junit.Assert.*;

public class MethodSubNegotiatorTest {

    @Test
    public void testGetInstanceMethod01() {
        Assert.assertNotNull(MethodSubNegotiator.getInstance(Method.GSSAPI));
    }

    @Test
    public void testGetInstanceMethod02() {
        Assert.assertNotNull(MethodSubNegotiator.getInstance(Method.NO_ACCEPTABLE_METHODS));
    }

    @Test
    public void testGetInstanceMethod03() {
        Assert.assertNotNull(MethodSubNegotiator.getInstance(Method.NO_AUTHENTICATION_REQUIRED));
    }

    @Test
    public void testGetInstanceMethod04() {
        Assert.assertNotNull(MethodSubNegotiator.getInstance(Method.USERNAME_PASSWORD));
    }

}