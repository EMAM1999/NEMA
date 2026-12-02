package nema;

import java.util.HashMap;
import java.util.Map;
import nema.encryption_methods.BitsArrangementEncryption;

/**
 * @author EMAM
 * @version 1.0.0
 */
class NemaMethodsProvider {

    public static final String CONSTANT_8 = "fc2b37d6";
    public static final String CONSTANT_16 = "d0489ef2736215ac";
    public static final String CONSTANT_32 = "f893c08e4f1b6d1c7592c960a5cd7b25";
    public static final String CONSTANT_64 = "2469ae045471e6505be540a4fbf08a226d42b63f2d5aa2eb366b23a89e2d1313";

    private static final String DEFAULT_METHOD_PROVIDER = "default";
    private static final Map<String, Providable> PROVIDINGS_MAP = new HashMap<>();

    static {
//        PROVIDINGS_MAP.put("default", (key) -> XorEncryption.getInstance(CONSTANT_8));
//        PROVIDINGS_MAP.put("0", (key) -> XorEncryption.getInstance(CONSTANT_16));
//        PROVIDINGS_MAP.put("1", (key) -> XorEncryption.getInstance(key));
//        PROVIDINGS_MAP.put("2", (key) -> SwitchEncryption.getInstance(4));
//        PROVIDINGS_MAP.put("3", (key) -> MatrixInverseEncryption.getInstance());
//        PROVIDINGS_MAP.put("4", (key) -> MoveEncryption.getInstance());
//        PROVIDINGS_MAP.put("5", (key) -> ComplementEncryption.getInstance());
//        PROVIDINGS_MAP.put("6", (key) -> RLRotationEncryption.getInstance(key));
//        PROVIDINGS_MAP.put("7", (key) -> MerrorEncryption.getInstance(key));
        PROVIDINGS_MAP.put("8", (key) -> BitsArrangementEncryption.getInstance());
        // PROVIDINGS_MAP.put("8" , (key) -> ConcatenationEncryption.getInstance(1));
    }

    static Map<String, Providable> getProvidingMap() {
        return PROVIDINGS_MAP;
    }

    static Encryptable provide(String selector, byte[] key) {
        if (!PROVIDINGS_MAP.containsKey(selector)) {
            return PROVIDINGS_MAP.get(DEFAULT_METHOD_PROVIDER).provide(key);
        }
        return PROVIDINGS_MAP.get(selector).provide(key);
    }

    static Providable addEncryptionMethod(Providable p) {
        int number = PROVIDINGS_MAP.size() - 1;
        int base = number + 1;
        String selector = Integer.toString(number, base);
        return addEncryptionMethod(selector, p);
    }

    private static Providable addEncryptionMethod(String selector, Providable p) {
        return PROVIDINGS_MAP.put(selector, p);
    }

}
