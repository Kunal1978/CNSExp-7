import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.security.MessageDigest;
import java.util.Scanner;

public class HMACExample {
    // Generate HMAC using HmacSHA256
    public static String generateHMAC(String key, String message) throws Exception {
        SecretKeySpec keySpec = new SecretKeySpec(hexStringToByteArray(key), "HmacSHA256");
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(keySpec);
        byte[] hmacBytes = mac.doFinal(message.getBytes("UTF-8"));
        return bytesToHex(hmacBytes);
    }
   // Convert byte array to hex string
    public static String bytesToHex(byte[] bytes) {
        StringBuilder hexStr = new StringBuilder();
        for (byte b : bytes) {
            hexStr.append(String.format("%02x", b));
        }
        return hexStr.toString();
    }
    // Convert hex string to byte array
    public static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                                 + Character.digit(s.charAt(i + 1), 16));
        }
        return data;
    }

    // Secure random key generation (16 bytes)
    public static String generateRandomKey(int length) {
        SecureRandom random = new SecureRandom();
        byte[] key = new byte[length];
        random.nextBytes(key);
        return bytesToHex(key);
    }

    // Constant-time comparison
    public static boolean secureCompare(String a, String b) {
        return MessageDigest.isEqual(a.getBytes(), b.getBytes());
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);


        try {
            // Input message
            System.out.print("Enter the message: ");
            String message = scanner.nextLine();

            // Input key or generate one
            System.out.print("Enter the key in hex format: ");
            String key = scanner.nextLine().trim();
            if (key.isEmpty()) {
                key = generateRandomKey(16); // Generate 16-byte key
                System.out.println("Generated Key: " + key);
            }

            // Generate HMAC
            String hmac = generateHMAC(key, message);
            System.out.println("Message: " + message);
            System.out.println("HMAC: " + hmac);

            // Simulate verifying the HMAC
            String messageToVerify = message;
            String receivedHmac = hmac;

            // Generate HMAC for verification
            String generatedHmac = generateHMAC(key, messageToVerify);

            if (secureCompare(receivedHmac, generatedHmac)) {
                System.out.println("HMAC verification successful: The message is an authentic message.");
            } else {
                System.out.println("HMAC verification failed: The message has been altered during transmission.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }
}
