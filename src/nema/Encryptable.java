package nema;

/**
 * @author EMAM
 * @version 2.0.0
 */
public interface Encryptable {

    static final int LETTER_SIZE = 4;
    static final int BYTE_SIZE = 8;
    static final int KEY_SIZE = 12;

    public abstract byte[] encrypt(byte[] message);

    public abstract byte[] decrypt(byte[] hexMessage);

//    default void checkValidation(String hexMessage) {
//        if (hexMessage.replaceAll("[0-9a-fA-F]+", "").length() > 0) {
//            throw new HexFormatError();
//        }
//    }

}
