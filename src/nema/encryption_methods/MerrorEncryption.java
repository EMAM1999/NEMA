package nema.encryption_methods;

import nema.Encryptable;
import nema.Nema;

/**
 @author EMAM
 @version 1.0.0
 */
public class MerrorEncryption implements Encryptable {

       private static final byte MINIMUM_PART_SIZE = 4;

       private final int partSize;

       private static MerrorEncryption instance;


       public static MerrorEncryption getInstance(byte[] key) {
              int no = MINIMUM_PART_SIZE + key[1] / 4;
              if ( instance == null || instance.partSize != no ) {
                     instance = new MerrorEncryption(no);
              }
              return instance;
       }


       private MerrorEncryption(int bitsNo) {
              this.partSize = bitsNo;
       }


       @Override
       public byte[] decrypt(byte[] message) {
              return encrypt(message);
       }


       @Override
       public byte[] encrypt(byte[] message) {
              String hexMessage = Nema.Functions.bytesToHex(message);

//        checkValidation(hexMessage);
              String encryptedMessage = "";
              int len = this.partSize;
              while ( hexMessage.length() >= len ) {
                     encryptedMessage += merror(hexMessage.substring(0 , len));
                     hexMessage = hexMessage.substring(len);
              }
              encryptedMessage += merror(hexMessage);
              // int len = Math.min(hexMessage.length() , this.bitsNo);
              return Nema.Functions.hexToBytes(encryptedMessage);
       }


       private String merror(String str) {
              String reversed = "";
              for ( int i = 0 ; i < str.length() ; i++ ) {
                     reversed = str.charAt(i) + reversed;
              }
              return reversed;
       }

}
