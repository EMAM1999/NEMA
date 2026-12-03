package nema.encryption_methods;

import nema.Encryptable;
import nema.Nema;

/**
 @author EMAM
 @version 1.0.0
 */
public class RLRotationEncryption implements Encryptable {

       private final int partSize;
       private final int rotationTimes;
       private final boolean isRight;

       private static final byte MINIMUM_PART_SIZE = 4;
       private static final byte MINIMUM_ROTATION_TIMES = 2;


       public RLRotationEncryption(byte[] key) {
              boolean isRight = 0 == (key[0] >> 3 & 0b01); // k[1]
              int partSize = Math.max(MINIMUM_PART_SIZE , key[1]); // k[4:7]
              int rotationTimes = Math.max(MINIMUM_ROTATION_TIMES ,key[2]); // k[8:11]

              this.partSize = partSize;
              this.rotationTimes = rotationTimes;
              this.isRight = isRight;
       }


       @Override
       public byte[] decrypt(byte[] message) {
              String hexMessage = Nema.Functions.bytesToHex(message);

//              checkValidation(hexMessage);
              String binMessage = Nema.Functions.hexToBin(hexMessage , true);
              String decryptedBinMessage = (isRight)
                      ? rotateLeft(binMessage , partSize , rotationTimes)
                      : rotateRight(binMessage , partSize , rotationTimes);

              String decryptedHexMessage = Nema.Functions.binToHex(decryptedBinMessage);

              return Nema.Functions.hexToBytes(decryptedHexMessage);
       }


       @Override
       public byte[] encrypt(byte[] message) {
              String hexMessage = Nema.Functions.bytesToHex(message);

//              checkValidation(hexMessage);
              String binMessage = Nema.Functions.hexToBin(hexMessage , true);
              String encryptedBinMessage = (isRight)
                      ? rotateRight(binMessage , partSize , rotationTimes)
                      : rotateLeft(binMessage , partSize , rotationTimes);

              String encryptedMessage = Nema.Functions.binToHex(encryptedBinMessage);

              return Nema.Functions.hexToBytes(encryptedMessage);
       }


       private String rotateRight(String string , int partSize , int shiftDistance) {
              if ( string.length() < 2 ) {
                     return string;
              }
              String rotatedString = "";

              for ( int i = 0, j = 0 ; i < string.length() ; i += partSize , j++ ) {
                     String partString = Nema.Functions.partString(string , partSize , j);
                     String rotatedPartString = rotateRight(partString , shiftDistance);
                     rotatedString += rotatedPartString;
              }

              return rotatedString;
       }


       private String rotateLeft(String string , int partSize , int shiftDistance) {
              if ( string.length() < 2 ) {
                     return string;
              }
              String rotatedString = "";

              for ( int i = 0, j = 0 ; i < string.length() ; i += partSize , j++ ) {
                     String partString = Nema.Functions.partString(string , partSize , j);
                     String rotatedPartString = rotateLeft(partString , shiftDistance);
                     rotatedString += rotatedPartString;
              }

              return rotatedString;
       }


       /**
        Rotates {@code s} right by {@code times} characters.

        @param s the string
        @param times non-negative rotation count

        @return rotated string
        */
       private static String rotateRight(String s , int times) {
              if ( s.length() < 2 ) {
                     return s;
              }
              int k = times % s.length();
              return s.substring(s.length() - k) + s.substring(0 , s.length() - k);
       }


       private String rotateLeft(String string , int times) {
              if ( string.length() < 2 ) {
                     return string;
              }
              if ( times <= 0 ) {
                     return string;
              }
              string = string.substring(1) + string.charAt(0);
              return rotateLeft(string , times - 1);
       }

}
