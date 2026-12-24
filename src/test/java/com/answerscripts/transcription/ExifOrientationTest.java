package com.answerscripts.transcription;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.geom.Point2D;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import org.junit.jupiter.api.Test;

class ExifOrientationTest {

    @Test
    void readsBothByteOrdersAndIgnoresImagesWithoutUsableExif() {
        for (ByteOrder order : new ByteOrder[] {ByteOrder.BIG_ENDIAN, ByteOrder.LITTLE_ENDIAN}) {
            for (int orientation = 1; orientation <= 8; orientation++) {
                assertEquals(orientation, ExifOrientation.of(jpeg(order, orientation)));
            }
            assertEquals(1, ExifOrientation.of(jpeg(order, 9)));
        }
        assertEquals(1, ExifOrientation.of(new byte[0]));
        assertEquals(1, ExifOrientation.of(new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE1, 0, 9}));
        assertEquals(1, ExifOrientation.of(new byte[] {(byte) 0x89, 'P', 'N', 'G'}));
    }

    @Test
    void movesTheStoredTopLeftCornerToItsUprightPosition() {
        double[][] corners = {{0, 0}, {40, 0}, {40, 30}, {0, 30}, {0, 0}, {30, 0}, {30, 40}, {0, 40}};
        for (int orientation = 1; orientation <= 8; orientation++) {
            Point2D corner = ExifOrientation.transform(orientation, 40, 30).transform(new Point2D.Double(0, 0), null);
            assertEquals(corners[orientation - 1][0], corner.getX(), "x for " + orientation);
            assertEquals(corners[orientation - 1][1], corner.getY(), "y for " + orientation);
        }
    }

    private static byte[] jpeg(ByteOrder order, int orientation) {
        ByteBuffer data = ByteBuffer.allocate(64);
        data.putShort((short) 0xFFD8).putShort((short) 0xFFE1).putShort((short) 34)
                .putInt(0x45786966).putShort((short) 0);
        data.order(order).putShort((short) (order == ByteOrder.BIG_ENDIAN ? 0x4D4D : 0x4949))
                .putShort((short) 42).putInt(8).putShort((short) 1)
                .putShort((short) 0x0112).putShort((short) 3).putInt(1).putShort((short) orientation);
        return data.array();
    }
}
