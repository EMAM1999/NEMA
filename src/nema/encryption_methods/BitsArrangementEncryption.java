package nema.encryption_methods;

import java.util.Arrays;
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


          @Override
          public byte[] decrypt(byte[] hexMessage) {
                    System.out.println(getClass().getName());
                    return randomizeTheBits(hexMessage , 3 , 1 , 0 , 2 , 7 , 5 , 4 , 6);
          }


          @Override
          public byte[] encrypt(byte[] message) {
                    System.out.println(getClass().getName());
                    return randomizeTheBits(message , 2 , 1 , 3 , 0 , 6 , 5 , 7 , 4);
          }


          private byte[] randomizeTheBits(byte[] input , int... nums) {
                 System.out.println(Arrays.asList(input));
                    byte[] result = new byte[input.length];
                    for ( int i = 0 ; i < input.length ; i++ ) {
                              byte numByte = input[i];
                              String temp = Integer.toBinaryString(numByte);
                              String numStr = "";
                              for ( int num : nums ) {
                                        numStr += temp.charAt(num);
                              }
                              result[i] = (byte) Integer.parseInt(numStr , 2);
                    }
                    return result;
          }

}
