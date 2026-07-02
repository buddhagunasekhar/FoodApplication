package com.foodapp.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

// Replaces MySQL's SHA2(password, 256) - Oracle XE 11g has no SHA2() function
public class PasswordUtil {

	public static String sha256(String raw) {
		if (raw == null)
			throw new IllegalArgumentException("Password cannot be null");
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] bytes = md.digest(raw.getBytes(java.nio.charset.StandardCharsets.UTF_8));
			StringBuilder sb = new StringBuilder();
			for (byte b : bytes)
				sb.append(String.format("%02x", b));
			return sb.toString();
		} catch (NoSuchAlgorithmException e) {
			throw new RuntimeException("SHA-256 not available", e);
		}
	}
}
