package nema.encryption_methods;

import nema.Encryptable;

/**
 * @author EMAM
 * @version 1.0.0
 */
public class MerrorEncryption implements Encryptable {

    private static final byte MINIMUM_PART_SIZE = 4;

    private final int partSize;

    private static MerrorEncryption instance;

    public static MerrorEncryption getInstance(String key) {
        int no = MINIMUM_PART_SIZE + Integer.parseInt(key.charAt(1) + "", 16) / 4;
        if (instance == null || instance.partSize != no) {
            instance = new MerrorEncryption(no);
        }
        return instance;
    }

    private MerrorEncryption(int bitsNo) {
        this.partSize = bitsNo;
    }

    @Override
    public String decrypt(String hexMessage) {
        return encrypt(hexMessage);
    }

    @Override
    public String encrypt(String hexMessage) {
        checkValidation(hexMessage);
        String encryptedMessage = "";
        int len = this.partSize;
        while (hexMessage.length() >= len) {
            encryptedMessage += merror(hexMessage.substring(0, len));
            hexMessage = hexMessage.substring(len);
        }
        encryptedMessage += merror(hexMessage);
        // int len = Math.min(hexMessage.length() , this.bitsNo);
        return encryptedMessage;
    }

    private String merror(String str) {
        String reversed = "";
        for (int i = 0; i < str.length(); i++) {
            reversed = str.charAt(i) + reversed;
        }
        return reversed;
    }

}
