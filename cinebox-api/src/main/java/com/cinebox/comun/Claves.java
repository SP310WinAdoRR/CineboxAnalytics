package com.cinebox.comun;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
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
        Base64.Encoder encoder = Base64.getEncoder();
        return "pbkdf2-sha256$" + ITERACIONES + "$" + encoder.encodeToString(sal)
                + "$" + encoder.encodeToString(derivar(clave, sal));
    }

    public static boolean coincide(String clave, String almacenada) {
        String[] partes = almacenada.split("\\$", -1);
        if (partes.length != 4 || !"pbkdf2-sha256".equals(partes[0])
                || !String.valueOf(ITERACIONES).equals(partes[1])) {
            return false;
        }
        try {
            Base64.Decoder decoder = Base64.getDecoder();
            byte[] sal = decoder.decode(partes[2]);
            byte[] hash = decoder.decode(partes[3]);
            return sal.length == 16 && hash.length == 32
                    && MessageDigest.isEqual(hash, derivar(clave, sal));
        } catch (IllegalArgumentException error) {
            return false;
        }
    }

    private static byte[] derivar(String clave, byte[] sal) {
        PBEKeySpec spec = new PBEKeySpec(clave.toCharArray(), sal, ITERACIONES, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException error) {
            throw new IllegalStateException("No se pudo verificar el hash de la contraseña.", error);
        } finally {
            spec.clearPassword();
        }
    }
}
