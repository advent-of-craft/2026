package com.christmastown.postoffice;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

final class PostOfficeFixture {

    final Path run;
    private final Deque<String> answers = new ArrayDeque<>();
    private boolean atADesk;
    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final ByteArrayOutputStream err = new ByteArrayOutputStream();

    PostOfficeFixture(Path run) {
        this.run = run;
    }

    PostOfficeFixture elfAtTheDesk(String... answers) {
        this.atADesk = true;
        this.answers.addAll(List.of(answers));
        return this;
    }

    int post(String... args) {
        out.reset();
        err.reset();
        Terminal terminal = question -> atADesk ? Optional.ofNullable(answers.poll()) : Optional.empty();
        PostOffice postOffice = new PostOffice(Path.of("."), run, terminal,
                new PrintStream(out, true, StandardCharsets.UTF_8), new PrintStream(err, true, StandardCharsets.UTF_8));
        return postOffice.run(args);
    }

    String out() {
        return out.toString(StandardCharsets.UTF_8);
    }

    String err() {
        return err.toString(StandardCharsets.UTF_8);
    }
}
