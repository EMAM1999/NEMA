package nema;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import nema.encryption_methods.BitsArrangementEncryption;
import nema.encryption_methods.ComplementEncryption;
import nema.encryption_methods.MatrixInverseEncryption;
import nema.encryption_methods.MerrorEncryption;
import nema.encryption_methods.MoveEncryption;
import nema.encryption_methods.RLRotationEncryption;
import nema.encryption_methods.SwitchEncryption;
import nema.encryption_methods.XorEncryption;

/**
 @author EMAM
 @version 1.0.0
 */
class NemaMethodsProvider {

       public static final byte[] CONSTANT_8 = "fc2b37d6".getBytes(StandardCharsets.US_ASCII);
       public static final byte[] CONSTANT_16 ="d0489ef2736215ac".getBytes(StandardCharsets.US_ASCII);       
       public static final byte[] CONSTANT_32 = {
              0xf , 0x8 , 0x9 , 0x3 , 0xc , 0x0 , 0x8 , 0xe ,
              0x4 , 0xf , 0x1 , 0xb , 0x6 , 0xd , 0x1 , 0xc ,
              0x7 , 0x5 , 0x9 , 0x2 , 0xc , 0x9 , 0x6 , 0x0 ,
              0xa , 0x5 , 0xc , 0xd , 0x7 , 0xb , 0x2 , 0x5
       };
       public static final byte[] CONSTANT_64 = {
              0x2 , 0x4 , 0x6 , 0x9 , 0xa , 0xe , 0x0 , 0x4 ,
              0x5 , 0x4 , 0x7 , 0x1 , 0xe , 0x6 , 0x5 , 0x0 ,
              0x5 , 0xb , 0xe , 0x5 , 0x4 , 0x0 , 0xa , 0x4 ,
              0xf , 0xb , 0xf , 0x0 , 0x8 , 0xa , 0x2 , 0x2 ,
              0x6 , 0xd , 0x4 , 0x2 , 0xb , 0x6 , 0x3 , 0xf ,
              0x2 , 0xd , 0x5 , 0xa , 0xa , 0x2 , 0xe , 0xb ,
              0x3 , 0x6 , 0x6 , 0xb , 0x2 , 0x3 , 0xa , 0x8 ,
              0x9 , 0xe , 0x2 , 0xd , 0x1 , 0x3 , 0x1 , 0x3
       };

       private static final String DEFAULT_METHOD_PROVIDER = "default";
       private static final Map<String , Providable> PROVIDINGS_MAP = new HashMap<>();


       static {
              PROVIDINGS_MAP.put("default" , (key) -> new XorEncryption(CONSTANT_8));
              PROVIDINGS_MAP.put("0" , (key) -> new XorEncryption(CONSTANT_16));
              PROVIDINGS_MAP.put("1" , (key) -> new XorEncryption(key));
              PROVIDINGS_MAP.put("2" , (key) -> new SwitchEncryption(4));
              PROVIDINGS_MAP.put("3" , (key) -> new MatrixInverseEncryption());
              PROVIDINGS_MAP.put("4" , (key) -> new MoveEncryption());
              PROVIDINGS_MAP.put("5" , (key) -> new ComplementEncryption());
              PROVIDINGS_MAP.put("6" , (key) -> new RLRotationEncryption(key));
              PROVIDINGS_MAP.put("7" , (key) -> new MerrorEncryption(key));
              PROVIDINGS_MAP.put("8" , (key) -> new BitsArrangementEncryption());
              // PROVIDINGS_MAP.put("8" , (key) -> ConcatenationEncryption.getInstance(1));
       }


       static Map<String , Providable> getProvidingMap() {
              return PROVIDINGS_MAP;
       }


       static Encryptable provide(String selector , byte[] key) {
              if ( !PROVIDINGS_MAP.containsKey(selector) ) {
                     return PROVIDINGS_MAP.get(DEFAULT_METHOD_PROVIDER).provide(key);
              }
              return PROVIDINGS_MAP.get(selector).provide(key);
       }


       static Providable addEncryptionMethod(Providable p) {
              int number = PROVIDINGS_MAP.size() - 1;
              int base = number + 1;
              String selector = Integer.toString(number , base);
              return addEncryptionMethod(selector , p);
       }


       private static Providable addEncryptionMethod(String selector , Providable p) {
              return PROVIDINGS_MAP.put(selector , p);
       }

}
