package com.github.ontio.core.payload;

import com.github.ontio.common.Helper;
import com.github.ontio.core.transaction.Transaction;
import com.github.ontio.io.BinaryReader;
import com.github.ontio.io.BinaryWriter;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class EIP155Test {
    // Ethereum mainnet legacy tx
    // 0xc2d018922e1d372a8e5cc6c9e11d66ad06dc97e2618061cd33d6ef100d1eca9f
    private static final String RAW_TX = "f86c53850ba43b740083028b0a94"
            + "f5bec430576ff1b82e44ddb5a1c93f6f9d0884f3"
            + "87ae99ac0251e4008026"
            + "a04a01471f7a7a5550b58c839970cf61076a51608cdef73b803f1833cf1f316842"
            + "a05fca4a763c2c5c7f1edff3da49fddbace10414d28de8869136a3232984ea8484";
    private static final String SENDER = "ea193cb28cf6150b4cbaf0cfe7b39241e28091a7";

    @Test
    public void deserializeLegacyMainnetTx() throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        BinaryWriter writer = new BinaryWriter(bos);
        writer.writeVarBytes(Helper.hexToBytes(RAW_TX));
        BinaryReader reader = new BinaryReader(new ByteArrayInputStream(bos.toByteArray()));

        Transaction tx = EIP155.deserializeEIP155(reader);

        assertTrue(tx instanceof EIP155);
        assertEquals(83, tx.nonce);
        assertEquals(50_000_000_000L, tx.gasPrice);
        assertEquals(166_666L, tx.gasLimit);
        assertEquals(SENDER, Helper.toHexString(tx.payer.toArray()));
    }
}
