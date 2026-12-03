package nema.encryption_methods;

import nema.Encryptable;

/**
 @author EMAM
 @version 2.0.0
 */
public class BitsArrangementEncryption implements Encryptable {

       private static BitsArrangementEncryption instance;


       public static BitsArrangementEncryption getInstance() {
              if ( instance == null ) {
                     instance = new BitsArrangementEncryption();
              }
              return instance;
       }


       /**
        Applies a fixed 8-bit permutation to every byte of the input.
        Bit 7 of the output comes from bit (7 - perm[0]) of the input, etc.

        @param input the bytes to permute
        @param perm an array of 8 distinct indices 0..7; perm[i] is the source
        bit index (0 = LSB, 7 = MSB) for output bit (7 - i)

        @return a new array with each byte permuted; input is not modified
        */
       private static byte[] permuteBits(byte[] input , int[] perm) {
              byte[] result = new byte[input.length];
              for ( int i = 0 ; i < input.length ; i++ ) {
                     int b = input[i] & 0xFF;
                     int r = 0;
                     for ( int out = 0 ; out < 8 ; out++ ) {
                            r |= ((b >> perm[out]) & 1) << out;
                     }
                     result[i] = (byte) r;
              }
              return result;
       }


       @Override
       public byte[] encrypt(byte[] message) {
              return permuteBits(message , new int[] { 0 , 2 , 3 , 1 , 4 , 7 , 5 , 6 });
       }


       @Override
       public byte[] decrypt(byte[] hexMessage) {
              return permuteBits(hexMessage , new int[] { 0 , 3 , 1 , 2 , 4 , 6 , 7 , 5 }); // inverse
       }

}
