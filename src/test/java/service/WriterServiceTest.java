package service;

import exception.WriterHasPostsException;
import model.Writer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import repository.PostRepository;
import repository.WriterRepository;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WriterServiceTest {

    @Mock
    private WriterRepository writerRepository;
    @Mock
    private PostRepository postRepository;

    private WriterService writerService;

    @BeforeEach
    void setUp() {
        writerService = new WriterService(writerRepository, postRepository);
    }

    @Test
    void findById() {
        Optional<Writer> writer = Optional.of(new Writer("Yakov", "Byakov"));
        when(writerRepository.findById(5L)).thenReturn(writer);

        Assertions.assertEquals(writer, writerService.findById(5L));
        verify(writerRepository).findById(5L);
    }

    @Test
    void findAll() {
        ArrayList<Writer> writers = new ArrayList<>(List.of(new Writer("Yakov", "Byakov"), new Writer("Ivan", "Ivanov")));
        when(writerRepository.findAll()).thenReturn(writers);

        Assertions.assertEquals(writers, writerService.findAll());
        verify(writerRepository).findAll();
    }

    @Test
    void create() {
        Writer writer = new Writer("Yakov", "Byakov");
        writer.setId(5L);
        when(writerRepository.add(writer)).thenReturn(writer);

        Assertions.assertEquals(5L, writerService.create(writer));
        verify(writerRepository).add(writer);
    }

    @Test
    void update() {
        Writer writer = new Writer("Yakov", "Byakov");
        when(writerRepository.update(writer)).thenReturn(Boolean.TRUE);

        Assertions.assertEquals(Boolean.TRUE, writerService.update(writer));
        verify(writerRepository).update(writer);
    }

    @Test
    @DisplayName("deleteById: бросает исключение, если у писателя есть посты")
    void deleteById_whenWriterHasPosts_throwsException() {
      when(postRepository.existsByWriterId(any())).thenReturn(Boolean.TRUE);
      assertThrows(WriterHasPostsException.class, () -> writerService.deleteById(5L));
    }

    @Test
    @DisplayName("deleteById: удаляет писателя, если у него нет постов")
    void deleteById_whenNoPosts_deletesWriter() {
        when(postRepository.existsByWriterId(5L)).thenReturn(Boolean.FALSE);
        when(writerRepository.delete(5L)).thenReturn(Boolean.TRUE);

        Assertions.assertEquals(Boolean.TRUE, writerService.deleteById(5L));
        verify(writerRepository).delete(5L);
    }
}