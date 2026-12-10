package com.course.traffic.core;

import javafx.application.Platform;
import javafx.scene.control.TextArea;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Random;

/**
 * Класс-генератор сетевого трафика.
 * Отправляет пакеты на указанный хост и порт с заданной частотой.
 * Реализует интерфейс Runnable для работы в отдельном потоке.
 */
public class Generator implements Runnable {
    /** Логгер для записи событий генератора. */
    private static final Logger logger = LogManager.getLogger(Generator.class);

    /** IP-адрес или хост назначения. */
    private final String targetHost;
    /** Порт назначения. */
    private final int targetPort;
    /** Количество пакетов для отправки. */
    private final int packetCount;
    /** Размер каждого пакета в байтах. */
    private final int packetSize;
    /** Задержка между отправками пакетов в миллисекундах. */
    private final int delayMs;
    /** Текстовая область для вывода логов в интерфейсе. */
    private final TextArea uiLogArea;
    /** Флаг, указывающий на необходимость продолжения работы. */
    private volatile boolean running = true;

    /**
     * Конструктор генератора трафика.
     * @param targetHost IP-адрес или хост назначения.
     * @param targetPort Порт назначения.
     * @param packetCount Общее количество пакетов для отправки.
     * @param packetSize Размер каждого пакета в байтах.
     * @param delayMs Задержка между отправками пакетов в миллисекундах.
     * @param uiLogArea Текстовое поле для вывода логов в UI.
     */
    public Generator(String targetHost, int targetPort, int packetCount, int packetSize, int delayMs, TextArea uiLogArea) {
        this.targetHost = targetHost;
        this.targetPort = targetPort;
        this.packetCount = packetCount;
        this.packetSize = packetSize;
        this.delayMs = delayMs;
        this.uiLogArea = uiLogArea;
    }

    /**
     * Останавливает работу генератора, изменяя флаг running на false.
     */
    public void stop() {
        running = false;
    }

    /**
     * Вспомогательный метод для безопасного вывода сообщений в UI.
     * Использует Platform.runLater для обновления интерфейса из фонового потока.
     * @param message Текст сообщения для вывода.
     */
    private void logToUi(String message) {
        if (uiLogArea != null) {
            Platform.runLater(() -> uiLogArea.appendText(message + "\n"));
        }
    }

    /**
     * Основной метод выполнения потока.
     * Устанавливает соединение, генерирует и отправляет пакеты.
     */
    @Override
    public void run() {
        String startMsg = String.format("Генератор запущен. Цель: %s:%d, Пакетов: %d, Размер: %d байт, Задержка: %d мс",
                targetHost, targetPort, packetCount, packetSize, delayMs);
        logger.info(startMsg);
        logToUi(startMsg);

        try (Socket socket = new Socket(targetHost, targetPort);
             ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream())) {

            Random random = new Random();
            for (int i = 0; i < packetCount && running; i++) {
                byte[] data = new byte[packetSize];
                random.nextBytes(data);

                Packet packet = new Packet(i, data);
                oos.writeObject(packet);
                oos.flush();

                if (delayMs > 0) {
                    Thread.sleep(delayMs);
                }
            }
            logger.info("Генератор завершил отправку.");
            logToUi("Генератор завершил отправку.");
        } catch (Exception e) {
            logger.error("Ошибка в генераторе", e);
            logToUi("Ошибка генератора: " + e.getMessage());
        }
    }
}