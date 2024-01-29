package com.zb.kl.busi.twinArrange.resources;


import com.zb.kl.busi.twinArrange.functions.Base64Decoder;
import com.zb.kl.busi.twinArrange.functions.Base64Encoder;
import com.zb.kl.busi.twinArrange.functions.EncryptionUtilsLibrary;
import com.zb.kl.busi.twinArrange.functions.StringUtilities;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtcommons.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtcommons.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtcommons.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtcommons.skeleton.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class EncryptionServices extends Resource {

  private static final Logger LOG = LoggerFactory.getLogger(EncryptionServices.class);
  private static final Integer[] SUPPORTED_KEY_SIZE;

  static {
    SUPPORTED_KEY_SIZE = new Integer[] {128, 192, 256};
  }

  @KLServiceDefinition(name = "encrypt", description = "Returns an encrypted password")
  @KLServiceResult(name = "result", description = "Encrypted data", dataType = "STRING")
  public String encrypt(@KLServiceParameter(name = "data", description = "Data to encrypt", dataType = "STRING") final String data) throws Exception {

    final String encryptedData = EncryptionUtilsLibrary.encrypt(data);
    return encryptedData;
  }

  @KLServiceDefinition(name = "encryptPropertyValue", description = "Returns an encrypted property value")
  @KLServiceResult(name = "result", description = "Encrypted data", dataType = "STRING")
  public String encryptPropertyValue(@KLServiceParameter(name = "data", description = "Data to encrypt", dataType = "STRING") final String data) throws Exception {

    final String encryptedData = EncryptionUtilsLibrary.encode(data, StandardCharsets.UTF_8);
    return encryptedData;
  }

  @KLServiceDefinition(name = "generateKey", description = "Returns a Base64 encoded AES encryption key. Supports AES key sizes, i.e. 128, 192 or 256 bits")
  @KLServiceResult(name = "key", description = "Base64 encoded key", dataType = "STRING")
  public String generateKey(@KLServiceParameter(name = "size", description = "Size of the key to be generated in bits. Supported key sizes are 128, 192 and 256 bits", dataType = "INT") final Integer size) throws Exception {

    final byte[] kb = EncryptionUtilsLibrary.generateKey((int) size);
    final Base64Encoder encoder = new Base64Encoder(kb);
    final String key = encoder.processString();
    return key;
  }

  @KLServiceDefinition(name = "encryptWithCustomKey", description = "Returns an encrypted string using a Base64 encoded key with AES 128 supported key lengths; 128, 192 or 256 bits")
  @KLServiceResult(name = "result", description = "Encrypted data", dataType = "STRING")
  public String encryptWithCustomKey(@KLServiceParameter(name = "key", description = "Based64 encoded key with key size of 128, 192 or 256 bits", dataType = "STRING") final String key, @KLServiceParameter(name = "data", description = "Plain text data to encrypt", dataType = "STRING") final String data) throws Exception {

    validateKeyAndData(key, data);
    byte[] keyBytes = this.getKeyBytes(key);
    byte[] dataBytes = data.getBytes(StandardCharsets.UTF_8);
    byte[] encryptedData = EncryptionUtilsLibrary.encrypt(keyBytes, dataBytes);
    Base64Encoder encoder = new Base64Encoder(encryptedData);
    String result = encoder.processString();

    return result;
  }

  @KLServiceDefinition(name = "decryptWithCustomKey", description = "Returns decrypted data using the Base64 encoded key with valid sizes; 128, 192 or 256 bits")
  @KLServiceResult(name = "result", description = "Decrypted data", dataType = "STRING")
  public String decryptWithCustomKey(@KLServiceParameter(name = "key", description = "Based64 encoded key with sizes of 128, 192 or 256 bits", dataType = "STRING") final String key, @KLServiceParameter(name = "encryptedData", description = "Data encrypted using Dt EncryptWithCustomKey service", dataType = "STRING") final String encryptedData) throws Exception {

    this.validateKeyAndData(key, encryptedData);
    final byte[] keyBytes = this.getKeyBytes(key);
    final byte[] dataBytes = this.getDataBytes(encryptedData);
    final byte[] decryptedBytes = EncryptionUtilsLibrary.decrypt(keyBytes, dataBytes);
    final String results = new String(decryptedBytes, StandardCharsets.UTF_8);
    return results;
  }

  private void validateKeyAndData(final String key, final String data)  {

    if (StringUtilities.isNullOrEmpty(key)) {
      throw new GlobalException("Encryption key cannot be empty or null");
    }

    if (StringUtilities.isNullOrEmpty(data)) {
      throw new GlobalException("Data to encrypt/decrypt cannot be empty or null");
    }
  }

  private byte[] getKeyBytes(final String key) throws Exception {

    if (StringUtilities.isNullOrEmpty(key)) {
      throw new GlobalException("Encryption key cannot be empty or null");
    }

    final Base64Decoder keyDecoder = new Base64Decoder(key);
    final byte[] kb = keyDecoder.processBytes();
    if (!Arrays.asList(EncryptionServices.SUPPORTED_KEY_SIZE).contains(8 * kb.length)) {
      throw new GlobalException("Invalid key size; it shall be 128, 192 or 256 bits");
    }

    return kb;
  }

  private byte[] getDataBytes(final String data) throws Exception {

    if (StringUtilities.isNullOrEmpty(data)) {
      throw new GlobalException("Data cannot be empty or null");
    }

    final Base64Decoder decoder = new Base64Decoder(data);
    final byte[] dataBytes = decoder.processBytes();

    return dataBytes;
  }

}
