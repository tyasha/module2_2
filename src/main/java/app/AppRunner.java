package app;

import controller.LabelController;
import controller.PostController;
import controller.WriterController;
import repository.LabelRepository;
import repository.PostRepository;
import repository.WriterRepository;
import repository.impl.JdbcLabelRepositoryImpl;
import repository.impl.JdbcPostRepositoryImpl;
import repository.impl.JdbcWriterRepositoryImpl;
import service.LabelService;
import service.PostService;
import service.WriterService;
import view.LabelView;
import view.PostView;
import view.PowerBankView;
import view.WriterView;

import java.util.Scanner;

public class AppRunner {

    private static final Scanner SCANNER = new Scanner(System.in);

    static void main() {
        appContext().run();
    }

    private static PowerBankView appContext() {
        WriterRepository writerRepository = new JdbcWriterRepositoryImpl();
        LabelRepository labelRepository = new JdbcLabelRepositoryImpl();
        PostRepository postRepository = new JdbcPostRepositoryImpl();

        WriterService writerService = new WriterService(writerRepository, postRepository);
        LabelService labelService = new LabelService(labelRepository);
        PostService postService = new PostService(postRepository, labelRepository, writerRepository);

        WriterController writerController = new WriterController(writerService, new WriterView(SCANNER));
        LabelController labelController = new LabelController(labelService, new LabelView(SCANNER));
        PostController postController =
                new PostController(postService, writerService, new PostView(SCANNER));

        return new PowerBankView(SCANNER, writerController, postController, labelController);
    }
}
