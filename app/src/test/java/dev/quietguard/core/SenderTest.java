package dev.quietguard.core;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class SenderTest {
    @Test public void indianHeadersLoseOperatorPrefixAndTypeSuffix() {
        assertEquals("AMAZON", Sender.name("VM-AMAZON"));
        assertEquals("SWIGGY", Sender.name("JD-SWIGGY-S"));
        assertEquals("HDFCBK", Sender.name("ax-hdfcbk-t"));
        assertEquals("620016", Sender.name("JK-620016"));
    }
    @Test public void otherSendersAreShownAsGiven() {
        assertEquals("Google", Sender.name("Google"));
        assertEquals("56161", Sender.name("56161"));
        assertEquals("+91 98765 43210", Sender.name(" +91 98765 43210 "));
        assertEquals("Meesho Business", Sender.name("Meesho Business"));
        assertEquals("", Sender.name(null));
    }
    @Test public void sameSenderInDifferentFormatsSharesAKey() {
        assertEquals(Sender.key("VM-AMAZON"), Sender.key("JD-AMAZON-S"));
        assertEquals(Sender.key("+919876543210"), Sender.key("098765 43210"));
        assertEquals("56161", Sender.key("56161"));
        assertEquals("meesho business", Sender.key("Meesho  Business"));
    }
}
