package nema.encryption_methods;

import nema.Encryptable;
import nema.Nema;

/**
 @author EMAM
 @version 1.0.0
 */
public class SwitchEncryption implements Encryptable {

       private static final int DEFAULT_DIGITS_TO_SWITCH = 4;
       private int digitsToSwitch;


       public SwitchEncryption() {
              this(DEFAULT_DIGITS_TO_SWITCH);
       }


       public SwitchEncryption(int digitsToSwitch) {
              this.digitsToSwitch = Math.max(DEFAULT_DIGITS_TO_SWITCH, digitsToSwitch);
       }


       @Override
       public byte[] decrypt(byte[] message) {
              return encrypt(message);
       }


       @Override
       public byte[] encrypt(byte[] m) {
              String message = Nema.Functions.bytesToHex(m);

              String encryptedMessage = "";

              while ( message.length() > 0 ) {
                     // the minimum length to xor between
                     int minLength = Math.min(message.length() , digitsToSwitch / Encryptable.LETTER_SIZE);
                     // part of the message represented by hex digits
                     String messagePart = message.substring(message.length() - minLength);
                     // encrypt function between the key and the message
                     String switchedMessagePart = switchChars(messagePart);
                     // concatenate the part that encrypted
                     encryptedMessage = switchedMessagePart + encryptedMessage;
                     // cut the part that encrypted
                     message = message.substring(0 , message.length() - minLength);
              }

              return Nema.Functions.hexToBytes(encryptedMessage);
       }


       private String switchChars(String str) {
              String firstHalf = str.substring(0 , str.length() / 2);
              String secondHalf = str.substring(str.length() / 2);
              return secondHalf + firstHalf;
       }

}
