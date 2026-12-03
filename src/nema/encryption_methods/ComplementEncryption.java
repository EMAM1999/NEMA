package nema.encryption_methods;

import nema.Encryptable;

/**

 @author EMAM
 @version 1.0.0
 */
public class ComplementEncryption implements Encryptable {

       /**
        xoring 'F' with the string to complement the value
        */
       private static final byte[] COMPLEMENT_VALUE = { 0xF };


       /**
        xoring the message attribute with
        {@link #COMPLEMENT_VALUE constant value} to complement the bits

        @param message

        @return hex message after encryption
        */
       @Override
       public byte[] encrypt(byte[] message) {
              System.out.println(getClass().getName());
              return new XorEncryption(COMPLEMENT_VALUE).encrypt(message);
       }


       /**
        xoring the message attribute with
        {@link #COMPLEMENT_VALUE constant value} to complement the bits

        @param hexMessage

        @return hex message after decryption
        */
       @Override
       public byte[] decrypt(byte[] hexMessage) {
              System.out.println(getClass().getName());
              return new XorEncryption(COMPLEMENT_VALUE).decrypt(hexMessage);
       }

}
