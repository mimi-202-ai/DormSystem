package com.example.dorm.util;

import java.security.MessageDigest;

public class MD5Util {

    /**
     * 对字符串进行 MD5 加密
     * @param input 待加密的明文
     * @return 32位小写十六进制字符串
     */
    public static String md5(String input) {
        if (input == null) return "";
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                int number = b & 0xff;
                String hexString = Integer.toHexString(number);
                if (hexString.length() == 1) {
                    sb.append('0');
                }
                sb.append(hexString);
            }
            return sb.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }
}