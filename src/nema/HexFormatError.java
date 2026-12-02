package nema;

/**
 * @author EMAM
 * @version 1.0.0
 */
public class HexFormatError extends AssertionError {

    public HexFormatError() {
        super("The string contains non hexadecimal digit");
    }

}
