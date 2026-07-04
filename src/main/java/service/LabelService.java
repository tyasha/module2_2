package service;

import model.Label;
import repository.LabelRepository;

import java.util.List;
import java.util.Optional;

public class LabelService {

    private final LabelRepository labelRepository;

    public LabelService(LabelRepository labelRepository) {
        this.labelRepository = labelRepository;
    }

    public Optional<Label> findById(Long id) {
        return labelRepository.findById(id);
    }

    public List<Label> findAll() {
        return labelRepository.findAll();
    }

    public Long create(Label label) {
        return labelRepository.add(label).getId();
    }

    public boolean update(Label label) {
        return labelRepository.update(label);
    }

    public boolean deleteById(Long id) {
        return labelRepository.delete(id);
    }
}
