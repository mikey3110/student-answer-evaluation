package com.answerscripts.transcription;

import java.awt.geom.AffineTransform;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** Reads the EXIF rotation that phones store in a JPEG. ImageIO ignores it. */
final class ExifOrientation {

    static final int UPRIGHT = 1;
    private static final int ORIENTATION_TAG = 0x0112;

    private ExifOrientation() {}

    /** Returns 1 to 8, or 1 when the image has no usable orientation. */
    static int of(byte[] image) {
        try {
            return read(ByteBuffer.wrap(image));
        } catch (IndexOutOfBoundsException | IllegalArgumentException exception) {
            return UPRIGHT;
        }
    }

    static boolean swapsSides(int orientation) {
        return orientation >= 5;
    }

    /** Maps a stored image of this size to its upright position. */
    static AffineTransform transform(int orientation, int width, int height) {
        return switch (orientation) {
            case 2 -> new AffineTransform(-1, 0, 0, 1, width, 0);
            case 3 -> new AffineTransform(-1, 0, 0, -1, width, height);
            case 4 -> new AffineTransform(1, 0, 0, -1, 0, height);
            case 5 -> new AffineTransform(0, 1, 1, 0, 0, 0);
            case 6 -> new AffineTransform(0, 1, -1, 0, height, 0);
            case 7 -> new AffineTransform(0, -1, -1, 0, height, width);
            case 8 -> new AffineTransform(0, -1, 1, 0, 0, width);
            default -> new AffineTransform();
        };
    }

    private static int read(ByteBuffer data) {
        if (unsignedShort(data, 0) != 0xFFD8) return UPRIGHT;
        int position = 2;
        while (true) {
            int marker = unsignedShort(data, position);
            if ((marker & 0xFF00) != 0xFF00 || marker == 0xFFDA) return UPRIGHT;
            int length = unsignedShort(data, position + 2);
            // "Exif" followed by two zero bytes, then a TIFF header.
            if (marker == 0xFFE1 && data.getInt(position + 4) == 0x45786966) {
                return readTiff(data, position + 10);
            }
            if (length < 2) return UPRIGHT;
            position += 2 + length;
        }
    }

    private static int readTiff(ByteBuffer data, int start) {
        data.order(data.getShort(start) == 0x4949 ? ByteOrder.LITTLE_ENDIAN : ByteOrder.BIG_ENDIAN);
        int directory = start + data.getInt(start + 4);
        int entries = unsignedShort(data, directory);
        for (int index = 0; index < entries; index++) {
            int entry = directory + 2 + index * 12;
            if (unsignedShort(data, entry) == ORIENTATION_TAG) {
                int orientation = unsignedShort(data, entry + 8);
                return orientation >= 1 && orientation <= 8 ? orientation : UPRIGHT;
            }
        }
        return UPRIGHT;
    }

    private static int unsignedShort(ByteBuffer data, int position) {
        return Short.toUnsignedInt(data.getShort(position));
    }
}
