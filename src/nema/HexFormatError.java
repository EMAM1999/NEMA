package nema;

/**
 Thrown when a string is not valid hexadecimal.

 @author EMAM
 @version 1.1.0
 */
public class HexFormatError extends IllegalArgumentException {

       public HexFormatError() {
              super("The string contains non hexadecimal digit");
       }

}
