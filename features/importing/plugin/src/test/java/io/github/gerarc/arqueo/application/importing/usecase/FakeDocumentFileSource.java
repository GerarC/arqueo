package io.github.gerarc.arqueo.application.importing.usecase;

import io.github.gerarc.arqueo.domain.importing.model.SourceFile;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentFileSource;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** In-memory file source: the files it lists are the ones added to it, in order. */
final class FakeDocumentFileSource implements DocumentFileSource {

    private final List<SourceFile> files = new ArrayList<>();

    FakeDocumentFileSource add(SourceFile file) {
        files.add(file);
        return this;
    }

    @Override
    public List<SourceFile> list(List<Path> roots) {
        return List.copyOf(files);
    }
}
