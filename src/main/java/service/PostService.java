package service;

import exception.WriterNotFoundException;
import model.Label;
import model.Post;
import model.PostStatus;
import repository.LabelRepository;
import repository.PostRepository;
import repository.WriterRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class PostService {

    private final PostRepository postRepository;
    private final LabelRepository labelRepository;
    private final WriterRepository writerRepository;

    public PostService(PostRepository postRepository,
                       LabelRepository labelRepository,
                       WriterRepository writerRepository) {
        this.postRepository = postRepository;
        this.labelRepository = labelRepository;
        this.writerRepository = writerRepository;
    }

    public Optional<Post> findById(Long id) {
        return postRepository.findById(id);
    }

    public List<Post> findAll() {
        return postRepository.findAll();
    }

    public Long create(Post post) {
        Long writerId = post.getWriter().getId();
        if (Objects.isNull(writerId) || writerRepository.findById(writerId).isEmpty()) {
            throw new WriterNotFoundException("Писатель с таким id не найден");
        }

        for (Label label : post.getLabels()) {
            Optional<Label> byName = labelRepository.findByName(label.getName());
            if (byName.isPresent()) {
                label.setId(byName.get().getId());
            } else {
                label.setId(labelRepository.add(label).getId());
            }
        }

        return postRepository.add(post).getId();
    }

    // update меняет только поля поста (content/updated/status).
    // Набор меток (post_label) НЕ пересинхронизируется
    public boolean update(Post post) {
        return postRepository.update(post);
    }

    public boolean deleteById(Long id) {
        Optional<Post> post = postRepository.findById(id);
        if (post.isPresent()) {
            post.get().setStatus(PostStatus.DELETED);
            return postRepository.update(post.get());
        }
        return false;
    }
}
