package nema.encryption_methods;

import nema.Encryptable;
import nema.Nema;

/**
 @author EMAM
 @version 1.0.0
 */
public class RLRotationEncryption implements Encryptable {

       private static final byte MINIMUM_PART_SIZE = 4;
       private static final byte MINIMUM_ROTATION_TIMES = 2;

       public static RLRotationEncryption instance;


       public static RLRotationEncryption getInstance(byte[] key) {
//              String key = Nema.Functions.bytesToHex(k);

              boolean isRight = 0 == (key[0] >> 3 & 0b01); // k[1]
              int partSize = MINIMUM_PART_SIZE + key[1]; // k[4:7]
              int rotationTimes = MINIMUM_ROTATION_TIMES + key[2]; // k[8:11]

              if ( instance == null ) {
                     instance = new RLRotationEncryption(partSize , rotationTimes , isRight);
              }
              if ( instance.isRight != isRight
                      || instance.partSize != partSize
                      || instance.rotationTimes != rotationTimes ) {
                     instance = new RLRotationEncryption(partSize , rotationTimes , isRight);
              }
              return instance;
       }

       private final int partSize;
       private final int rotationTimes;
       private final boolean isRight;


       public RLRotationEncryption(int partSize , int rotationTimes , boolean isRight) {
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


       private String rotateRight(String string , int times) {
              if ( string.length() < 2 ) {
                     return string;
              }
              if ( times <= 0 ) {
                     return string;
              }
              string = string.charAt(string.length() - 1) + string.substring(0 , string.length() - 1);
              return rotateRight(string , times - 1);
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
