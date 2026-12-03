package nema;

import nema.encryption_methods.Compressable;

/**
 @author EMAM
 @version 2.0.0
 */
/**
 Applies/removes the configured encryption layers. Each layer is selected
 by one hex digit of the function key; encryption applies layers left to
 right, decryption applies them in reverse order.
 */
class NemaEncryption implements Encryptable , Compressable {

       private final boolean compress;
       private final byte[] functionKey;   // store hex directly
       private final byte[] publicKey;


       /**
        @param functionKey hex string selecting layers (one layer per digit)
        @param publicKey key bytes passed to each layer
        @param compress whether to compress before encrypting
        */
       public NemaEncryption(byte[] functionKey , byte[] publicKey , boolean compress) {
              this.functionKey = functionKey;
              this.publicKey = publicKey;
              this.compress = compress;
       }


       /**
        Decrypts by applying layers in reverse order, then decompressing.

        @param message ciphertext

        @return plaintext
        */
       @Override
       public byte[] decrypt(byte[] message) {
              for ( int i = functionKey.length - 1 ; i >= 0 ; i-- ) {
                     message = NemaMethodsProvider.provide("" + Integer.toHexString(functionKey[i]) , publicKey)
                             .decrypt(message);
              }
              return compress ? decompress(message) : message;
       }


       /**
        Compresses (if enabled), then applies layers left to right.

        @param message plaintext

        @return ciphertext
        */
       @Override
       public byte[] encrypt(byte[] message) {
              if ( compress ) {
                     message = compress(message);
              }
              for ( int i = 0 ; i < functionKey.length ; i++ ) {
                     message = NemaMethodsProvider.provide("" + Integer.toHexString(functionKey[i]) , publicKey)
                             .encrypt(message);
              }
              return message;
       }

}
