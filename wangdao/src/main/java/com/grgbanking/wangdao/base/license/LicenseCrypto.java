package com.grgbanking.wangdao.base.license;

import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * 非对称签名工具：RSA-2048 + SHA256withRSA。
 *
 * <p>私钥仅由签发工具在本机使用，公钥随包内置用于验签。</p>
 */
public final class LicenseCrypto {

    private static final String KEY_ALGORITHM = "RSA";
    private static final String SIGN_ALGORITHM = "SHA256withRSA";

    private static final String PUBLIC_HEADER = "-----BEGIN PUBLIC KEY-----";
    private static final String PUBLIC_FOOTER = "-----END PUBLIC KEY-----";
    private static final String PRIVATE_HEADER = "-----BEGIN PRIVATE KEY-----";
    private static final String PRIVATE_FOOTER = "-----END PRIVATE KEY-----";

    private LicenseCrypto() {
    }

    public static KeyPair generateKeyPair() throws GeneralSecurityException {
        KeyPairGenerator generator = KeyPairGenerator.getInstance(KEY_ALGORITHM);
        generator.initialize(2048);
        return generator.generateKeyPair();
    }

    public static byte[] sign(byte[] data, PrivateKey privateKey) throws GeneralSecurityException {
        Signature signature = Signature.getInstance(SIGN_ALGORITHM);
        signature.initSign(privateKey);
        signature.update(data);
        return signature.sign();
    }

    public static boolean verify(byte[] data, byte[] sign, PublicKey publicKey) {
        try {
            Signature signature = Signature.getInstance(SIGN_ALGORITHM);
            signature.initVerify(publicKey);
            signature.update(data);
            return signature.verify(sign);
        } catch (GeneralSecurityException e) {
            return false;
        }
    }

    public static PublicKey readPublicKey(String pem) throws GeneralSecurityException {
        byte[] der = Base64.getMimeDecoder().decode(stripPem(pem, PUBLIC_HEADER, PUBLIC_FOOTER));
        return KeyFactory.getInstance(KEY_ALGORITHM).generatePublic(new X509EncodedKeySpec(der));
    }

    public static PrivateKey readPrivateKey(String pem) throws GeneralSecurityException {
        byte[] der = Base64.getMimeDecoder().decode(stripPem(pem, PRIVATE_HEADER, PRIVATE_FOOTER));
        return KeyFactory.getInstance(KEY_ALGORITHM).generatePrivate(new PKCS8EncodedKeySpec(der));
    }

    public static String toPublicPem(PublicKey publicKey) {
        return wrap(PUBLIC_HEADER, PUBLIC_FOOTER, publicKey.getEncoded());
    }

    public static String toPrivatePem(PrivateKey privateKey) {
        return wrap(PRIVATE_HEADER, PRIVATE_FOOTER, privateKey.getEncoded());
    }

    private static String wrap(String header, String footer, byte[] der) {
        String body = Base64.getMimeEncoder(64, new byte[]{'\n'}).encodeToString(der);
        return header + "\n" + body + "\n" + footer + "\n";
    }

    private static String stripPem(String pem, String header, String footer) {
        if (pem == null) {
            return "";
        }
        return pem.replace(header, "").replace(footer, "").replaceAll("\\s", "");
    }
}
