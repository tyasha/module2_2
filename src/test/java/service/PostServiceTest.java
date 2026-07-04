package service;

import exception.WriterNotFoundException;
import model.Label;
import model.Post;
import model.PostStatus;
import model.Writer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import repository.LabelRepository;
import repository.PostRepository;
import repository.WriterRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private LabelRepository labelRepository;

    @Mock
    private WriterRepository writerRepository;

    private PostService postService;

    @BeforeEach
    void setUp() {
        postService = new PostService(postRepository, labelRepository, writerRepository);
    }

    @Test
    void findById() {
        Optional<Post> post = Optional.of(new Post(new Writer("John", "Doe"), "hello"));
        when(postRepository.findById(5L)).thenReturn(post);

        assertEquals(post, postService.findById(5L));
    }

    @Test
    void findAll() {
        List<Post> posts = List.of(
                new Post(new Writer("John", "Doe"), "hello"),
                new Post(new Writer("Jane", "Roe"), "world"));
        when(postRepository.findAll()).thenReturn(posts);

        assertEquals(posts, postService.findAll());
    }

    @Test
    @DisplayName("create: писателя нет → WriterNotFoundException")
    void create_writerNotFound_throwsException() {
        Writer writer = new Writer("John", "Doe");
        writer.setId(5L);
        Post post = new Post(writer, "hello");
        when(writerRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(WriterNotFoundException.class, () -> postService.create(post));
        verify(writerRepository).findById(5L);

    }

    @Test
    @DisplayName("create: новая метка → вставляется в БД")
    void create_newLabel_addsLabel() {
        Writer writer = new Writer("John", "Doe");
        writer.setId(5L);
        Label label = new Label("Label");
        Post post = new Post(writer, "hello");
        post.addLabel(label);
        post.setId(5L);

        when(postRepository.add(post)).thenReturn(post);
        when(writerRepository.findById(5L)).thenReturn(Optional.of(writer));
        when(labelRepository.findByName(label.getName())).thenReturn(Optional.empty());
        when(labelRepository.add(label)).thenReturn(label);


        assertEquals(5L, postService.create(post));
        verify(writerRepository).findById(5L);
        verify(labelRepository).findByName(label.getName());
        verify(labelRepository).add(label);

    }

    @Test
    @DisplayName("create: метка уже есть → повторно не вставляется")
    void create_existingLabel_doesNotAddLabel() {
        Writer writer = new Writer("John", "Doe");
        writer.setId(5L);
        Label label = new Label("Label");
        Post post = new Post(writer, "hello");
        post.addLabel(label);
        post.setId(5L);

        when(postRepository.add(post)).thenReturn(post);
        when(writerRepository.findById(5L)).thenReturn(Optional.of(writer));
        when(labelRepository.findByName(label.getName())).thenReturn(Optional.of(label));


        assertEquals(5L, postService.create(post));
        verify(writerRepository).findById(5L);
        verify(labelRepository).findByName(label.getName());
        verify(labelRepository, never()).add(label);
    }

    @Test
    @DisplayName("update: пробрасывает результат репозитория")
    void update() {
        Post post = new Post(new Writer("John", "Doe"), "hello");
        when(postRepository.update(post)).thenReturn(true);

        assertTrue(postService.update(post));
    }

    @Test
    @DisplayName("deleteById: пост есть → помечается DELETED и сохраняется")
    void deleteById_postExists_softDeletes() {
        Writer writer = new Writer("John", "Doe");
        Post post = new Post(writer, "hello");
        post.setId(5L);

        when(postRepository.findById(5L)).thenReturn(Optional.of(post));
        when(postRepository.update(post)).thenReturn(true);
        boolean result = postService.deleteById(5L);

        assertTrue(result);
        verify(postRepository).update(post);
        assertEquals(PostStatus.DELETED, post.getStatus());
    }

    @Test
    @DisplayName("deleteById: поста нет → false, update не вызывается")
    void deleteById_postNotFound_returnsFalse() {
        when(postRepository.findById(5L)).thenReturn(Optional.empty());
        boolean result = postService.deleteById(5L);

        assertFalse(result);
        verify(postRepository,never()).update(any());
    }
}
