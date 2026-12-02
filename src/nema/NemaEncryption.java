package nema;

import nema.Nema.Functions;
import nema.encryption_methods.Compressable;

/**
 * @author EMAM
 * @version 2.0.0
 */
class NemaEncryption implements Encryptable, Compressable {

    // private static final String CONVERTION_KEY = "cd5";

    private final boolean compress;
    private final byte[] functionKey;
    private final byte[] publicKey;

    public NemaEncryption(byte[] functionKey, byte[] publicKey, boolean compress) {
        this.functionKey = functionKey;
        this.publicKey = publicKey;
        this.compress = compress;
    }

    public NemaEncryption(byte[] functionKey, byte[] publicKey) {
        this(functionKey, publicKey, false);
    }

    @Override
    public byte[] decrypt(byte[] message) {
        String functionKey = Functions.bytesToHex(this.functionKey);

        for (int i = functionKey.length() - 1; i >= 0; i--) {
            Encryptable e = NemaMethodsProvider.provide("" + functionKey.charAt(i), publicKey);
            message = e.decrypt(message);
        }

        if (compress) {
            message = decompress(message);
        }
        return message;
    }

    @Override
    public byte[] encrypt(byte[] message) {
        String functionKey = Functions.bytesToHex(this.functionKey);

        if (compress) {
            message = compress(message);
        }

        for (int i = 0; i < functionKey.length(); i++) {
            Encryptable e = NemaMethodsProvider.provide("" + functionKey.charAt(i), publicKey);
            message = e.encrypt(message);
        }
        return message;
    }

}
