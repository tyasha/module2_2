package controller;

import exception.WriterHasPostsException;
import model.Writer;
import service.WriterService;
import view.WriterView;

import java.util.Optional;

public class WriterController implements CrudController {

    private final WriterService writerService;
    private final WriterView writerView;

    public WriterController(WriterService writerService, WriterView writerView) {
        this.writerService = writerService;
        this.writerView = writerView;
    }

    public void create() {
        Writer writer = writerView.readNewWriter();
        Long id = writerService.create(writer);
        writerView.showMessage("Создан писатель id=" + id);
    }

    public void findById() {
        Long id = writerView.readId();
        Optional<Writer> writer = writerService.findById(id);
        if (writer.isPresent()) {
            writerView.showOne(writer.get());
        } else {
            writerView.showNotFound();
        }
    }

    public void findAll() {
        writerView.showAll(writerService.findAll());
    }

    public void update() {
        Long id = writerView.readId();
        Writer writer = writerView.readNewWriter();
        writer.setId(id);
        boolean updated = writerService.update(writer);
        writerView.showMessage(updated ? "Обновлён." : "Писатель не найден — обновление не выполнено.");
    }

    public void delete() {
        Long id = writerView.readId();
        try {
            boolean deleted = writerService.deleteById(id);
            writerView.showMessage(deleted ? "Удалён." : "Писатель не найден — удаление не выполнено.");
        } catch (WriterHasPostsException e) {
            writerView.showMessage("Нельзя удалить: " + e.getMessage());
        }
    }
}
