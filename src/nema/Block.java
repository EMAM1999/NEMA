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
 <li>{@code str} – the text form (UTF-8)</li>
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
       private String str;
       /** Raw byte representation of {@link #str}. */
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


       public static byte[] stringToBytes(String str) {
              if ( str == null ) {
                     return null;
              }
              if ( str.isEmpty() ) {
                     return new byte[0];
              }
              return Block.hexToBytes(Block.stringToHex(str));
       }


       /**
        Returns a defensive copy of the raw bytes.

        @return a new array containing the bytes
        */
       public byte[] getBytes() {
              return Arrays.copyOf(this.bytes , this.bytes.length);
       }


       /**
        Sets the block from raw bytes and refreshes {@code str} and {@code hex}.

        @param arr the bytes; must not be {@code null}
        */
       public void setBytes(byte[] arr) {
              this.bytes = Arrays.copyOf(arr , arr.length);
              this.str = bytesToString(this.bytes);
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
        and {@code str}.

        @param hex the hex string (even length, hex digits only)

        @throws IllegalArgumentException if the string is malformed
        */
       public void setHex(String hex) {
              this.hex = hex;
              this.bytes = hexToBytes(this.hex);
              this.str = bytesToString(this.bytes);
       }


       /**
        Returns the text representation.

        @return the text string
        */
       public String getStr() {
              return this.str;
       }


       /**
        Sets the block from a text string and refreshes {@code bytes} and
        {@code hex}.

        @param str the text; must not be {@code null}
        */
       public void setStr(String str) {
              this.str = str;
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
       public static String bytesToString(byte[] nums) {
              if ( nums == null ) {
                     return null;
              }
              return new String(nums , StandardCharsets.UTF_8);
       }


       /**
        Converts a text string to its lowercase hexadecimal UTF-8 form.

        @param str the text; may be {@code null}

        @return the hex string, or {@code null} if {@code str} is {@code null}
        */
       public static String stringToHex(String str) {
              if ( str == null ) {
                     return null;
              }
              return bytesToHex(str.getBytes(StandardCharsets.UTF_8));
       }

}
