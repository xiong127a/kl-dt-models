package com.zb.kl.busi.twinArrange.functions;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.util.regex.Pattern;

public final class Base64Encoder {

  private static final int BUFFER_SIZE = 1024;
  private static byte[] encoding = new byte[]{65, 66, 67, 68, 69, 70, 71, 72, 73, 74, 75, 76, 77, 78, 79, 80, 81, 82, 83, 84, 85, 86, 87, 88, 89, 90, 97, 98, 99, 100, 101, 102, 103, 104, 105, 106, 107, 108, 109, 110, 111, 112, 113, 114, 115, 116, 117, 118, 119, 120, 121, 122, 48, 49, 50, 51, 52, 53, 54, 55, 56, 57, 43, 47, 61};
  private InputStream in;
  private OutputStream out;
  private boolean stringp;

  private int get1(byte[] buf, int off) {
    return (buf[off] & 252) >> 2;
  }

  private int get2(byte[] buf, int off) {
    return (buf[off] & 3) << 4 | (buf[off + 1] & 240) >>> 4;
  }

  private int get3(byte[] buf, int off) {
    return (buf[off + 1] & 15) << 2 | (buf[off + 2] & 192) >>> 6;
  }

  private static int get4(byte[] buf, int off) {
    return buf[off + 2] & 63;
  }

  public void process() throws IOException {
    byte[] buffer = new byte[1024];
    int got = -1;
    int off = 0;
    int count = 0;
    while ((got = this.in.read(buffer, off, 1024 - off)) > 0) {
      if (got + off >= 3) {
        got += off;
        off = 0;
        while (off + 3 <= got) {
          int c1 = this.get1(buffer, off);
          int c2 = this.get2(buffer, off);
          int c3 = this.get3(buffer, off);
          int c4 = Base64Encoder.get4(buffer, off);
          switch (count) {
            case 73:
              this.out.write(encoding[c1]);
              this.out.write(encoding[c2]);
              this.out.write(encoding[c3]);
              this.out.write(10);
              this.out.write(encoding[c4]);
              count = 1;
              break;
            case 74: 
              this.out.write(encoding[c1]);
              this.out.write(encoding[c2]);
              this.out.write(10);
              this.out.write(encoding[c3]);
              this.out.write(encoding[c4]);
              count = 2;
              break;
            case 75:
              this.out.write(encoding[c1]);
              this.out.write(10);
              this.out.write(encoding[c2]);
              this.out.write(encoding[c3]);
              this.out.write(encoding[c4]);
              count = 3;
              break;
            case 76:
              this.out.write(10);
              this.out.write(encoding[c1]);
              this.out.write(encoding[c2]);
              this.out.write(encoding[c3]);
              this.out.write(encoding[c4]);
              count = 4;
              break;
            default:
              this.out.write(encoding[c1]);
              this.out.write(encoding[c2]);
              this.out.write(encoding[c3]);
              this.out.write(encoding[c4]);
              count += 4;
          }
          off += 3;
        }
        for (int i = 0; i < 3; ++i) {
          buffer[i] = i < got - off ? buffer[off + i] : (byte) 0;
        }
        off = got - off;
        continue;
      }
      off += got;
    }
    switch (off) {
      case 1:
        this.out.write(encoding[this.get1(buffer, 0)]);
        this.out.write(encoding[this.get2(buffer, 0)]);
        this.out.write(61);
        this.out.write(61);
        break;
      case 2:
        this.out.write(encoding[this.get1(buffer, 0)]);
        this.out.write(encoding[this.get2(buffer, 0)]);
        this.out.write(encoding[this.get3(buffer, 0)]);
        this.out.write(61);
        break;
      default:
        break;
    }
  }

  public String processString() {
    if (!this.stringp) {
      throw new RuntimeException(this.getClass().getName() + "[processString]invalid call (not a String)");
    }
    try {
      this.process();
    } catch (IOException iOException) {
      // empty catch block
    }

    return this.out.toString();
  }

  public Base64Encoder(String input) {
    byte[] bytes;
    try {
      bytes = input.getBytes("ISO-8859-1");
    } catch (UnsupportedEncodingException ex) {
      throw new RuntimeException(this.getClass().getName() + "[Constructor] Unable to convert properly char to bytes");
    }
    this.stringp = true;
    this.in = new ByteArrayInputStream(bytes);
    this.out = new ByteArrayOutputStream();
  }

  public Base64Encoder(String input, String charset) {
    byte[] bytes;
    try {
      bytes = charset == null || charset.isEmpty() ? input.getBytes() : input.getBytes(charset);
    } catch (UnsupportedEncodingException ex) {
      throw new RuntimeException(this.getClass().getName() + "[Constructor] Unable to convert properly char to bytes");
    }
    this.stringp = true;
    this.in = new ByteArrayInputStream(bytes);
    this.out = new ByteArrayOutputStream();
  }

  public Base64Encoder(byte[] bytes) {
    this.stringp = true;
    this.in = new ByteArrayInputStream(bytes);
    this.out = new ByteArrayOutputStream();
  }

  public Base64Encoder(InputStream in, OutputStream out) {
    this.in = in;
    this.out = out;
    this.stringp = false;
  }

  public Base64Encoder(InputStream in) {
    this.in = in;
    this.out = new ByteArrayOutputStream();
    this.stringp = true;
  }

  public static boolean matchesBase64Pattern(String value) {
    String singleLineString = value.replaceAll("\n", "");
    return Pattern.matches("^(?:[A-Za-z0-9+/]{4})*(?:[A-Za-z0-9+/]{2}==|[A-Za-z0-9+/]{3}=)?$", singleLineString);
  }
}

