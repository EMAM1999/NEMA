/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package nema;

import java.nio.charset.StandardCharsets;
import nema.encryption_methods.XorEncryption;

/**

 N- Encryption Methods Algorithm

 @author EMAM
 @version 2.0.0
 */
public class Nema {

       private static final java.security.SecureRandom RNG = new java.security.SecureRandom();

       private final NemaEncryption encryption;


       public Nema(String functionKey , String key , String... keys) {
              this(false , functionKey , key , keys);
       }


       public Nema(boolean compress , String functionKey , String key , String... keys) {
              byte[] fk = Functions.hexToBytes(functionKey);

              byte[] k = Functions.hexToBytes(key);
              byte[][] ks = new byte[keys.length][key.length()];
              for ( int i = 0 ; i < ks.length ; i++ ) {
                     ks[i] = Functions.hexToBytes(keys[i]);
              }
              this.encryption = new NemaEncryption(fk , Encryption.createPublicKey(k , ks) , compress);
       }


       /**
        Encrypts a UTF-8 string and returns the ciphertext as lowercase hex.

        @param str plaintext; must not be null

        @return hex-encoded ciphertext
        */
       public String encrypt(String str) {
              byte[] message = str.getBytes(StandardCharsets.UTF_8);
              byte[] encrypted = encryption.encrypt(message);
              return Functions.bytesToHex(encrypted);
       }


       /**
        Decrypts a hex-encoded ciphertext and returns the UTF-8 plaintext.

        @param hexMessage hex-encoded ciphertext from {@link #encrypt(String)}

        @return plaintext
        */
       public String decrypt(String hexMessage) {
              byte[] message = Functions.hexToBytes(hexMessage);
              byte[] decrypted = encryption.decrypt(message);
              return new String(decrypted , StandardCharsets.UTF_8);
       }


       public static String generateFunctionsKey() {
              return generateKey(getEncryptionLayersCount() , Encryption.getFunctionsCount());
       }


       /**
        1 time the number of encryption methods up to 1.5 times

        @return the encrypting times
        */
       private static int getEncryptionLayersCount() {
              int fc = Encryption.getFunctionsCount();
              return (int) (Math.random() * (fc / 2) + fc);
       }


       /**
        Returns a single hex digit (0-9a-f) chosen uniformly.

        @param unused retained for signature compatibility; always 16

        @return one lowercase hex character
        */
       private static String generateLetter(int base) {
              return Integer.toHexString(RNG.nextInt(base));
       }


       /**
        Returns a key of {@code length} hex digits.

        @param length number of hex digits

        @return lowercase hex string
        */
       private static String generateKey(int length, int base) {
              StringBuilder sb = new StringBuilder(length);
              for ( int i = 0 ; i < length ; i++ ) {
                     sb.append(generateLetter(base));
              }
              return sb.toString();
       }


       private static String generateKey(int length) {
              return generateKey(length , 16);
       }


       public static String generateKey() {
              return generateKey(Encryptable.KEY_SIZE / Encryptable.LETTER_SIZE);
       }

       static class Encryption {

              private static byte[] mergeKeys(byte[] key1 , byte[] key2) {
                     return new XorEncryption(key1).encrypt(key2);
              }


              private static byte[] createPublicKey(byte[] key , byte[]... additionalKeys) {
                     byte[] publicKey = key;
                     for ( byte[] additionalKey : additionalKeys ) {
                            publicKey = mergeKeys(publicKey , additionalKey);
                     }
                     return publicKey;
              }


              static int getFunctionsCount() {
                     return NemaMethodsProvider.getProvidingMap().size();
              }


              static Providable addEncryptionMethod(Providable p) {
                     return NemaMethodsProvider.addEncryptionMethod(p);
              }

       }

       public static class Functions {

              public static byte[] hexToBytes(String str) {
                     return stringToBytes(hexToLetters(str));
              }


              public static String bytesToHex(byte[] nums) {
                     return lettersToHex(bytesToString(nums) , true);
              }


              public static byte[] stringToBytes(String str) {
                     if ( str == null ) {
                            return null;
                     }
                     if ( str.isEmpty() ) {
                            return new byte[0];
                     }
                     byte[] bytes = new byte[str.length() * 2];
                     for ( int i = 0 ; i < bytes.length ; i += 2 ) {
                            int letter = str.charAt(i / 2);
                            bytes[i] = (byte) ((letter >> 8) & 0xFF);
                            bytes[i + 1] = (byte) (letter & 0xFF);
                     }
                     return bytes;
              }


              public static String bytesToString(byte[] nums) {
                     if ( nums == null ) {
                            return null;
                     }
                     if ( nums.length == 0 ) {
                            return "";
                     }
                     String str = "";
                     for ( int i = 0 ; i < nums.length - 1 ; i += 2 ) {
                            char letter = (char) (nums[i] << 8 | nums[i + 1]);
                            str += letter;
                     }
                     return str;
              }


              public static String lettersToHex(String str , boolean fillZeros) {
                     String hex = "";
                     for ( int i = 0 ; i < str.length() ; i++ ) {
                            int c = str.charAt(i);
                            String hexPart = Integer.toHexString(c);
                            if ( fillZeros ) {
                                   hex += zeroFill(hexPart , Encryptable.LETTER_SIZE);
                            } else {
                                   hex += hexPart;
                            }
                     }
                     return hex;
              }


              public static String hexToLetters(String hex) {
                     String str = "";
                     while ( hex.length() > 0 ) {
                            int minLength = Math.min(Encryptable.LETTER_SIZE , hex.length());
                            String hexPart = hex.substring(hex.length() - minLength);
                            char c = (char) Integer.parseInt(hexPart , 16);
                            str = c + str;
                            hex = hex.substring(0 , hex.length() - minLength);
                     }

                     return str;
              }


              public static String hexToBin(String hexString , boolean fillZeros) {
                     String binary = "";

                     for ( int i = 0 ; i < hexString.length() ; i++ ) {
                            int dec = Integer.parseInt(hexString.charAt(i) + "" , 16);
                            String bin = Integer.toBinaryString(dec);
                            if ( fillZeros ) {
                                   binary += zeroFill(bin , 4);
                            } else {
                                   binary += bin;
                            }
                     }
                     return binary;
              }


              public static String binToHex(String binString) {
                     binString = zeroFill(binString , (int) (Math.ceil(binString.length() / 4)) * 4);

                     String hex = "";
                     for ( int i = 0 ; i < binString.length() ; i += 4 ) {
                            int dec = Integer.parseInt(binString.substring(i , i + 4) , 2);
                            hex += Integer.toHexString(dec);
                     }
                     return hex;
              }


              public static String lettersToBin(String letters) {
                     return hexToBin(lettersToHex(letters , true) , true);
              }


              public static String binToLetters(String binString) {
                     return hexToLetters(binToHex(binString));
              }


              public static String partString(String str , int partLength , int partIndex) {
                     int start = partIndex * partLength;
                     int end = start + partLength;
                     if ( start > str.length() ) {
                            return "";
                     }
                     if ( end > str.length() ) {
                            end = str.length();
                     }
                     String partString = str.substring(start , end);
                     return partString;
              }


              public static String zeroFill(String str , int size) {
                     return str.length() < size
                             ? String.format("%0" + (size - str.length()) + "d%s" , 0 , str)
                             : str;
              }


              public static int getHexLength(String hexString) {
                     return hexString.length();
              }


              public static int getBinaryLength(String hexString) {
                     return hexString.length() * 4;
              }

       }

}
