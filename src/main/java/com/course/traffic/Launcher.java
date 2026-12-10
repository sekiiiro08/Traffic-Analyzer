package com.course.traffic;

/**
 * Вспомогательный класс для обхода ограничений JavaFX при запуске из JAR.
 * Вызывает главный метод класса MainApp.
 */
public class Launcher {
    /**
     * Главный метод, перенаправляющий вызов в MainApp.
     * @param args Аргументы командной строки.
     */
    public static void main(String[] args) {
        MainApp.main(args);
    }
}