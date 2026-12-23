/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package nema;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**

 @author MOHAMMED
 */
public final class Block {

       private String str;
       private byte[] bytes;


       public Block(String str) {
              this.setStr(str);
       }


       public Block(byte[] arr) {
              this.setBytes(arr);
       }


       public byte[] getBytes() {
              return Arrays.copyOf(this.bytes , this.bytes.length);
       }


       public void setBytes(byte[] arr) {
              this.bytes = Arrays.copyOf(arr , arr.length);
              this.str = new String(this.bytes , StandardCharsets.UTF_8);
       }


       public String getStr() {
              return this.str;
       }


       public void setStr(String str) {
              this.str = str;
              this.bytes = this.str.getBytes(StandardCharsets.UTF_8);
       }

}
