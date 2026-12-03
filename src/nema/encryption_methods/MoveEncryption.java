package nema.encryption_methods;

import java.nio.charset.StandardCharsets;
import nema.Encryptable;

/**
 @author EMAM
 @version 1.0.0
 */
/**
 Rotates the hex-digit alphabet by one position, using the characters of
 {@link #MOVING_KEY} as a permutation. Encryption maps MOVING_KEY[i] to
 MOVING_KEY[i-1] (with wraparound); decryption reverses it.
 */
public class MoveEncryption implements Encryptable {

       public static final String MOVING_KEY = "946b37d52a1f0c8e";

       private static final byte[] HEX = "0123456789abcdef".getBytes(StandardCharsets.US_ASCII);
       private final byte[] encryptTable = new byte[128];
       private final byte[] decryptTable = new byte[128];


       public MoveEncryption() {
              java.util.Arrays.fill(encryptTable , (byte) 0);
              java.util.Arrays.fill(decryptTable , (byte) 0);
              for ( int i = 0 ; i < HEX.length ; i++ ) {
                     char from = MOVING_KEY.charAt(i);
                     char to = MOVING_KEY.charAt((i + MOVING_KEY.length() - 1) % MOVING_KEY.length());
                     encryptTable[from] = (byte) to;
                     decryptTable[to] = (byte) from;
              }
       }


       /**
        Applies the forward substitution table to each byte.

        @param message bytes; any byte not in MOVING_KEY is passed through

        @return substituted bytes
        */
       @Override
       public byte[] encrypt(byte[] message) {
              return substitute(message , encryptTable);
       }


       /**
        Applies the inverse substitution table; exact inverse of
        {@link #encrypt(byte[])}.

        @param message ciphertext

        @return original bytes
        */
       @Override
       public byte[] decrypt(byte[] message) {
              return substitute(message , decryptTable);
       }


       /**
        Maps each byte through {@code table}, leaving unmapped bytes unchanged.

        @param in input bytes
        @param table 128-entry lookup table

        @return mapped bytes
        */
       private static byte[] substitute(byte[] in , byte[] table) {
              byte[] out = new byte[in.length];
              for ( int i = 0 ; i < in.length ; i++ ) {
                     byte b = in[i];
                     out[i] = (b >= 0 && b < 128 && table[b] != 0) ? table[b] : b;
              }
              return out;
       }

}
