package com.minh.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class HashUtil {

    private static final Logger log = LogManager.getLogger(HashUtil.class);
    private static final String MASK_KEY = "fac8ff1d-e063-4b06-9873-56f8ad599dbb";
    private static final String MD5_DIGEST = "MD5";
    public static final String ALGORITHM_INVALID = "algorithm_invalid";

    public static String hash(String value) {
        return hash(value, MASK_KEY);
    }

    public static String hash(String value, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance(MD5_DIGEST);
            md.update(salt.getBytes(StandardCharsets.UTF_8));
            byte[] bytes = md.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();

            for(byte b : bytes) {
                sb.append(Integer.toString((b & 255) + 256, 16).substring(1));
            }

            return sb.toString();
        } catch (Exception e) {
            log.error(">>> MD5 got exception while hash [" + value + "][" + salt + "]", e);
            return ALGORITHM_INVALID;
        }
    }

}
