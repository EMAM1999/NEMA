/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package nema;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 Immutable-ish value holder that keeps three synchronized representations
 of the same data:
 <ul>
 <li>{@code letters} – the text form (UTF-8)</li>
 <li>{@code bytes} – the raw byte form</li>
 <li>{@code hex} – the lowercase hexadecimal form of {@code bytes}</li>
 </ul>
 <p>
 Each setter updates all three fields so the object is always consistent.
 All getters that expose mutable data ({@link #getBytes()}) return a defensive
 copy so callers cannot mutate internal state.</p>

 @author MOHAMMED
 */
public final class Block {

       /** Text representation (UTF-8). */
       private String letters;
       /** *  Raw byte representation of {@link #letters}. */
       private byte[] bytes;
       /** Lowercase hexadecimal representation of {@link #bytes}. */
       private String hex;


       /**
        Constructs a block from a text string.

        @param str the text; must not be {@code null}
        */
       public Block(String str) {
              this.setStr(str);
       }


       /**
        Constructs a block from raw bytes.

        @param arr the bytes; must not be {@code null}
        */
       public Block(byte[] arr) {
              this.setBytes(arr);
       }


       /**
        Returns a defensive copy of the raw bytes.

        @return a new array containing the bytes
        */
       public byte[] getBytes() {
              return Arrays.copyOf(this.bytes , this.bytes.length);
       }


       /**
        Sets the block from raw bytes and refreshes {@code letters} and {@code hex}.

        @param arr the bytes; must not be {@code null}
        */
       public void setBytes(byte[] arr) {
              this.bytes = Arrays.copyOf(arr , arr.length);
              this.letters = bytesToLetters(this.bytes);
              this.hex = bytesToHex(this.bytes);
       }


       /**
        Returns the lowercase hexadecimal representation.

        @return the hex string
        */
       public String getHex() {
              return this.hex;
       }


       /**
        Sets the block from a hexadecimal string and refreshes {@code bytes}
        and {@code letters}.

        @param hex the hex string (even length, hex digits only)

        @throws IllegalArgumentException if the string is malformed
        */
       public void setHex(String hex) {
              this.hex = hex;
              this.bytes = hexToBytes(this.hex);
              this.letters = bytesToLetters(this.bytes);
       }


       /**
        Returns the text representation.

        @return the text string
        */
       public String getLetters() {
              return this.letters;
       }


       /**
        Sets the block from a text string and refreshes {@code bytes} and
        {@code hex}.

        @param str the text; must not be {@code null}
        */
       public void setStr(String str) {
              this.letters = str;
              this.bytes = hexToBytes(str);
              this.hex = bytesToHex(this.bytes);
       }


       // ------------------------------------------------------------------
       // Conversions between representations
       // ------------------------------------------------------------------
       /**
        Converts raw bytes to a lowercase hexadecimal string.
        Each byte becomes exactly two hex digits (zero-padded on the left).

        @param nums the bytes; may be {@code null}

        @return the hex string, or {@code null} if {@code nums} is {@code null}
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


       /**
        Converts a hexadecimal string to raw bytes.
        Accepts upper- and lowercase hex digits. The input must have an even
        length; leading zeros are preserved as bytes.

        @param hex the hex string; may be {@code null}

        @return the bytes, or {@code null} if {@code hex} is {@code null}

        @throws IllegalArgumentException if the length is odd or a character
        is not a hex digit
        */
       public static byte[] hexToBytes(String hex) {
              if ( hex == null ) {
                     return null;
              }
              int len = hex.length();
              if ( (len & 1) != 0 ) {
                     throw new IllegalArgumentException("Hex string must have an even length: " + len);
              }
              byte[] out = new byte[len / 2];
              for ( int i = 0 ; i < len ; i += 2 ) {
                     int hi = Character.digit(hex.charAt(i) , 16);
                     int lo = Character.digit(hex.charAt(i + 1) , 16);
                     if ( hi < 0 || lo < 0 ) {
                            int bad = (hi < 0) ? i : i + 1;
                            throw new IllegalArgumentException(
                                    "Invalid hex character at index " + bad + ": '" + hex.charAt(bad) + "'");
                     }
                     out[i / 2] = (byte) ((hi << 4) | lo);
              }
              return out;
       }


       /**
        Converts raw bytes to their UTF-8 text form.

        @param nums the bytes; may be {@code null}

        @return the decoded text, or {@code null} if {@code nums} is {@code null}
        */
       public static String bytesToLetters(byte[] nums) {
              if ( nums == null ) {
                     return null;
              }
              if ( nums.length == 0 ) {
                     return "";
              }
              return new String(nums , StandardCharsets.UTF_8);
       }


       public static String hexToLetters(String hex) {
              if ( hex == null ) {
                     return null;
              }
              return bytesToLetters(hexToBytes(hex));
       }


       /**
        Converts a text string to its lowercase hexadecimal UTF-8 form.

        @param str the text; may be {@code null}

        @return the hex string, or {@code null} if {@code letters} is {@code null}
        */
       public static String lettersToHex(String str) {
              if ( str == null ) {
                     return null;
              }
              return bytesToHex(str.getBytes(StandardCharsets.UTF_8));
       }


       public static byte[] lettersToBytes(String str) {
              if ( str == null ) {
                     return null;
              }
              if ( str.isEmpty() ) {
                     return new byte[0];
              }
              return Block.hexToBytes(Block.lettersToHex(str));
       }


       public static String hexToBin(String hexString) {
              String binary = "";
              boolean fillZeros = true;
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


       private static String zeroFill(String str , int size) {
              return str.length() < size
                      ? String.format("%0" + (size - str.length()) + "d%s" , 0 , str)
                      : str;
       }


       public static String lettersToBin(String letters) {
              return hexToBin(lettersToHex(letters));
       }


       public static String binToLetters(String binString) {
              return hexToLetters(binToHex(binString));
       }

}
