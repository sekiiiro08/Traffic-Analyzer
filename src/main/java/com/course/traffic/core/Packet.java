package com.course.traffic.core;

import java.io.Serializable;

/**
 * Класс, представляющий пакет данных для передачи по сети.
 * Реализует Serializable для возможности сериализации при передаче через сокеты.
 */
public class Packet implements Serializable {
    private static final long serialVersionUID = 1L;

    private final long id;
    private final byte[] payload;
    private final long sendTime;

    /**
     * Создает новый пакет.
     * @param id Уникальный идентификатор пакета.
     * @param payload Массив байтов с полезной нагрузкой.
     */
    public Packet(long id, byte[] payload) {
        this.id = id;
        this.payload = payload;
        this.sendTime = System.nanoTime();
    }

    /** @return Уникальный идентификатор пакета. */
    public long getId() { return id; }

    /** @return Полезная нагрузка пакета (массив байтов). */
    public byte[] getPayload() { return payload; }

    /** @return Время отправки пакета в наносекундах. */
    public long getSendTime() { return sendTime; }
}