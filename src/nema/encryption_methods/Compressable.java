package nema.encryption_methods;

import java.util.zip.Deflater;
import java.util.zip.Inflater;
import java.io.ByteArrayOutputStream;

/**
 @author EMAM
 @version 2.0.0
 */
public interface Compressable {

       /**
        Compresses with zlib (Deflater) at default level.

        @param message bytes to compress

        @return zlib-compressed bytes (self-describing, so decompress needs no header)
        */
       default byte[] compress(byte[] message) {
              if ( message == null ) {
                     return null;
              }
              Deflater d = new Deflater(Deflater.DEFAULT_COMPRESSION);
              d.setInput(message);
              d.finish();
              ByteArrayOutputStream out = new ByteArrayOutputStream(message.length);
              byte[] buf = new byte[4096];
              while ( !d.finished() ) {
                     int n = d.deflate(buf);
                     out.write(buf , 0 , n);
              }
              d.end();
              return out.toByteArray();
       }


       /**
        Exact inverse of {@link #compress(byte[])} using zlib (Inflater).

        @param compressedMessage output of {@link #compress(byte[])}

        @return the original bytes

        @throws IllegalArgumentException if the stream is corrupt
        */
       default byte[] decompress(byte[] compressedMessage) {
              if ( compressedMessage == null ) {
                     return null;
              }
              Inflater inf = new Inflater();
              inf.setInput(compressedMessage);
              ByteArrayOutputStream out = new ByteArrayOutputStream(compressedMessage.length * 2);
              byte[] buf = new byte[4096];
              try {
                     while ( !inf.finished() ) {
                            int n = inf.inflate(buf);
                            if ( n == 0 && inf.needsInput() ) {
                                   break;
                            }
                            out.write(buf , 0 , n);
                     }
              } catch ( java.util.zip.DataFormatException e ) {
                     throw new IllegalArgumentException("corrupt compressed stream" , e);
              } finally {
                     inf.end();
              }
              return out.toByteArray();
       }

}
