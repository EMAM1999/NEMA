package nema.encryption_methods;

import nema.Encryptable;
import nema.Nema;

/**
 @author EMAM
 @version 1.0.0
 */
public class MoveEncryption implements Encryptable {

       public static final String MOVING_KEY = "94637d52a1f0c8e";
       private final String TEMP_VALUE = "#";

       private static MoveEncryption instance;


       public static MoveEncryption getInstance() {
              if ( instance == null ) {
                     instance = new MoveEncryption();
              }
              return instance;
       }


       @Override
       public byte[] encrypt(byte[] message) {
//        checkValidation(hexMessage);
              String hexMessage = Nema.Functions.bytesToHex(message);

              hexMessage = hexMessage.replaceAll(MOVING_KEY.charAt(0) + "" , TEMP_VALUE);
              for ( int i = 0 ; i < MOVING_KEY.length() - 1 ; i++ ) {
                     hexMessage = hexMessage.replaceAll(MOVING_KEY.charAt(i + 1) + "" , MOVING_KEY.charAt(i) + "");
              }
              String encryptedMessage = hexMessage.replaceAll(TEMP_VALUE , MOVING_KEY.charAt(MOVING_KEY.length() - 1) + "");

              return Nema.Functions.hexToBytes(encryptedMessage);
       }


       @Override
       public byte[] decrypt(byte[] message) {
              String hexMessage = Nema.Functions.bytesToHex(message);

//        checkValidation(hexMessage);
              hexMessage = hexMessage.replaceAll(MOVING_KEY.charAt(MOVING_KEY.length() - 1) + "" , TEMP_VALUE);
              for ( int i = MOVING_KEY.length() - 1 ; i > 0 ; i-- ) {
                     hexMessage = hexMessage.replaceAll(MOVING_KEY.charAt(i - 1) + "" , MOVING_KEY.charAt(i) + "");
              }
              String encryptedMessage = hexMessage.replaceAll(TEMP_VALUE , MOVING_KEY.charAt(0) + "");

              return Nema.Functions.hexToBytes(encryptedMessage);
       }

}
