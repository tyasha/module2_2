package view;

import controller.CrudController;
import controller.LabelController;
import controller.PostController;
import controller.WriterController;

import java.util.Scanner;

/**
 * Корневая view приложения: держит все меню (главное + CRUD-подменю)
 * и цикл взаимодействия с пользователем. AppRunner только собирает зависимости
 * и вызывает {@link #run()}.
 */
public class PowerBankView {

    private final Scanner scanner;
    private final WriterController writerController;
    private final PostController postController;
    private final LabelController labelController;

    public PowerBankView(Scanner scanner,
                         WriterController writerController,
                         PostController postController,
                         LabelController labelController) {
        this.scanner = scanner;
        this.writerController = writerController;
        this.postController = postController;
        this.labelController = labelController;
    }

    public void run() {
        while (true) {
            System.out.println();
            System.out.println("=== CRUD ===");
            System.out.println("1 - Писатели");
            System.out.println("2 - Посты");
            System.out.println("3 - Метки");
            System.out.println("0 - Выход");
            System.out.print("Выбор: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> crudMenu("Писатели", writerController);
                    case "2" -> crudMenu("Посты", postController);
                    case "3" -> crudMenu("Метки", labelController);
                    case "0" -> {
                        System.out.println("Пока!");
                        return;
                    }
                    default -> System.out.println("Нет такого пункта.");
                }
            } catch (RuntimeException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private void crudMenu(String title, CrudController controller) {
        while (true) {
            printCrudMenu(title);
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> controller.create();
                case "2" -> controller.findById();
                case "3" -> controller.findAll();
                case "4" -> controller.update();
                case "5" -> controller.delete();
                case "0" -> {
                    return;
                }
                default -> System.out.println("Нет такого пункта.");
            }
        }
    }

    private void printCrudMenu(String title) {
        System.out.println();
        System.out.println("--- " + title + " ---");
        System.out.println("1 - Создать");
        System.out.println("2 - Найти по id");
        System.out.println("3 - Показать все");
        System.out.println("4 - Обновить");
        System.out.println("5 - Удалить");
        System.out.println("0 - Назад");
        System.out.print("Выбор: ");
    }
}
