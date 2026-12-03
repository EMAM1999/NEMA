package nema.encryption_methods;

import nema.Encryptable;

/**
 @author EMAM
 @version 1.0.0
 */
public class XorEncryption implements Encryptable {

       private final byte[] key;


       /**
        XORs the message with a repeating key. Encryption and decryption are
        the same operation.

        @param key the key bytes; must not be empty
        */
       public XorEncryption(byte[] key) {
              if ( key == null || key.length == 0 ) {
                     throw new IllegalArgumentException("key must be non-empty");
              }
              this.key = key.clone();
       }


       /**
        @param key * @return a new stateless XorEncryption for the given key

        @return */
       public static XorEncryption getInstance(byte[] key) {
              return new XorEncryption(key);
       }


       /**
        XORs each message byte with key[i % key.length].

        @param message bytes to encrypt/decrypt

        @return new byte array, same length as input
        */
       @Override
       public byte[] encrypt(byte[] message) {
              byte[] out = new byte[message.length];
              for ( int i = 0 ; i < message.length ; i++ ) {
                     out[i] = (byte) (message[i] ^ key[i % key.length]);
              }
              return out;
       }


       /**
        @param hexMessage * @return the same result as {@link #encrypt(byte[])}

        @return */
       @Override
       public byte[] decrypt(byte[] hexMessage) {
              return encrypt(hexMessage);
       }

}
