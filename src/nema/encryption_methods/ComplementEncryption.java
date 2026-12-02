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
          private static final byte[] COMPLEMENT_VALUE = {0xF};
          /**
           an instance of the class
           */
          private static ComplementEncryption instance;


          /**
           initialize an instance of the class if the {@link #instance instance}
           attribute is null

           @return an instance of the class
           */
          public static ComplementEncryption getInstance() {
                    if ( instance == null ) {
                              instance = new ComplementEncryption();
                    }
                    return instance;
          }


          /**
           xoring the message attribute with
           {@link #COMPLEMENT_VALUE constant value} to complement the bits
        * @param message

           @return hex message after encryption
           */
          @Override
          public byte[] encrypt(byte[] message) {
                    System.out.println(getClass().getName());
                    return XorEncryption.getInstance(COMPLEMENT_VALUE).encrypt(message);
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
                    return XorEncryption.getInstance(COMPLEMENT_VALUE).decrypt(hexMessage);
          }

}
