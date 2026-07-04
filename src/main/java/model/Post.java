package model;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@RequiredArgsConstructor
public class Post {
    private Long id;
    private final Writer writer;
    @NonNull
    private String content;
    private OffsetDateTime createdAt = OffsetDateTime.now();
    private OffsetDateTime updatedAt;
    private final List<Label> labels = new ArrayList<>();
    private PostStatus status = PostStatus.ACTIVE;


    public void addLabel(Label label) {
        labels.add(label);
    }
}
