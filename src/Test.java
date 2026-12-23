
// import nema.Nema;
import java.nio.charset.StandardCharsets;
import nema.Nema;
import static nema.Nema.Functions.*;
import nema.encryption_methods.Compressable;

/**
 @author EMAM
 @version 2.0.0
 */
public class Test implements Compressable {

       public static void main(String[] args) {
              byte[] k1 = Nema.generateFunctionsKey().getBytes(StandardCharsets.UTF_8);
              byte[] k2 = Nema.generateKey().getBytes(StandardCharsets.UTF_8);
              byte[] k3 = Nema.generateKey().getBytes(StandardCharsets.UTF_8);
              byte[] k4 = Nema.generateKey().getBytes(StandardCharsets.UTF_8);
              Nema nema = new Nema(true , k1 , k2 , k3 , k4);
              String message = repeatString("" , 1);
              String encryptMessage = nema.encrypt(message);
              String cipher = Nema.Functions.hexToLetters(encryptMessage);
//              String cipher = Nema.Functions.lettersToHex(cipher);
              String decryptMessage = nema.decrypt(Nema.Functions.lettersToHex(cipher , true));
//              String decryptMessage = nema.decrypt(encryptMessage);
              System.out.println(message);
              System.out.println(encryptMessage);
              System.out.println(decryptMessage);
              System.out.println(cipher);
              System.out.println(message.equals(decryptMessage) ? "DONE" : "ERROR");
// 1. Repetitive text (what zlib is designed for) — should be ~95%+
              testCompress(repeatString("mohamed" , 10_000));

// 2. Real English prose, longer
              testCompress(repeatString(
                      "The quick brown fox jumps over the lazy dog. " , 1_000));

// 3. Long zero runs
              testCompress(repeatString("\u0000" , 100_000));

// 4. Big random-ish but low-entropy text
              StringBuilder sb = new StringBuilder();
              for ( int i = 0 ; i < 100_000 ; i++ ) {
                     sb.append((char) ('a' + (i % 26)));
              }
              testCompress(sb.toString());
       }


       private static void testCompress(String m1) {
              byte[] array;
              String m2;
              float bytesSize, compressSize;

              System.out.println("Message length = " + m1.length());
              array = stringToBytes(m1);
              System.out.println("Bytes length = " + (bytesSize = array.length));
              array = new Test().compress(array);
              System.out.println("Compress length = " + (compressSize = array.length));
              System.out.println("Compress rate = " + ((1 - (compressSize / bytesSize)) * 100) + "%");
              m2 = bytesToString(new Test().decompress(array));
              System.out.println(m1.equals(m2) ? "DONE" : "ERROR");
       }


       static String repeatString(String str , int length) {
              StringBuilder result = new StringBuilder();
              for ( int i = 0 ; i < length ; i++ ) {
                     result.append(str);
              }
              return result.toString();
       }


       static void printArray(byte[] array) {
              if ( array == null ) {
                     System.out.println("null");
              } else if ( array.length == 0 ) {
                     System.out.println("[]");
              } else {
                     for ( byte b : array ) {
                            System.out.print(b + " ");
                     }
                     System.out.println();
              }
       }

//          static byte[] compress(byte[] nums) {
//                    int len = nums.length;
//                    for ( int i = 0 ; i < nums.length ; i += len / 8 ) {
//                              _compress(nums);
//                    }
//
//          }
//
//          public static byte[] _compress(byte[] message) {
//                    List<Byte> compress_msg = new ArrayList<>();
//
//                    for ( int i = 0 ; i < message.length ; i += 16 ) {
//                              byte count = 0;
//                              List<Byte> temp = new ArrayList<>();
//
//                              int len = Math.min(i + 16 , message.length);
//                              for ( int j = i, k = 0 ; j < len ; j += 2 , k++ ) {
//                                        if ( message[j] == 0 ) {
//                                                  count |= 0b000_0001 << k;
//                                                  temp.add(message[j + 1]);
//                                        } else {
//                                                  temp.add(message[j]);
//                                                  temp.add(message[j + 1]);
//                                        }
//                              }
//                              compress_msg.add(count);
//                              compress_msg.addAll(temp);
//                    }
//
//                    if ( compress_msg.size() % 2 != 0 ) {
//                              compress_msg.add((byte) 0);
//                    }
//                    byte[] compress = new byte[compress_msg.size()];
//                    for ( int i = 0 ; i < compress.length ; i++ ) {
//                              compress[i] = compress_msg.get(i);
//                    }
//
//                    return compress;
//          }
//
//          public static byte[] _decompress(byte[] compressedMessage) {
//                    List<Byte> decompressed_msg = new ArrayList<>();
//
//                    int j = 0;
//outer:              while ( j < compressedMessage.length ) {
//                              byte flag = compressedMessage[j++];
//                              for ( int i = 0 ; i < Byte.SIZE ; i++ ) {
//                                        if ( j >= compressedMessage.length ) {
//                                                  break outer;
//                                        }
//                                        if ( (flag & 0b0000_0001) == 0 ) {
//                                                  decompressed_msg.add(compressedMessage[j++]);
//                                                  decompressed_msg.add(compressedMessage[j++]);
//                                        } else {
//                                                  decompressed_msg.add((byte) 0);
//                                                  decompressed_msg.add(compressedMessage[j++]);
//                                        }
//                                        flag >>>= 1;
//                              }
//                    }
//
//                    byte[] decompress = new byte[decompressed_msg.size()];
//                    for ( int i = 0 ; i < decompress.length ; i++ ) {
//                              decompress[i] = decompressed_msg.get(i);
//                    }
//
//                    return decompress;
//          }
}
