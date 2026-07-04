package controller;

import exception.DuplicateLabelException;
import model.Label;
import service.LabelService;
import view.LabelView;

import java.util.Optional;

public class LabelController implements CrudController {

    private final LabelService labelService;
    private final LabelView labelView;

    public LabelController(LabelService labelService, LabelView labelView) {
        this.labelService = labelService;
        this.labelView = labelView;
    }

    public void create() {
        Label label = labelView.readNewLabel();
        try {
            Long id = labelService.create(label);
            labelView.showMessage("Создана метка id=" + id);
        } catch (DuplicateLabelException e) {
            labelView.showMessage("Метка с таким названием уже существует.");
        }
    }

    public void findById() {
        Long id = labelView.readId();
        Optional<Label> label = labelService.findById(id);
        if (label.isPresent()) {
            labelView.showOne(label.get());
        } else {
            labelView.showNotFound();
        }
    }

    public void findAll() {
        labelView.showAll(labelService.findAll());
    }

    public void update() {
        Long id = labelView.readId();
        Label label = labelView.readNewLabel();
        label.setId(id);
        boolean updated = labelService.update(label);
        labelView.showMessage(updated ? "Обновлена." : "Метка не найдена — обновление не выполнено.");
    }

    public void delete() {
        Long id = labelView.readId();
        boolean deleted = labelService.deleteById(id);
        labelView.showMessage(deleted ? "Удалена." : "Метка не найдена — удаление не выполнено.");
    }
}
