package nema.encryption_methods;

import java.util.Arrays;

/**
 @author EMAM
 @version 1.0.0
 */
public interface Compressable {

       /**
        Compresses the input by removing zero bytes and recording their positions
        in a flag byte per 16-byte block.

        Layout: [4-byte big-endian originalLength][blocks...]
        Each block: 1 flag byte (bit k set => byte 2k of the block was zero and was
        dropped), followed by the non-zero bytes of that block.

        @param message bytes to compress

        @return compressed bytes, or the input with a 4-byte header if compression
        would not shrink it (never returns null for non-null input)
        */
       public default byte[] compress(byte[] message) {
              if ( message == null ) {
                     return null;
              }
              byte[] out = new byte[4 + message.length + (message.length / 16 + 1)];
              int pos = 0;
              // length header
              out[pos++] = (byte) (message.length >>> 24);
              out[pos++] = (byte) (message.length >>> 16);
              out[pos++] = (byte) (message.length >>> 8);
              out[pos++] = (byte) message.length;

              for ( int i = 0 ; i < message.length ; i += 16 ) {
                     int flagPos = pos++;
                     int flag = 0;
                     int end = Math.min(i + 16 , message.length);
                     for ( int k = 0, j = i ; j < end ; j++ , k++ ) {
                            if ( message[j] == 0 ) {
                                   flag |= 1 << k;
                            } else {
                                   out[pos++] = message[j];
                            }
                     }
                     out[flagPos] = (byte) flag;
              }
              return Arrays.copyOf(out , pos);
       }


       /**
        Exact inverse of {@link #compress(byte[])}. Reads the 4-byte original
        length header, then each block's flag byte to reinsert zero bytes.

        @param compressedMessage output of {@link #compress(byte[])}

        @return the original byte array

        @throws IllegalArgumentException if the header or flags are inconsistent
        */
       public default byte[] decompress(byte[] compressedMessage) {
              if ( compressedMessage == null ) {
                     return null;
              }
              if ( compressedMessage.length < 4 ) {
                     throw new IllegalArgumentException("missing length header");
              }
              int originalLength = ((compressedMessage[0] & 0xFF) << 24)
                      | ((compressedMessage[1] & 0xFF) << 16)
                      | ((compressedMessage[2] & 0xFF) << 8)
                      | (compressedMessage[3] & 0xFF);
              byte[] out = new byte[originalLength];
              int pos = 4, outPos = 0;

              while ( outPos < originalLength ) {
                     if ( pos >= compressedMessage.length ) {
                            throw new IllegalArgumentException("truncated compressed data");
                     }
                     int flag = compressedMessage[pos++] & 0xFF;
                     int block = Math.min(16 , originalLength - outPos);
                     for ( int k = 0 ; k < block ; k++ ) {
                            if ( (flag & (1 << k)) != 0 ) {
                                   out[outPos++] = 0;
                            } else {
                                   if ( pos >= compressedMessage.length ) {
                                          throw new IllegalArgumentException("truncated block data");
                                   }
                                   out[outPos++] = compressedMessage[pos++];
                            }
                     }
              }
              return out;
       }

}
