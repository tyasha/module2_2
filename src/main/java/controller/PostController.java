package controller;

import exception.WriterNotFoundException;
import model.Label;
import model.Post;
import model.PostStatus;
import model.Writer;
import service.PostService;
import service.WriterService;
import view.PostView;

import java.util.Optional;

public class PostController implements CrudController {

    private final PostService postService;
    private final WriterService writerService;
    private final PostView postView;

    public PostController(PostService postService, WriterService writerService, PostView postView) {
        this.postService = postService;
        this.writerService = writerService;
        this.postView = postView;
    }

    public void create() {
        Long writerId = postView.readWriterId();
        Optional<Writer> writer = writerService.findById(writerId);
        if (writer.isEmpty()) {
            postView.showMessage("Писатель id=" + writerId + " не найден — пост не создан.");
            return;
        }

        Post post = new Post(writer.get(), postView.readContent());
        for (Label label : postView.readLabels()) {
            post.addLabel(label);
        }

        try {
            Long id = postService.create(post);
            postView.showMessage("Создан пост id=" + id);
        } catch (WriterNotFoundException e) {
            postView.showMessage(e.getMessage());
        }
    }

    public void findById() {
        Long id = postView.readId();
        Optional<Post> post = postService.findById(id);
        if (post.isPresent()) {
            postView.showOne(post.get());
        } else {
            postView.showNotFound();
        }
    }

    public void findAll() {
        postView.showAll(postService.findAll());
    }

    public void update() {
        Long id = postView.readId();
        Optional<Post> existing = postService.findById(id);
        if (existing.isEmpty()) {
            postView.showNotFound();
            return;
        }

        Post post = existing.get();
        post.setContent(postView.readContent());
        post.setStatus(postView.readStatus());

        boolean updated = postService.update(post);
        postView.showMessage(updated ? "Обновлён." : "Обновление не выполнено.");
    }

    public void delete() {
        Long id = postView.readId();
        boolean deleted = postService.deleteById(id);
        postView.showMessage(deleted ? "Помечен удалённым (soft delete)." : "Пост не найден — удаление не выполнено.");
    }
}
