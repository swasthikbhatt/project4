package com.example.project4.controller;

/*import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

@Converter
public class EncryptedStringConverter implements AttributeConverter<String, String>
{
    private static final String ALGO = "AES/GCM/NoPadding";
    private static final int IV_LEN = 12;
    private static final int TAG_BITS = 128;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final SecretKeySpec KEY = new SecretKeySpec(Base64.getDecoder().decode(System.getenv("APP_ENC_KEY")), "AES");

    @Override
    public String convertToDatabaseColumn(String plain)
    {
        if (plain == null) return null;
        try
        {
            byte[] iv = new byte[IV_LEN];
            RANDOM.nextBytes(iv);                       // new random IV every time
            Cipher cipher = Cipher.getInstance(ALGO);
            cipher.init(Cipher.ENCRYPT_MODE, KEY, new GCMParameterSpec(TAG_BITS, iv));
            byte[] enc = cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8));

            byte[] out = new byte[IV_LEN + enc.length]; // store IV + ciphertext together
            System.arraycopy(iv, 0, out, 0, IV_LEN);
            System.arraycopy(enc, 0, out, IV_LEN, enc.length);
            return Base64.getEncoder().encodeToString(out);
        }
        catch (GeneralSecurityException e)
        {
            throw new IllegalStateException("Encryption failed", e);
        }
    }

    @Override
    public String convertToEntityAttribute(String dbValue)
    {
        if (dbValue == null) return null;
        try
        {
            byte[] all = Base64.getDecoder().decode(dbValue);
            Cipher cipher = Cipher.getInstance(ALGO);
            cipher.init(Cipher.DECRYPT_MODE, KEY, new GCMParameterSpec(TAG_BITS, Arrays.copyOfRange(all, 0, IV_LEN)));
            return new String(cipher.doFinal(all, IV_LEN, all.length - IV_LEN), StandardCharsets.UTF_8);
        }
        catch (GeneralSecurityException e)
        {
            throw new IllegalStateException("Decryption failed", e);
        }
    }
}*/