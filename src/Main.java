import javax.crypto.*;
import javax.crypto.spec.IvParameterSpec;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.security.SecureRandom;
import java.util.Arrays;

public class Main {

    public static void main(String[] args) throws Exception {

        // зчитування зображення
        BufferedImage image = ImageIO.read(new File("original.jpg"));
        int width = image.getWidth();
        int height = image.getHeight();

        byte[] pixels = getPixels(image);

        // генерація ключа
        KeyGenerator generator = KeyGenerator.getInstance("AES");
        generator.init(256);
        SecretKey key = generator.generateKey();

        byte[] iv = new byte[16];
        new SecureRandom().nextBytes(iv);

        Cipher cipher = Cipher.getInstance("AES/CTR/NoPadding");

        // зашифрування
        cipher.init(Cipher.ENCRYPT_MODE, key, new IvParameterSpec(iv));
        byte[] encrypted = cipher.doFinal(pixels);

        ImageIO.write(createImage(encrypted, width, height),
                "png", new File("encrypted.png"));

        // зчитування зашифрованого зображення
        BufferedImage encryptedImage =
                ImageIO.read(new File("encrypted.png"));

        // розшифрування
        cipher.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(iv));
        byte[] decrypted = cipher.doFinal(getPixels(encryptedImage));

        ImageIO.write(createImage(decrypted, width, height),
                "png", new File("decrypted.png"));

        // перевірка результату
        System.out.println("Encryption completed");
        System.out.println("Decryption completed");
        System.out.println("Images match: " +
                Arrays.equals(pixels, decrypted));
    }

    // отримання RGB-компонентів
    static byte[] getPixels(BufferedImage image) {
        byte[] data = new byte[image.getWidth() * image.getHeight() * 3];
        int i = 0;

        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int rgb = image.getRGB(x, y);

                data[i++] = (byte) (rgb >> 16);
                data[i++] = (byte) (rgb >> 8);
                data[i++] = (byte) rgb;
            }
        }

        return data;
    }

    // формування зображення
    static BufferedImage createImage(byte[] data, int width, int height) {
        BufferedImage image = new BufferedImage(
                width, height, BufferedImage.TYPE_INT_RGB);

        int i = 0;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int r = data[i++] & 255;
                int g = data[i++] & 255;
                int b = data[i++] & 255;

                image.setRGB(x, y, (r << 16) | (g << 8) | b);
            }
        }

        return image;
    }
}