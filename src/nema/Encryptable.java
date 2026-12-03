package nema;

/**
 * @author EMAM
 * @version 1.2.0
 */
public interface Encryptable {
    /** Number of hex digits per byte. */
    int LETTER_SIZE = 4;   // rename to HEX_DIGITS_PER_BYTE if you prefer
    /** Bits per byte. */
    int BYTE_SIZE = 8;
    /** Default key length in hex digits. */
    int KEY_SIZE = 32;

    byte[] encrypt(byte[] message);
    byte[] decrypt(byte[] hexMessage);
}