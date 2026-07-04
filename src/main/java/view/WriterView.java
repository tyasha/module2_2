package view;

import model.Writer;

import java.util.List;
import java.util.Scanner;

public class WriterView {

    private final Scanner scanner;

    public WriterView(Scanner scanner) {
        this.scanner = scanner;
    }

    public Writer readNewWriter() {
        System.out.print("Имя: ");
        String firstName = scanner.nextLine().trim();
        System.out.print("Фамилия: ");
        String lastName = scanner.nextLine().trim();
        return new Writer(firstName, lastName);
    }

    public Long readId() {
        System.out.print("id писателя: ");
        return Long.parseLong(scanner.nextLine().trim());
    }

    public void showOne(Writer writer) {
        System.out.println("#" + writer.getId() + " " + writer.getFirstName() + " " + writer.getLastName());
    }

    public void showAll(List<Writer> writers) {
        if (writers.isEmpty()) {
            System.out.println("Писателей нет.");
            return;
        }
        writers.forEach(this::showOne);
    }

    public void showNotFound() {
        System.out.println("Писатель не найден.");
    }

    public void showMessage(String message) {
        System.out.println(message);
    }
}
