package nema.encryption_methods;

import nema.Block;
import nema.Encryptable;

/**
 @author EMAM
 @version 1.0.0
 */
public class MatrixInverseEncryption implements Encryptable {

       @Override
       public byte[] decrypt(byte[] hexMessage) {
              return encrypt(hexMessage);
       }


       @Override
       public byte[] encrypt(byte[] message) {
              String hexMessage = Block.bytesToHex(message);

//              checkValidation(hexMessage);
              String encryptedMessage = "";

              for ( int i = 0 ; i < hexMessage.length() ; i++ ) {
                     String binary = Block.hexToBin(hexMessage.charAt(i) + "");
                     binary = inverseChars(binary);

                     String inversedHex = Integer.toHexString(Integer.parseInt(binary , 2));
                     encryptedMessage += inversedHex;
              }

              return Block.hexToBytes(encryptedMessage);
       }


       private String inverseChars(String binary) {
              char c1 = binary.charAt(0);
              char c2 = binary.charAt(1);
              char c3 = binary.charAt(2);
              char c4 = binary.charAt(3);

              // swap first and last number
              char c = c1;
              c1 = c4;
              c4 = c;
              // complement second and third number
              c2 = c2 == '1' ? '0' : '1';
              c3 = c3 == '1' ? '0' : '1';

              return "" + c1 + c2 + c3 + c4;
       }

}
