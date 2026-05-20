//package com.intellishare.file.service;
//
//import org.springframework.stereotype.Service;
//
//import javax.crypto.Cipher;
//import javax.crypto.CipherOutputStream;
//import javax.crypto.CipherInputStream;
//import javax.crypto.spec.GCMParameterSpec;
//import javax.crypto.spec.SecretKeySpec;
//import java.io.InputStream;
//import java.io.OutputStream;
//import java.security.SecureRandom;
//
//@Service
//public class EncryptionService {
//
//    private static final String ALGORITHM = "AES";
//    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
//
//    private static final int GCM_TAG_LENGTH = 128;
//    private static final int IV_LENGTH = 12;
//
//
//    private static final String KEY_STRING =
//            (System.getenv("FILE_ENCRYPTION_KEY") != null
//                    ? System.getenv("FILE_ENCRYPTION_KEY")
//                    : "1234567890123456");
//
//    private SecretKeySpec getKey() {
//        byte[] keyBytes = KEY_STRING.getBytes();
//
//        if (keyBytes.length != 16 && keyBytes.length != 32) {
//            throw new IllegalArgumentException("Invalid AES key length");
//        }
//
//        return new SecretKeySpec(keyBytes, ALGORITHM);
//    }
//    public void encrypt(InputStream input, OutputStream output) {
//        try {
//            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
//
//            //random IV
//            byte[] iv = new byte[IV_LENGTH];
//            new SecureRandom().nextBytes(iv);
//            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
//            cipher.init(Cipher.ENCRYPT_MODE, getKey(), spec);
//            output.write(iv);
//
//            try (CipherOutputStream cos = new CipherOutputStream(output, cipher)) {
//                byte[] buffer = new byte[8192];
//                int read;
//                while ((read = input.read(buffer)) != -1) {
//                    cos.write(buffer, 0, read);
//                }
//            }
//
//        } catch (Exception e) {
//            throw new RuntimeException("Encryption failed", e);
//        }
//    }
//
//
//    public void decrypt(InputStream input, OutputStream output) {
//        try {
//            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
//
//
//            byte[] iv = new byte[IV_LENGTH];
//            int bytesRead = input.read(iv);
//            if (bytesRead != IV_LENGTH) {
//                throw new RuntimeException("Invalid IV length");
//            }
//
//            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
//
//            cipher.init(Cipher.DECRYPT_MODE, getKey(), spec);
//
//            try (CipherInputStream cis = new CipherInputStream(input, cipher)) {
//                byte[] buffer = new byte[8192];
//                int read;
//                while ((read = cis.read(buffer)) != -1) {
//                    output.write(buffer, 0, read);
//                }
//            }
//
//        } catch (Exception e) {
//            throw new RuntimeException("Decryption failed", e);
//        }
//    }
//
//
//}