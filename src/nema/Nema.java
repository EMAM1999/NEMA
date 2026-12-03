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


       public Nema(String functionKey , String key) {
              this(false , functionKey.getBytes(StandardCharsets.UTF_8) , key.getBytes(StandardCharsets.UTF_8));
       }


       public Nema(byte[] functionKey , byte[] key , byte[]... keys) {
              this(false , functionKey , key , keys);
       }


       public Nema(boolean compress , byte[] functionKey , byte[] key , byte[]... keys) {
              this.encryption = new NemaEncryption(functionKey , Encryption.createPublicKey(key , keys) , compress);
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
       private static String generateKey(int length , int base) {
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
              return generateKey(Encryptable.KEY_SIZE);
       }

       public static class Encryption {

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


              public static int getFunctionsCount() {
                     return NemaMethodsProvider.getProvidingMap().size();
              }


              public static Providable addEncryptionMethod(Providable p) {
                     return NemaMethodsProvider.addEncryptionMethod(p);
              }

       }

       public static class Functions {

              /**
               Converts a lowercase/uppercase hex string to bytes, two hex digits per byte.
               The input length must be even.

               @param str hex string (e.g. "deadbeef")

               @return byte array

               @throws IllegalArgumentException if length is odd or contains non-hex chars
               */
              public static byte[] hexToBytes(String str) {
                     if ( str == null ) {
                            return null;
                     }
                     if ( (str.length() & 1) != 0 ) {
                            throw new IllegalArgumentException("hex length must be even: " + str.length());
                     }
                     byte[] out = new byte[str.length() / 2];
                     for ( int i = 0 ; i < out.length ; i++ ) {
                            int hi = Character.digit(str.charAt(2 * i) , 16);
                            int lo = Character.digit(str.charAt(2 * i + 1) , 16);
                            if ( hi < 0 || lo < 0 ) {
                                   throw new IllegalArgumentException("non-hex char in: " + str);
                            }
                            out[i] = (byte) ((hi << 4) | lo);
                     }
                     return out;
              }


              /**
               Converts bytes to a lowercase hex string, two hex digits per byte.

               @param nums bytes

               @return lowercase hex string ("" for empty input)
               */
              public static String bytesToHex(byte[] nums) {
                     if ( nums == null ) {
                            return null;
                     }
                     StringBuilder sb = new StringBuilder(nums.length * 2);
                     for ( byte b : nums ) {
                            sb.append(Character.forDigit((b >> 4) & 0xF , 16));
                            sb.append(Character.forDigit(b & 0xF , 16));
                     }
                     return sb.toString();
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
