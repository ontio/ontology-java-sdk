package com.github.ontio.crypto;

import com.github.ontio.account.Account;
import com.github.ontio.sdk.exception.SDKException;
import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class SignatureTest {

    @Test
    public void parseUnsigned64ByteSignatureUsesDefaultScheme() throws Exception {
        byte[] data = new byte[64];
        Arrays.fill(data, (byte) 0x22);

        Signature sig = new Signature(data);

        assertEquals(SignatureScheme.SHA256WITHECDSA, sig.getScheme());
        assertArrayEquals(data, sig.getValue());
    }

    @Test
    public void parseEcdsaSignatureWithSchemeByte() throws Exception {
        byte[] value = new byte[64];
        Arrays.fill(value, (byte) 0x11);
        byte[] data = new byte[65];
        data[0] = (byte) SignatureScheme.SHA256WITHECDSA.ordinal();
        System.arraycopy(value, 0, data, 1, 64);

        Signature sig = new Signature(data);

        assertEquals(SignatureScheme.SHA256WITHECDSA, sig.getScheme());
        assertArrayEquals(value, sig.getValue());
    }

    @Test
    public void parseSm2SignatureRoundTrip() throws Exception {
        Account account = new Account(SignatureScheme.SM3WITHSM2);
        byte[] data = account.generateSignature("hello".getBytes(), SignatureScheme.SM3WITHSM2, null);

        Signature sig = new Signature(data);

        assertEquals(SignatureScheme.SM3WITHSM2, sig.getScheme());
        assertEquals(64, sig.getValue().length);
        assertArrayEquals(data, sig.toBytes());
        assertTrue(account.verifySignature("hello".getBytes(), data));
    }

    @Test(expected = SDKException.class)
    public void rejectNull() throws Exception {
        new Signature((byte[]) null);
    }

    @Test(expected = Exception.class)
    public void rejectEmpty() throws Exception {
        new Signature(new byte[0]);
    }

    @Test(expected = Exception.class)
    public void rejectTooShort() throws Exception {
        new Signature(new byte[63]);
    }

    @Test(expected = Exception.class)
    public void rejectEcdsaWithWrongLength() throws Exception {
        byte[] data = new byte[66];
        data[0] = (byte) SignatureScheme.SHA256WITHECDSA.ordinal();
        new Signature(data);
    }

    @Test(expected = SDKException.class)
    public void rejectUnknownScheme() throws Exception {
        byte[] data = new byte[65];
        data[0] = (byte) 200;
        new Signature(data);
    }

    @Test(expected = Exception.class)
    public void rejectSm2WithoutIdTerminator() throws Exception {
        byte[] data = new byte[82];
        data[0] = (byte) SignatureScheme.SM3WITHSM2.ordinal();
        Arrays.fill(data, 1, data.length, (byte) 0x33);
        new Signature(data);
    }

    @Test(expected = Exception.class)
    public void rejectSm2WithWrongValueLength() throws Exception {
        byte[] data = new byte[66];
        data[0] = (byte) SignatureScheme.SM3WITHSM2.ordinal();
        data[1] = (byte) 0x11; // one-byte ID
        data[2] = 0;           // ID terminator
        // only 63 bytes left for the signature value
        new Signature(data);
    }
}
