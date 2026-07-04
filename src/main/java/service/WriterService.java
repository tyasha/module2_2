package service;

import exception.WriterHasPostsException;
import model.Writer;
import repository.PostRepository;
import repository.WriterRepository;

import java.util.List;
import java.util.Optional;

public class WriterService {

    private final WriterRepository writerRepository;
    private final PostRepository postRepository;


    public WriterService(WriterRepository writerRepository, PostRepository postRepository) {
        this.writerRepository = writerRepository;
        this.postRepository = postRepository;
    }

    public Optional<Writer> findById(Long id) {
        return writerRepository.findById(id);
    }

    public List<Writer> findAll() {
        return writerRepository.findAll();
    }

    public Long create(Writer writer) {
        return writerRepository.add(writer).getId();
    }

    public boolean update(Writer writer) {
        return writerRepository.update(writer);
    }

    public boolean deleteById(Long id) {
        boolean existsByWriterId = postRepository.existsByWriterId(id);
        if (existsByWriterId) {
            throw new WriterHasPostsException("Нельзя удалить писателя id=" + id + ": у него есть посты");
        }

        return writerRepository.delete(id);

    }
}
