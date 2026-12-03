package nema.encryption_methods;

import nema.Encryptable;
import nema.Nema;

/**
 @author EMAM
 @version 1.0.0
 */
public class ConcatenationEncryption implements Encryptable {

       /**
        the number of characters in the first string to concatenate with the
        second string
        */
       private int digetsNo1;
       /**
        the number of characters in the second string to concatenate with the
        first string
        */
       private int digetsNo2;
       /**
        an instance of the class
        */
       private static ConcatenationEncryption instance;


       /**
        initialize an instance of the class with constructor
        {@link #ConcatenationEncryption(int, int) (int, int)} if the
        {@link #instance instance} attribute is null or the inputs are not the
        same as {@link #digetsNo1 number1}, {@link #digetsNo1 number2}

        @param digetsNo1
        @param digetsNo2

        @return an instance of the class
        */
       public static ConcatenationEncryption getInstance(int digetsNo1 , int digetsNo2) {
              if ( instance == null ) {
                     instance = new ConcatenationEncryption(digetsNo1 , digetsNo2);
              }
              if ( instance.digetsNo1 != digetsNo1 || instance.digetsNo2 != digetsNo2 ) {
                     instance = new ConcatenationEncryption(digetsNo1 , digetsNo2);
              }
              return instance;
       }


       /**
        initialize an instance of the class with constructor
        {@link #ConcatenationEncryption(int) (int)} if the
        {@link #instance instance} attribute is null or the input are not the
        same as {@link #digetsNo1 number1}, {@link #digetsNo1 number2}

        @param digetsNo

        @return an instance of the class
        */
       public static ConcatenationEncryption getInstance(int digetsNo) {
              if ( instance == null ) {
                     instance = new ConcatenationEncryption(digetsNo);
              }
              if ( instance.digetsNo1 != digetsNo || instance.digetsNo2 != digetsNo ) {
                     instance = new ConcatenationEncryption(digetsNo);
              }
              return instance;
       }


       /**

        @param digetsNo
        */
       public ConcatenationEncryption(int digetsNo) {
              this(digetsNo , digetsNo);
       }


       /**

        @param digetsNo1
        @param digetsNo2
        */
       public ConcatenationEncryption(int digetsNo1 , int digetsNo2) {
              this.digetsNo1 = digetsNo1;
              this.digetsNo2 = digetsNo2;
       }


       /**

        @param hexMessage

        @return hex message after decryption
        */
       @Override
       public byte[] decrypt(byte[] hexMessage) {
              System.out.println(getClass().getName());
              // TODO
              throw new UnsupportedOperationException("Not supported yet."); // To change body of generated methods, choose
              // Tools | Templates.
       }


       /**
        * @param message

        @return hex message after encryption
        */
       @Override
       public byte[] encrypt(byte[] message) {
              System.out.println(getClass().getName());
              String hexMessage = Nema.Functions.bytesToHex(message);

//              checkValidation(hexMessage);
              String encryptedMessage = "";
              // seperate the message into two strings
              String firstHalf = hexMessage.substring(0 , hexMessage.length() / 2);
              String secondHalf = hexMessage.substring(hexMessage.length() / 2);

              encryptedMessage = concatenateStrings(firstHalf , secondHalf);
              return Nema.Functions.hexToBytes(encryptedMessage);
       }


       private String concatenateStrings(String s1 , String s2) {
              if ( s1.length() < this.digetsNo1
                      || s2.length() < this.digetsNo2 ) {
                     return s1 + s2;
              } else {
                     String part1 = s1.substring(0 , this.digetsNo1);
                     String part2 = s2.substring(0 , this.digetsNo2);
                     return part1 + part2
                             + concatenateStrings(s1.substring(this.digetsNo1) , s2.substring(this.digetsNo2));
              }
       }

}
