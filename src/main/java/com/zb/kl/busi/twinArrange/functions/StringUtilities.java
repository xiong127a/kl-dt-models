package com.zb.kl.busi.twinArrange.functions;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.util.Comparator;

//import java.nio.file.Path;

public final class StringUtilities {

  private static char[] HEXDIGITS = new char[]{'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f', 'A', 'B', 'C', 'D', 'E', 'F'};
  private static String LUCENE_SPECIAL_CHARACTERS = "+-&&||!(){}[]^\"~*?:\\/";
  private static String DT_SPECIAL_CHARACTERS = "\\";

  private static Comparator<String> _ignoreCaseComparator = new Comparator<String>() {

    @Override
    public int compare(String string1, String string2) {
      return string1.compareToIgnoreCase(string2);
    }
  };

  private StringUtilities() {
  }

  public static boolean isNumeric(String value) {
    char[] arrc = value.toCharArray();
    int n = arrc.length;
    for (int i = 0; i < n; ++i) {
      Character c = Character.valueOf(arrc[i]);
      if (Character.isDigit(c.charValue()) || c.charValue() == '+' || c.charValue() == '-') {
        continue;
      }
      return false;
    }
    return true;
  }

  public static Double toDouble(String value) {
    StringBuilder sb = new StringBuilder();
    char[] arrc = value.toCharArray();
    int n = arrc.length;
    for (int i = 0; i < n; ++i) {
      Character c = Character.valueOf(arrc[i]);
      if (!Character.isDigit(c.charValue()) && c.charValue() != '.' && c.charValue() != '+' && c.charValue() != '-') {
        continue;
      }
      sb.append(c);
    }
    return Double.parseDouble(sb.toString());
  }

  public static String fixHTMLEncoding(String source) {
    return source.replaceAll("&nbsp;", "&#160;").replaceAll("<br>", "<br/>").replaceAll("<BR>", "<BR/>");
  }

  public static String decodeString(String source) {
    try {
      String decodedString = null;
      if (source != null) {
        decodedString = URLDecoder.decode(source.replace("+", "%2B"), "UTF8").replace("%2B", "+");
      }
      return decodedString;
    } catch (UnsupportedEncodingException e) {
      return source;
    }
  }

  public static String decodeString(String source, boolean retainPlus) {
    if (source == null) {
      return null;
    }
    String decodedString = null;
    if (retainPlus) {
      decodedString = StringUtilities.decodeString(source);
    } else {
      try {
        decodedString = URLDecoder.decode(source, "UTF8");
      } catch (UnsupportedEncodingException e) {
        decodedString = source;
      }
    }
    return decodedString;
  }

  public static String encodeString(String source) {
    try {
      String encodedString = null;
      if (source != null) {
        encodedString = URLEncoder.encode(source, "UTF8");
      }
      return encodedString;
    } catch (UnsupportedEncodingException e) {
      return source;
    }
  }

  public static String doubleEncode(String source) {
    try {
      if (source != null) {
        return URLEncoder.encode(URLEncoder.encode(source, "UTF8"), "UTF8");
      }
      return source;
    } catch (UnsupportedEncodingException e) {
      return source;
    }
  }

  public static boolean parseBoolean(String value) {
    if (value == null) {
      return false;
    }
    if (value.length() == 0) {
      return false;
    }
    if (value.equalsIgnoreCase("true")) {
      return true;
    }
    if (value.equalsIgnoreCase("false")) {
      return false;
    }
    return StringUtilities.isNumeric(value) && Double.parseDouble(value) != 0.0;
  }

  public static int parseInt(String value) {
    if (value == null) {
      return 0;
    }
    try {
      return Integer.parseInt(value);
    } catch (Exception eParse) {
      return 0;
    }
  }

  public static Integer parseIntOrNull(String value) {
    if (value == null) {
      return null;
    }
    try {
      return Integer.parseInt(value);
    } catch (Exception eParse) {
      return null;
    }
  }

  public static String readFromFile(File file) throws Exception {
    return new String(Files.readAllBytes(file.toPath()), "UTF-8");
  }

  public static String readFromStream(InputStream stream) throws Exception {
    return StringUtilities.readFromStream(stream, true);
  }

  public static String readFromStream(InputStream stream, boolean withClose) throws Exception {

    StringBuffer buffer;
    block27 : {
      int length = 8192;
      buffer = new StringBuffer();
      try (InputStreamReader isr = new InputStreamReader(stream, "UTF-8");
          BufferedReader in = new BufferedReader(isr, length);)
      {
        int ch;
        while ((ch = in.read()) > -1) {
          buffer.append((char) ch);
        }
        if (!withClose) {
          break block27;
        }
        try {
          in.close();
          stream.close();
        } catch (Exception exception) {
          // empty catch block
        }
      }
    }
    return buffer.toString();
  }

  public static String readFromReader(Reader reader) throws Exception {
    return StringUtilities.readFromReader(reader, true);
  }

  public static String readFromReader(Reader reader, boolean withClose) throws Exception {
    int data2;
    int length = 8192;
    StringBuilder sb = new StringBuilder();
    char[] chars = new char[length];
    while ((data2 = reader.read(chars, 0, length)) != -1) {
      sb.append(chars, 0, data2);
    }
    if (withClose) {
      try {
        reader.close();
      } catch (Exception e) {
        // empty catch block
      }
    }
    return sb.toString();
  }

  public static String capitalize(String source) {
    if (source.length() > 1) {
      return Character.toUpperCase(source.charAt(0)) + source.substring(1);
    }
    return source.toUpperCase();
  }

  public static String toCamelCase(String source) {
    if (source.length() > 1) {
      return Character.toLowerCase(source.charAt(0)) + source.substring(1);
    }
    return source.toLowerCase();
  }

  public static String toCapitalized(String source) {
    if (source.length() > 1) {
      return Character.toUpperCase(source.charAt(0)) + source.substring(1).toLowerCase();
    }
    return source.toUpperCase();
  }

  public static String toPlural(String source) {
    if (source.endsWith("y")) {
      return source.substring(0, source.length() - 1) + "ies";
    }
    return source + "s";
  }

  public static String[] stringToList(String source) {
    String[] list = StringUtilities.isNullOrEmpty(source) ? new String[0] : (source.indexOf(59) >= 0 ? source.split(";") : source.split(","));
    return list;
  }

  public static String[] splitStringAndTrim(String source) {
    String[] results = StringUtilities.stringToList(source);
    for (int i = 0; i < results.length; ++i) {
      results[i] = results[i].trim();
    }
    return results;
  }

  public static boolean isNumber(String s) {
    try {
      Double.parseDouble(s);
      return true;
    } catch (Exception eParse) {
      return false;
    }
  }

  public static Integer parseInteger(String s) {
    return Integer.parseInt(s);
  }

  public static Double parseDouble(String s) {
    return Double.parseDouble(s);
  }

  public static boolean isNonEmpty(String s) {
    if (s == null) {
      return false;
    }
    return s.length() > 0;
  }

  public static boolean isNullOrEmpty(String s) {
    if (s == null) {
      return true;
    }
    return s.length() == 0;
  }

  public static boolean isNullOrEmpty(char[] array) {
    if (array == null) {
      return true;
    }
    return array.length == 0;
  }

  public static boolean isNullOrEmptyOrWildcard(String s) {
    if (s == null) {
      return true;
    }
    if (s.length() == 0) {
      return true;
    }
    return s.equals("*");
  }

  public static boolean areEquivalent(String s1, String s2) {
    if (s1 == null) {
      return s2 == null;
    }
    if (s2 == null) {
      return false;
    }
    return s1.equals(s2);
  }

  public static void validateHexString(String value, int length) throws Exception {
    if (StringUtilities.isNullOrEmpty(value)) {
      throw new RuntimeException("Invalid Hex String");
    }
    if (length != 0 && value.length() != length) {
      throw new RuntimeException("Invalid Hex String Length");
    }
    for (int i = 0; i < value.length(); ++i) {
      char c = value.charAt(i);
      boolean wasHex = false;
      for (char digit : HEXDIGITS) {
        if (c != digit) {
          continue;
        }
        wasHex = true;
        break;
      }
      if (wasHex) {
        continue;
      }
      throw new RuntimeException("Invalid Hex String Content");
    }
  }

  public static String toHexString(byte[] bytes) {
    StringBuilder result = new StringBuilder();
    for (int i = 0; i < bytes.length; ++i) {
      result.append(Integer.toString((bytes[i] & 255) + 256, 16).substring(1));
    }
    return result.toString();
  }

  public static String escapeLuceneTerm(String term) {
    return StringUtilities.escapeSpecialCharacters(term, LUCENE_SPECIAL_CHARACTERS, '\\');
  }

  public static String escapeDtSpecialCharacters(String name) {
    return StringUtilities.escapeSpecialCharacters(name, DT_SPECIAL_CHARACTERS, '\\');
  }

  public static String escapeSpecialCharacters(String stringValue, String specialChars, char escapeChar) {
    StringBuilder sb = new StringBuilder((int) ((double) stringValue.length() * 1.2));
    for (int i = 0; i < stringValue.length(); ++i) {
      char termChar = stringValue.charAt(i);
      if (specialChars.indexOf(termChar) >= 0) {
        sb.append(escapeChar);
      }
      sb.append(termChar);
    }
    return sb.toString();
  }

  public static String removeCharacters(String term, String removeChars) {
    StringBuilder sb = new StringBuilder(term.length());
    for (int i = 0; i < term.length(); ++i) {
      char termChar = term.charAt(i);
      if (removeChars.indexOf(termChar) >= 0) {
        continue;
      }
      sb.append(termChar);
    }
    return sb.toString();
  }

  public static Comparator<String> getIgnoreCaseComparator() {
    return _ignoreCaseComparator;
  }

  public static String trim(String s) {
    if (null != s) {
      return s.trim();
    }
    return null;
  }

  public static boolean isBlank(String string) {
    if (StringUtilities.isNullOrEmpty(string)) {
      return true;
    }
    for (int x = 0; x < string.length(); ++x) {
      if (Character.isWhitespace(string.charAt(x))) {
        continue;
      }
      return false;
    }
    return true;
  }

  public static boolean isNotBlank(String s) {
    return !StringUtilities.isBlank(s);
  }

  public static boolean containsWhitespace(String string) {
    if (string != null) {
      for (char c : string.toCharArray()) {
        if (!Character.isWhitespace(c)) {
          continue;
        }
        return true;
      }
    }
    return false;
  }

  public static byte[] stringToByteArray(String password) {
    if (password == null) {
      return null;
    }
    return password.getBytes(Charset.forName("UTF-8"));
  }

  public static String byteArrayToString(byte[] password) {
    if (password == null) {
      return null;
    }
    return new String(password, Charset.forName("UTF-8"));
  }

  public static String toString(Object object) {
    String str = null;
    if (null != object) {
      try {
        str = object.toString();
      } catch (RuntimeException runtimeException) {
        // empty catch block
      }
    }
    return str;
  }

}

