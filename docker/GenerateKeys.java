import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.KeyPairGenerator;
import java.util.Base64;

class GenerateKeys {
    public static void main(String[] args) throws Exception {
        Path publicKey = Path.of("/keys/public.pem");
        Path privateKey = Path.of("/keys/private.pem");
        if (Files.isRegularFile(publicKey) && Files.isRegularFile(privateKey)) {
            return;
        }

        var generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        var keys = generator.generateKeyPair();
        writeKey(publicKey, "PUBLIC KEY", keys.getPublic().getEncoded());
        writeKey(privateKey, "PRIVATE KEY", keys.getPrivate().getEncoded());
        Files.setPosixFilePermissions(privateKey, PosixFilePermissions.fromString("rw-------"));
    }

    private static void writeKey(Path path, String label, byte[] key) throws Exception {
        String value = Base64.getMimeEncoder(64, new byte[]{'\n'}).encodeToString(key);
        Files.writeString(path, "-----BEGIN " + label + "-----\n" + value
            + "\n-----END " + label + "-----\n", StandardCharsets.US_ASCII);
    }
}
