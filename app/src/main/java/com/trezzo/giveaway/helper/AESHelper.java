package com.trezzo.giveaway.helper;

import android.os.Build;

import androidx.annotation.RequiresApi;

import java.security.Key;
import java.security.SecureRandom;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;


import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class AESHelper {

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/CBC/PKCS5Padding";
    private static final int IV_SIZE = 16; // 16 bytes for AES

    @RequiresApi(api = Build.VERSION_CODES.O)
    public static String generateKey() throws Exception {
        KeyGenerator keyGen = KeyGenerator.getInstance(ALGORITHM);
        keyGen.init(256); // For example, 256-bit AES key
        Key key = keyGen.generateKey();
        return java.util.Base64.getEncoder().encodeToString(key.getEncoded());
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public static Key getKeyFromString(String keyStr) {
        byte[] decodedKey = java.util.Base64.getDecoder().decode(keyStr);
        return new SecretKeySpec(decodedKey, 0, decodedKey.length, ALGORITHM);
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public static String encrypt(String input, String key) throws Exception {
        Key secretKey = AESHelper.getKeyFromString(key);
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);

        // Generate a new IV
        byte[] iv = new byte[IV_SIZE];
        SecureRandom secureRandom = new SecureRandom();
        secureRandom.nextBytes(iv);
        IvParameterSpec ivParams = new IvParameterSpec(iv);

        cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivParams);

        byte[] inputBytes = input.getBytes();
        byte[] outputBytes = cipher.doFinal(inputBytes);

        // Combine IV and encrypted part
        byte[] combined = new byte[IV_SIZE + outputBytes.length];
        System.arraycopy(iv, 0, combined, 0, IV_SIZE);
        System.arraycopy(outputBytes, 0, combined, IV_SIZE, outputBytes.length);
        String encoded = android.util.Base64.encodeToString(combined, android.util.Base64.NO_WRAP| android.util.Base64.NO_PADDING);


        encoded = encoded
                .replace("/", "_")
                .replace("+", "@");


        return encoded;
        // return java.util.Base64.getEncoder().encodeToString(combined);
    }



    @RequiresApi(api = Build.VERSION_CODES.O)
    public static String decrypt(String input, String key) throws Exception {
        Key secretKey = AESHelper.getKeyFromString(key);
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);

        byte[] inputBytes = java.util.Base64.getDecoder().decode(input);

        // Extract IV
        byte[] iv = new byte[IV_SIZE];
        System.arraycopy(inputBytes, 0, iv, 0, iv.length);
        IvParameterSpec ivParams = new IvParameterSpec(iv);

        // Extract encrypted part
        byte[] encryptedBytes = new byte[inputBytes.length - IV_SIZE];
        System.arraycopy(inputBytes, IV_SIZE, encryptedBytes, 0, encryptedBytes.length);

        cipher.init(Cipher.DECRYPT_MODE, secretKey, ivParams);

        byte[] outputBytes = cipher.doFinal(encryptedBytes);

        return new String(outputBytes);
    }

}