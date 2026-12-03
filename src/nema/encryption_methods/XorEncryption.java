package nema.encryption_methods;


import java.util.Arrays;
import nema.Encryptable;
import nema.Nema.Functions;

/**
 * @author EMAM
 * @version 1.0.0
 */
public class XorEncryption implements Encryptable {

    private final byte[] key;
    private static XorEncryption instance;

    public static XorEncryption getInstance(byte[] key) {
        if (instance == null || !Arrays.equals(instance.key, key)) {
            instance = new XorEncryption(key);
        }
        return instance;
    }

    private XorEncryption(byte[] key) {
        this.key = key;
    }

    @Override
    public byte[] decrypt(byte[] hexMessage) {
        return encrypt(hexMessage);
    }

    @Override
    public byte[] encrypt(byte[] message) {
        String hexMessage = Functions.bytesToHex(message);
        String key = Functions.bytesToHex(this.key);

        String encyreptedHexMessage = "";

        while (hexMessage.length() > 0) {
            // the minimum length to xor between
            int minLength = Math.min(hexMessage.length(), key.length());
            // the key or a part of it based on the rest length of message represented by
            // hex digits
            String hexKey = key.substring(0, minLength);
            // part of the message represented by hex digits
            String messagePart = hexMessage.substring(0, minLength);
            // encrypt function between the key and the message
            String xorRepresentation = xorHex(hexKey, messagePart);
            // concatenate the part that encrypted
            encyreptedHexMessage += xorRepresentation;
            // cut the part that encrypted
            hexMessage = hexMessage.substring(minLength);
        }
        return Functions.hexToBytes(encyreptedHexMessage);
    }

    private String xorHex(String s1, String s2) {
        String hexStr = "";
        while (Math.min(s1.length(), s2.length()) > 0) {
            int minLength1 = Math.min(s1.length(), LETTER_SIZE);
            int minLength2 = Math.min(s2.length(), LETTER_SIZE);
            String s1Part = s1.substring(0, minLength1);
            String s2Part = s2.substring(0, minLength2);

            long binaryLong1 = Long.parseLong(s1Part, 16);
            long binaryLong2 = Long.parseLong(s2Part, 16);
            long xorRepresentation = binaryLong1 ^ binaryLong2;

            String hex = Long.toHexString(xorRepresentation);
            hexStr += Functions.zeroFill(hex, s1Part.length());

            s1 = s1.substring(minLength1);
            s2 = s2.substring(minLength2);
        }
        return hexStr;
    }

}
