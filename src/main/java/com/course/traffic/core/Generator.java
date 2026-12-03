package com.course.traffic.core;

import javafx.application.Platform;
import javafx.scene.control.TextArea;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Random;

/**
 * Конструктор генератора трафика.
 * @param targetHost IP-адрес или хост назначения.
 * @param targetPort Порт назначения.
 * @param packetCount Общее количество пакетов для отправки.
 * @param packetSize Размер каждого пакета в байтах.
 * @param delayMs Задержка между отправками пакетов в миллисекундах.
 * @param uiLogArea Текстовое поле для вывода логов в UI.
 */
public class Generator implements Runnable {
    private static final Logger logger = LogManager.getLogger(Generator.class);

    private final String targetHost;
    private final int targetPort;
    private final int packetCount;
    private final int packetSize;
    private final int delayMs;
    private final TextArea uiLogArea;
    private volatile boolean running = true;

    public Generator(String targetHost, int targetPort, int packetCount, int packetSize, int delayMs, TextArea uiLogArea) {
        this.targetHost = targetHost;
        this.targetPort = targetPort;
        this.packetCount = packetCount;
        this.packetSize = packetSize;
        this.delayMs = delayMs;
        this.uiLogArea = uiLogArea;
    }

    public void stop() {
        running = false;
    }

    private void logToUi(String message) {
        if (uiLogArea != null) {
            Platform.runLater(() -> uiLogArea.appendText(message + "\n"));
        }
    }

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