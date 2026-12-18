package Models;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
public final class SenhaSegura {
    private SenhaSegura() {}
    private static byte[] derivar(String senha, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(senha.toCharArray(), salt, 210000, 256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch (Exception e) { throw new IllegalStateException("Erro ao proteger senha", e); }
        finally { spec.clearPassword(); }
    }
    public static String hash(String senha) {
        byte[] salt = new byte[16]; new SecureRandom().nextBytes(salt);
        return "pbkdf2:" + Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(derivar(senha,salt));
    }
    public static boolean verificar(String senha, String hash) {
        if (hash == null) return false;
        if (!hash.startsWith("pbkdf2:"))
            return MessageDigest.isEqual(CriptografiaMD5.criptografar(senha).getBytes(java.nio.charset.StandardCharsets.UTF_8), hash.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        try {
            String[] partes = hash.split(":");
            return MessageDigest.isEqual(derivar(senha, Base64.getDecoder().decode(partes[1])), Base64.getDecoder().decode(partes[2]));
        } catch (IllegalArgumentException | IndexOutOfBoundsException e) { return false; }
    }
}
