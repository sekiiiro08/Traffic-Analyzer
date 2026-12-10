package com.course.traffic;

import com.course.traffic.core.Generator;
import com.course.traffic.core.Receiver;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Главный класс приложения, запускающий JavaFX интерфейс.
 * Отвечает за создание графического окна, вкладок и обработку нажатий кнопок.
 */
public class MainApp extends Application {
    /** Логгер для записи событий работы приложения. */
    private static final Logger logger = LogManager.getLogger(MainApp.class);

    /** Текстовая область для вывода логов и статистики в интерфейсе. */
    private TextArea logArea;

    /**
     * Главный метод, запускающий JavaFX-приложение.
     * @param args Аргументы командной строки.
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Метод инициализации и отображения главного окна приложения.
     * Создает вкладки, область логов и настраивает сцену.
     * @param primaryStage Главное окно (Stage) приложения.
     */
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Тестирование сетевой нагрузки");

        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setPrefHeight(200);

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab genTab = new Tab("Генератор");
        genTab.setContent(createGeneratorPane());

        Tab recTab = new Tab("Приемник");
        recTab.setContent(createReceiverPane());

        tabPane.getTabs().addAll(genTab, recTab);

        VBox root = new VBox(10, tabPane, new Label("Лог и статистика:"), logArea);
        root.setPadding(new Insets(10));

        Scene scene = new Scene(root, 600, 500);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * Вспомогательный метод для добавления поля ввода с подписью в GridPane.
     * Убирает дублирование кода при создании интерфейса.
     * @param grid Сетка (GridPane), в которую добавляется элемент.
     * @param row Номер строки для размещения.
     * @param labelText Текст подписи.
     * @param textField Поле ввода.
     */
    private void addFieldToGrid(GridPane grid, int row, String labelText, TextField textField) {
        grid.addRow(row, new Label(labelText), textField);
    }

    /**
     * Создает и настраивает панель для вкладки "Генератор".
     * Содержит поля ввода параметров и кнопки управления.
     * @return Корневой контейнер (VBox) для вкладки.
     */
    private VBox createGeneratorPane() {
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(10));
        grid.setVgap(8);
        grid.setHgap(10);

        TextField hostField = new TextField("localhost");
        TextField portField = new TextField("8080");
        TextField countField = new TextField("1000");
        TextField sizeField = new TextField("1024");
        TextField delayField = new TextField("10");

        addFieldToGrid(grid, 0, "IP сервера:", hostField);
        addFieldToGrid(grid, 1, "Порт:", portField);
        addFieldToGrid(grid, 2, "Кол-во пакетов:", countField);
        addFieldToGrid(grid, 3, "Размер (байт):", sizeField);
        addFieldToGrid(grid, 4, "Задержка (мс):", delayField);

        Button startBtn = new Button("Запустить генератор");
        Button stopBtn = new Button("Стоп");
        stopBtn.setDisable(true);

        Generator[] generatorRef = new Generator[1];

        startBtn.setOnAction(e -> {
            try {
                String host = hostField.getText();
                int port = Integer.parseInt(portField.getText());
                int count = Integer.parseInt(countField.getText());
                int size = Integer.parseInt(sizeField.getText());
                int delay = Integer.parseInt(delayField.getText());

                Generator gen = new Generator(host, port, count, size, delay, logArea);
                generatorRef[0] = gen;

                Thread t = new Thread(gen);
                t.setDaemon(true);
                t.start();

                startBtn.setDisable(true);
                stopBtn.setDisable(false);
                logArea.appendText("Генератор запущен...\n");
            } catch (NumberFormatException ex) {
                logger.error("Ошибка ввода", ex);
                Alert alert = new Alert(Alert.AlertType.ERROR, "Проверьте правильность ввода чисел!");
                alert.show();
            }
        });

        stopBtn.setOnAction(e -> {
            if (generatorRef[0] != null) {
                generatorRef[0].stop();
                startBtn.setDisable(false);
                stopBtn.setDisable(true);
                logArea.appendText("Генератор остановлен пользователем.\n");
            }
        });

        VBox vbox = new VBox(10, grid, startBtn, stopBtn);
        vbox.setPadding(new Insets(10));
        return vbox;
    }

    /**
     * Создает и настраивает панель для вкладки "Приемник".
     * Содержит поле ввода порта и кнопки управления.
     * @return Корневой контейнер (VBox) для вкладки.
     */
    private VBox createReceiverPane() {
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(10));
        grid.setVgap(8);
        grid.setHgap(10);

        TextField portField = new TextField("8080");
        addFieldToGrid(grid, 0, "Порт для прослушивания:", portField);

        Button startBtn = new Button("Запустить приемник");
        Button stopBtn = new Button("Стоп");
        stopBtn.setDisable(true);

        Receiver[] receiverRef = new Receiver[1];

        startBtn.setOnAction(e -> {
            try {
                int port = Integer.parseInt(portField.getText());
                Receiver rec = new Receiver(port, logArea);
                receiverRef[0] = rec;

                Thread t = new Thread(rec);
                t.setDaemon(true);
                t.start();

                startBtn.setDisable(true);
                stopBtn.setDisable(false);
            } catch (NumberFormatException ex) {
                logger.error("Ошибка ввода", ex);
                Alert alert = new Alert(Alert.AlertType.ERROR, "Проверьте правильность ввода порта!");
                alert.show();
            }
        });

        stopBtn.setOnAction(e -> {
            if (receiverRef[0] != null) {
                receiverRef[0].stop();
                startBtn.setDisable(false);
                stopBtn.setDisable(true);
                logArea.appendText("Приемник остановлен пользователем.\n");
            }
        });

        VBox vbox = new VBox(10, grid, startBtn, stopBtn);
        vbox.setPadding(new Insets(10));
        return vbox;
    }
}