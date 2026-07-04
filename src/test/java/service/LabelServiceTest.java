package service;

import model.Label;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import repository.LabelRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LabelServiceTest {

    @Mock
    private LabelRepository labelRepository;

    private LabelService labelService;

    @BeforeEach
    void setUp() {
        labelService = new LabelService(labelRepository);
    }

    @Test
    void findById() {
        Optional<Label> label = Optional.of(new Label("java"));
        when(labelRepository.findById(5L)).thenReturn(label);

        assertEquals(label, labelService.findById(5L));
    }

    @Test
    void findAll() {
        List<Label> labels = List.of(new Label("java"), new Label("sql"));
        when(labelRepository.findAll()).thenReturn(labels);

        assertEquals(labels, labelService.findAll());
    }

    @Test
    void create() {
        Label label = new Label("java");
        label.setId(5L);
        when(labelRepository.add(label)).thenReturn(label);

        assertEquals(5L, labelService.create(label));
    }

    @Test
    void update() {
        Label label = new Label("java");
        when(labelRepository.update(label)).thenReturn(true);

        assertTrue(labelService.update(label));
    }

    @Test
    void deleteById() {
        when(labelRepository.delete(5L)).thenReturn(true);

        assertTrue(labelService.deleteById(5L));
        verify(labelRepository).delete(5L);
    }
}
