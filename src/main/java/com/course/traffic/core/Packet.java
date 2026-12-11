package com.course.traffic.core;

import java.io.Serializable;

/**
 * Класс, представляющий пакет данных для передачи по сети.
 * Реализует интерфейс Serializable для возможности сериализации при передаче через сокеты.
 */
public class Packet implements Serializable {
    /** Уникальный идентификатор версии класса для сериализации. */
    private static final long serialVersionUID = 1L;

    /** Уникальный идентификатор пакета. */
    private final long id;
    /** Полезная нагрузка (данные) пакета. */
    private final byte[] payload;
    /** Время отправки пакета (в наносекундах). */
    private final long sendTime;

    /**
     * Создает новый пакет.
     * @param id Уникальный идентификатор пакета.
     * @param payload Массив байтов с полезной нагрузкой.
     */
    public Packet(long id, byte[] payload) {
        this.id = id;
        this.payload = payload;
        this.sendTime = System.currentTimeMillis();
    }

    /**
     * Возвращает уникальный идентификатор пакета.
     * @return Идентификатор пакета.
     */
    public long getId() { return id; }

    /**
     * Возвращает полезную нагрузку пакета.
     * @return Массив байтов с данными.
     */
    public byte[] getPayload() { return payload; }

    /**
     * Возвращает время отправки пакета.
     * @return Время отправки в наносекундах.
     */
    public long getSendTime() { return sendTime; }
}