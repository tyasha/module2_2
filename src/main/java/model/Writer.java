package model;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@RequiredArgsConstructor
public class Writer {
    private Long id;
    @NonNull
    private String firstName;
    @NonNull
    private String lastName;
    private final List<Post> postList = new ArrayList<>();

    public void addPost(Post post) {
        postList.add(post);
    }
}
