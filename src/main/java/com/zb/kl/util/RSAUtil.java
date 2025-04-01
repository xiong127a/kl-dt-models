package com.zb.kl.util;

import org.apache.tomcat.util.codec.binary.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Cipher;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.UUID;

public class RSAUtil {
    private static Logger logger = LoggerFactory.getLogger(RSAUtil.class);

    /**
     * 加密数据
     * @param data （要加密的字符串）
     * @param key （公钥）
     * @return
     * @throws GeneralSecurityException
     */
    public static String encrypt(String data, String key) throws GeneralSecurityException {
        byte[] message = data.getBytes();
        byte[] _publicKey = Base64.decodeBase64(key);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        /**
         * 复原公钥
         */
        X509EncodedKeySpec pkSpec = new X509EncodedKeySpec(_publicKey);
        PublicKey publicKey = kf.generatePublic(pkSpec);
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);
        return Base64.encodeBase64String(cipher.doFinal(message));
    }

    /**
     * 用私钥解密
     * @param data （要解密的字符串）
     * @param key （私钥）
     * @return
     * @throws GeneralSecurityException
     */
    public static String decrypt(String data, String key) throws GeneralSecurityException {
        byte[] input = Base64.decodeBase64(data);
        byte[] _privateKey = Base64.decodeBase64(key);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        PKCS8EncodedKeySpec skSpec = new PKCS8EncodedKeySpec(_privateKey);
        PrivateKey privateKey = kf.generatePrivate(skSpec);
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.DECRYPT_MODE, privateKey);
        return new String(cipher.doFinal(input));
    }

    public static String getResStr(boolean b) {
        String resStr = "";
        if (b) {
            UUID uuid = UUID.randomUUID();
            String passuuidStr = uuid.toString().replace("-", "");
            resStr = passuuidStr;
        } else {
            UUID uuid = UUID.randomUUID();
            String notpassuuidStr = uuid.toString().replace("-", "");
            resStr = notpassuuidStr;
        }
        return resStr;
    }

    public static class FormKeyPair {
        /**
         * 私钥
         */
        PrivateKey privateKey;
        /**
         * 公钥
         */
        PublicKey publicKey;

        public FormKeyPair() throws Exception {
            /**
             * 生成公钥私钥
             */
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
            keyGen.initialize(1024);
            KeyPair keyPair = keyGen.generateKeyPair();
            this.privateKey = keyPair.getPrivate();
            this.publicKey =keyPair.getPublic();
        }

        public String getPrivateKey() {
            return Base64.encodeBase64String(this.privateKey.getEncoded());
        }

        public String getPublickKey() {
            return Base64.encodeBase64String(this.publicKey.getEncoded());
        }
    }
}
