package view;

import model.Label;

import java.util.List;
import java.util.Scanner;

public class LabelView {

    private final Scanner scanner;

    public LabelView(Scanner scanner) {
        this.scanner = scanner;
    }

    public Label readNewLabel() {
        System.out.print("Название метки: ");
        String name = scanner.nextLine().trim();
        return new Label(name);
    }

    public Long readId() {
        System.out.print("id метки: ");
        return Long.parseLong(scanner.nextLine().trim());
    }

    public void showOne(Label label) {
        System.out.println("#" + label.getId() + " " + label.getName());
    }

    public void showAll(List<Label> labels) {
        if (labels.isEmpty()) {
            System.out.println("Меток нет.");
            return;
        }
        labels.forEach(this::showOne);
    }

    public void showNotFound() {
        System.out.println("Метка не найдена.");
    }

    public void showMessage(String message) {
        System.out.println(message);
    }
}
