package repository;

import model.Post;

public interface PostRepository extends GenericRepository<Post, Long> {
    boolean existsByWriterId(Long writerId);
}
