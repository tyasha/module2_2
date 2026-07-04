package view;

import model.Label;
import model.Post;
import model.PostStatus;

import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class PostView {

    private final Scanner scanner;

    public PostView(Scanner scanner) {
        this.scanner = scanner;
    }

    public Long readWriterId() {
        System.out.print("id писателя: ");
        return Long.parseLong(scanner.nextLine().trim());
    }

    public String readContent() {
        System.out.print("Текст поста: ");
        return scanner.nextLine().trim();
    }

    public Long readId() {
        System.out.print("id поста: ");
        return Long.parseLong(scanner.nextLine().trim());
    }

    /** Метки вводятся через запятую: "java, spring, jdbc". Пустой ввод — без меток. */
    public List<Label> readLabels() {
        System.out.print("Метки через запятую (можно пусто): ");
        String line = scanner.nextLine().trim();
        if (line.isEmpty()) {
            return List.of();
        }
        return java.util.Arrays.stream(line.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Label::new)
                .collect(Collectors.toList());
    }

    public PostStatus readStatus() {
        System.out.print("Статус (ACTIVE / UNDER_REVIEW / DELETED): ");
        return PostStatus.valueOf(scanner.nextLine().trim().toUpperCase());
    }

    public void showOne(Post post) {
        String labels = post.getLabels().stream()
                .map(Label::getName)
                .collect(Collectors.joining(", "));
        System.out.println("#" + post.getId()
                + " | " + post.getContent()
                + " | " + post.getStatus()
                + " | автор: " + post.getWriter().getFirstName() + " " + post.getWriter().getLastName()
                + " | метки: " + (labels.isEmpty() ? "-" : labels));
    }

    public void showAll(List<Post> posts) {
        if (posts.isEmpty()) {
            System.out.println("Постов нет.");
            return;
        }
        posts.forEach(this::showOne);
    }

    public void showNotFound() {
        System.out.println("Пост не найден.");
    }

    public void showMessage(String message) {
        System.out.println(message);
    }
}
