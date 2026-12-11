package com.course.traffic.core;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Класс с unit-тестами для проверки основной логики приложения.
 */
public class NetworkTest {

    /**
     * Проверяет, что пакет создается с правильными данными и временем отправки.
     */
    @Test
    public void testPacketCreation() {
        byte[] data = new byte[]{1, 2, 3};
        long before = System.currentTimeMillis();
        Packet packet = new Packet(1, data);
        long after = System.currentTimeMillis();

        assertEquals(1, packet.getId());
        assertArrayEquals(data, packet.getPayload());
        assertTrue(packet.getSendTime() >= before && packet.getSendTime() <= after);
    }

    /**
     * Проверяет, что генератор корректно инициализируется с заданными параметрами.
     */
    @Test
    public void testGeneratorInitialization() {
        Generator generator = new Generator("localhost", 8080, 100, 1024, 10, null);
        assertNotNull(generator);
    }

    /**
     * Проверяет, что приемник корректно инициализируется с заданным портом.
     */
    @Test
    public void testReceiverInitialization() {
        Receiver receiver = new Receiver(8080, null);
        assertNotNull(receiver);
    }
}