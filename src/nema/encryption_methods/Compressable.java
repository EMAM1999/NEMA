package nema.encryption_methods;

import java.util.ArrayList;
import java.util.List;

/**
 @author EMAM
 @version 1.0.0
 */
public interface Compressable {

          public default byte[] compress(byte[] message) {
                    System.out.println(getClass().getName());
                    List<Byte> compress_msg = new ArrayList<>();

                    for ( int i = 0 ; i < message.length ; i += 16 ) {
                              byte count = 0;
                              List<Byte> temp = new ArrayList<>();

                              int len = Math.min(i + 16 , message.length);
                              for ( int j = i, k = 0 ; j < len ; j += 2 , k++ ) {
                                        if ( message[j] == 0 ) {
                                                  count |= 0b000_0001 << k;
                                                  temp.add(message[j + 1]);
                                        } else {
                                                  temp.add(message[j]);
                                                  temp.add(message[j + 1]);
                                        }
                              }
                              compress_msg.add(count);
                              compress_msg.addAll(temp);
                    }
                    
                    if ( compress_msg.size() % 2 != 0 ) {
                              compress_msg.add((byte) 0);
                    }
                    byte[] compress = new byte[compress_msg.size()];
                    for ( int i = 0 ; i < compress.length ; i++ ) {
                              compress[i] = compress_msg.get(i);
                    }

                    return compress;
          }


          public default byte[] decompress(byte[] compressedMessage) {
                    System.out.println(getClass().getName());
                    List<Byte> decompressed_msg = new ArrayList<>();

                    int j = 0;
outer:              while ( true ) {
                              byte flag = compressedMessage[j++];
                              for ( int i = 0 ; i < Byte.SIZE ; i++ ) {
                                        if ( j >= compressedMessage.length ) {
                                                  break outer;
                                        }
                                        if ( (flag & 0b0000_0001) == 0 ) {
                                                  decompressed_msg.add(compressedMessage[j++]);
                                                  decompressed_msg.add(compressedMessage[j++]);
                                        } else {
                                                  decompressed_msg.add((byte) 0);
                                                  decompressed_msg.add(compressedMessage[j++]);
                                        }
                                        flag >>>= 1;
                              }
                    }

                    byte[] decompress = new byte[decompressed_msg.size()];
                    for ( int i = 0 ; i < decompress.length ; i++ ) {
                              decompress[i] = decompressed_msg.get(i);
                    }

                    return decompress;
          }

}
