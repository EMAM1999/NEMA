
import nema.Encryptable;
import nema.encryption_methods.*;
import org.junit.Test;
import java.util.Random;
import static org.junit.Assert.*;

/**
 Property tests: each {@link Encryptable} layer must satisfy
 {@code decrypt(encrypt(x)) == x} for arbitrary bytes, including
 empty input, odd lengths, and bytes 0x00 / 0xFF.

 @author EMAM
 @version 1.0.0
 */
public class LayerRoundTripTest {

       /**
        Round-trips one layer over random byte arrays of lengths 0..64 and
        edge-case byte values.

        @param layer the layer under test
        */
       private static void check(Encryptable layer) {
              Random r = new Random(1234);           // deterministic
              for ( int len = 0 ; len <= 64 ; len++ ) {
                     byte[] in = new byte[len];
                     r.nextBytes(in);
                     if ( len > 0 ) {
                            in[0] = 0x00;
                            in[len - 1] = (byte) 0xFF;
                     }
                     byte[] enc = layer.encrypt(in);
                     byte[] dec = layer.decrypt(enc);
                     assertArrayEquals(
                             layer.getClass().getSimpleName() + " len=" + len ,
                             in , dec);
              }
       }


       /** @see #check(Encryptable) */
       @Test
       public void bitsArrangement() {
              check(new BitsArrangementEncryption());
       }


       /** @see #check(Encryptable) */
       @Test
       public void complement() {
              check(new ComplementEncryption());
       }


       /** @see #check(Encryptable) */
       @Test
       public void matrixInverse() {
              check(new MatrixInverseEncryption());
       }


       /** @see #check(Encryptable) */
       @Test
       public void merror() {
              check(new MerrorEncryption(new byte[] { (byte) 0 , (byte) 0 }));
       }


       /** @see #check(Encryptable) */
       @Test
       public void move() {
              check(new MoveEncryption());
       }


       /** @see #check(Encryptable) */
       @Test
       public void rlRotation() {
              check(new RLRotationEncryption(new byte[] { 8 , 8 , 3 }));
       }


       /** @see #check(Encryptable) */
       @Test
       public void switchLayer() {
              check(new SwitchEncryption(4));
       }


       /** @see #check(Encryptable) */
       @Test
       public void xor() {
              check(new XorEncryption(new byte[] { 1 , 2 , 3 , 4 }));
       }


       /** @see #check(Encryptable) */
       @Test
       public void concatenation() {
              check(new ConcatenationEncryption(2 , 2));
       }


       /**
        Round-trips the compression codec alone, over every length 0..64, so
        the padding/header logic is exercised independently of encryption.
        */
       @Test
       public void compressionRoundTrip() {
              nema.encryption_methods.Compressable c = new nema.encryption_methods.Compressable() {
              };
              java.util.Random r = new java.util.Random(7);
              for ( int len = 0 ; len <= 64 ; len++ ) {
                     byte[] in = new byte[len];
                     r.nextBytes(in);
                     for ( int i = 0 ; i < len ; i += 3 ) {
                            in[i] = 0;   // force zeros
                     }
                     assertArrayEquals("len=" + len , in , c.decompress(c.compress(in)));
              }
       }

}
