package com.jasper.encoding;

import java.util.Base64;

/**
 * @author jasper
 * @since 2026-12-14 22:49:25 <br>
 */
public class Base64Demo {
    public static void main(String[] args) {

        String text = "hello world";
        byte[] encode = Base64.getEncoder().encode(text.getBytes());
        String string = new String(encode);
        System.out.println(string);

        String encoded = Base64.getEncoder().encodeToString(text.getBytes());
        System.out.println("Encoded: " + encoded);

        String encodeToString = Base64.getEncoder().withoutPadding().encodeToString(text.getBytes());
        // 去掉填充=
        System.out.println("encodeToString = " + encodeToString);

        // **Base64 URL-safe**：将 `+` 替换为 `-`，将 `/` 替换为 `_`，适合 URL 和文件名。补位 `=` 是否省略取决于具体协议约定。
        // String encoded = Base64.getUrlEncoder().encodeToString(text.getBytes(StandardCharsets.UTF_8));

        byte[] decodedBytes = Base64.getDecoder().decode(encoded);
        String decoded = new String(decodedBytes);
        System.out.println("Decoded: " + decoded);
    }
}
