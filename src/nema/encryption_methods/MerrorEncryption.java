package nema.encryption_methods;

import nema.Block;
import nema.Encryptable;

/**
 @author EMAM
 @version 1.0.0
 */
public class MerrorEncryption implements Encryptable {

       private static final byte MINIMUM_PART_SIZE = 4;

       private final int partSize;


       public MerrorEncryption(byte[] key) {
              int num = MINIMUM_PART_SIZE + key[1] / 4;
              this.partSize = num;
       }


       @Override
       public byte[] decrypt(byte[] message) {
              return encrypt(message);
       }


       @Override
       public byte[] encrypt(byte[] message) {
              String hexMessage = Block.bytesToHex(message);

//        checkValidation(hexMessage);
              String encryptedMessage = "";
              int len = this.partSize;
              while ( hexMessage.length() >= len ) {
                     encryptedMessage += merror(hexMessage.substring(0 , len));
                     hexMessage = hexMessage.substring(len);
              }
              encryptedMessage += merror(hexMessage);
              // int len = Math.min(hexMessage.length() , this.bitsNo);
              return Block.hexToBytes(encryptedMessage);
       }


       private String merror(String str) {
              return new StringBuilder(str).reverse().toString();
       }

}
