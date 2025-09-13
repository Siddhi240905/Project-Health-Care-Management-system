package utils;

import com.google.zxing.*;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.file.Path;
import java.util.Hashtable;

public class QRCodeUtils {

    public static void generateQRCode(String data, String filePath) throws Exception {
        int width = 300;
        int height = 300;
        String charset = "UTF-8";

        Hashtable<EncodeHintType, Object> hintMap = new Hashtable<>();
        hintMap.put(EncodeHintType.CHARACTER_SET, charset);

        BitMatrix matrix = new MultiFormatWriter().encode(
                new String(data.getBytes(charset), charset),
                BarcodeFormat.QR_CODE, width, height, hintMap);

        Path path = new File(filePath).toPath();
        MatrixToImageWriter.writeToPath(matrix, "PNG", path);
    }
}
