package nema.encryption_methods;

import java.util.Arrays;
import nema.Encryptable;

/**
 @author EMAM
 @version 1.0.0
 */
public class ConcatenationEncryption implements Encryptable {

       /**
        the number of characters in the first string to concatenate with the
        second string
        */
       private int digetsNo1;
       /**
        the number of characters in the second string to concatenate with the
        first string
        */
       private int digetsNo2;


       /**
        Interleaves the first {@code digitsNo1} elements of the first half with
        the first {@code digitsNo2} of the second half, recursively.
        Construct one per call; instances are stateless and thread-safe.

        @param digitsNo1 number of units taken from the first half per round
        @param digitsNo2 number of units taken from the second half per round
        */
       public ConcatenationEncryption(int digitsNo1 , int digitsNo2) {
              if ( digitsNo1 <= 0 || digitsNo2 <= 0 ) {
                     throw new IllegalArgumentException("digits must be positive");
              }
              this.digetsNo1 = digitsNo1;
              this.digetsNo2 = digitsNo2;
       }


       /** @return a new stateless instance (no shared singleton) */
       public static ConcatenationEncryption getInstance(int d1 , int d2) {
              return new ConcatenationEncryption(d1 , d2);
       }


       /** @return a new stateless instance with equal split sizes */
       public static ConcatenationEncryption getInstance(int d) {
              return new ConcatenationEncryption(d , d);
       }


       /**
        Splits {@code message} in half and interleaves the two halves.

        @param message bytes to encrypt

        @return interleaved bytes
        */
       @Override
       public byte[] encrypt(byte[] message) {
              int half = message.length / 2;
              byte[] a = Arrays.copyOfRange(message , 0 , half);
              byte[] b = Arrays.copyOfRange(message , half , message.length);
              return interleave(a , b , digetsNo1 , digetsNo2);
       }


       /**
        Exact inverse of {@link #encrypt(byte[])}; de-interleaves the halves and
        rejoins them.

        @param hexMessage ciphertext from {@link #encrypt(byte[])}

        @return original bytes
        */
       @Override
       public byte[] decrypt(byte[] hexMessage) {
              int total = hexMessage.length;
              // Reconstruct the split point: encrypt took `half` from a and
              // (total - half) from b, so a has floor(total/2) elements.
              int half = total / 2;
              byte[] a = new byte[half];
              byte[] b = new byte[total - half];
              int ai = 0, bi = 0, src = 0;
              while ( src < total ) {
                     int takeA = Math.min(digetsNo1 , half - ai);
                     int takeB = Math.min(digetsNo2 , (total - half) - bi);
                     for ( int i = 0 ; i < takeA ; i++ ) {
                            a[ai++] = hexMessage[src++];
                     }
                     for ( int i = 0 ; i < takeB ; i++ ) {
                            b[bi++] = hexMessage[src++];
                     }
                     if ( takeA == 0 && takeB == 0 ) {
                            break;
                     }
              }
              byte[] out = new byte[total];
              System.arraycopy(a , 0 , out , 0 , a.length);
              System.arraycopy(b , 0 , out , a.length , b.length);
              return out;
       }


       /**
        Interleaves {@code a} and {@code b} in chunks of {@code d1}/{@code d2},
        padding with the shorter array's remaining tail.

        @param a first half
        @param b second half
        @param d1 chunk size taken from a
        @param d2 chunk size taken from b

        @return interleaved array of length a.length + b.length
        */
       private static byte[] interleave(byte[] a , byte[] b , int d1 , int d2) {
              byte[] out = new byte[a.length + b.length];
              int ai = 0, bi = 0, pos = 0;
              while ( ai < a.length || bi < b.length ) {
                     int takeA = Math.min(d1 , a.length - ai);
                     for ( int i = 0 ; i < takeA ; i++ ) {
                            out[pos++] = a[ai++];
                     }
                     int takeB = Math.min(d2 , b.length - bi);
                     for ( int i = 0 ; i < takeB ; i++ ) {
                            out[pos++] = b[bi++];
                     }
              }
              return out;
       }

}
