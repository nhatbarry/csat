package com.csat.aes.model;

public record EncryptedFileHeader(
	int version,
	int iterations,
	long ciphertextLength,
	int aesKeyBits,
	byte[] salt,
	byte[] iv,
	int macLength
) {
}