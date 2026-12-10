package com.course.traffic.core;

import javafx.application.Platform;
import javafx.scene.control.TextArea;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.ObjectInputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

/**
 * Класс-приемник трафика.
 * Слушает указанный порт, принимает пакеты и собирает статистику.
 * Реализует интерфейс Runnable для работы в отдельном потоке.
 */
public class Receiver implements Runnable {
    /** Логгер для записи событий приемника. */
    private static final Logger logger = LogManager.getLogger(Receiver.class);

    /** Порт для прослушивания. */
    private final int port;
    /** Текстовая область для вывода логов в интерфейсе. */
    private final TextArea uiLogArea;
    /** Флаг, указывающий на необходимость продолжения работы. */
    private volatile boolean running = true;

    /** Список задержек для каждого принятого пакета (в наносекундах). */
    private final List<Long> latencies = new ArrayList<>();
    /** Общий объем полученных данных в байтах. */
    private long totalBytesReceived = 0;
    /** Время начала приема (в наносекундах). */
    private long startTime;
    /** Количество принятых пакетов. */
    private int packetsReceived = 0;

    /**
     * Конструктор приемника.
     * @param port Порт для прослушивания.
     * @param uiLogArea Текстовое поле для вывода логов в интерфейсе.
     */
    public Receiver(int port, TextArea uiLogArea) {
        this.port = port;
        this.uiLogArea = uiLogArea;
    }

    /**
     * Останавливает работу приемника.
     */
    public void stop() {
        running = false;
    }

    /**
     * Вспомогательный метод для безопасного вывода сообщений в UI.
     * @param message Текст сообщения для вывода.
     */
    private void logToUi(String message) {
        if (uiLogArea != null) {
            Platform.runLater(() -> uiLogArea.appendText(message + "\n"));
        }
    }

    /**
     * Основной метод выполнения потока.
     * Открывает серверный сокет, принимает пакеты и собирает статистику.
     */
    @Override
    public void run() {
        logger.info("Приемник запущен на порту {}", port);
        logToUi("Приемник запущен на порту " + port);
        startTime = System.nanoTime();

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            serverSocket.setSoTimeout(30000);

            try (Socket clientSocket = serverSocket.accept();
                 ObjectInputStream ois = new ObjectInputStream(clientSocket.getInputStream())) {

                logger.info("Клиент подключен: {}", clientSocket.getInetAddress());
                logToUi("Клиент подключен: " + clientSocket.getInetAddress());

                while (running) {
                    try {
                        Packet packet = (Packet) ois.readObject();
                        long receiveTime = System.nanoTime();

                        latencies.add(receiveTime - packet.getSendTime());
                        totalBytesReceived += packet.getPayload().length;
                        packetsReceived++;

                    } catch (java.io.EOFException | java.net.SocketException e) {
                        logger.info("Клиент отключился.");
                        logToUi("Клиент отключился.");
                        break;
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Ошибка в приемнике", e);
            logToUi("Ошибка: " + e.getMessage());
        } finally {
            printStatistics();
        }
    }

    /**
     * Вычисляет и выводит итоговую статистику приема.
     * Использует Stream API для вычисления среднего значения задержки.
     */
    private void printStatistics() {
        long endTime = System.nanoTime();
        double durationSeconds = (endTime - startTime) / 1_000_000_000.0;

        double avgLatencyMs = latencies.stream()
                .mapToDouble(Long::doubleValue)
                .average()
                .orElse(0.0) / 1_000_000.0;

        double speedMbps = (totalBytesReceived * 8) / (durationSeconds * 1_000_000.0);

        String stats = String.format(
                "=== Статистика приема ===\n" +
                        "Принято пакетов: %d\n" +
                        "Средняя задержка: %.2f мс\n" +
                        "Скорость приема: %.2f Мбит/с\n" +
                        "Всего получено: %d байт",
                packetsReceived, avgLatencyMs, speedMbps, totalBytesReceived
        );

        logToUi(stats);
        logger.info("\n" + stats);
    }
}