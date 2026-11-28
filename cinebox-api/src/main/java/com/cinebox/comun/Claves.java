package com.cinebox.comun;

import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class Claves {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int ITERACIONES = 600_000;

    private Claves() {}

    public static String hash(String clave) {
        if (clave == null || clave.isBlank()) {
            throw new NegocioException("Ingresa una contraseña.");
        }
        byte[] sal = new byte[16];
        RANDOM.nextBytes(sal);
        PBEKeySpec spec = new PBEKeySpec(clave.toCharArray(), sal, ITERACIONES, 256);
        try {
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            Base64.Encoder encoder = Base64.getEncoder();
            return "pbkdf2-sha256$" + ITERACIONES + "$" + encoder.encodeToString(sal) + "$" + encoder.encodeToString(hash);
        } catch (GeneralSecurityException error) {
            throw new IllegalStateException("No se pudo generar el hash de la contraseña.", error);
        } finally {
            spec.clearPassword();
        }
    }
}
