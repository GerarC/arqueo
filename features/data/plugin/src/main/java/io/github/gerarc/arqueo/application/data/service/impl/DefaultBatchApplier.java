package io.github.gerarc.arqueo.application.data.service.impl;

import io.github.gerarc.arqueo.application.data.service.BatchApplier;
import io.github.gerarc.arqueo.application.data.utils.EntityChangeApplier;
import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;
import io.github.gerarc.arqueo.domain.data.model.ChangeRecord;
import io.github.gerarc.arqueo.domain.data.model.DeleteEntityCommand;
import io.github.gerarc.arqueo.domain.data.model.SaveEntitiesCommand;
import io.github.gerarc.arqueo.domain.data.model.SaveEntityCommand;
import io.github.gerarc.arqueo.domain.data.spi.EntityWriter;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.CONFLICT;

public final class DefaultBatchApplier implements BatchApplier {

    private final EntityChangeApplier applier;

    public DefaultBatchApplier(List<EntityWriter> writers, ClockPort clock) {
        this.applier = new EntityChangeApplier(writers, clock);
    }

    /** If one change fails, the ones already applied are put back and nothing stays. */
    @Override
    public List<ChangeRecord> apply(SaveEntitiesCommand command) {
        List<ChangeRecord> done = new ArrayList<>();
        Set<String> touched = new HashSet<>();
        try {
            for (SaveEntityCommand save : command.saves()) {
                if (save.id().isPresent() && !touched.add(save.entity() + "/" + save.id().get())) {
                    throw new DataQueryException(CONFLICT, save.entity(), save.id().get());
                }
                done.add(applier.save(save));
            }
            for (DeleteEntityCommand delete : command.deletes()) {
                if (!touched.add(delete.entity() + "/" + delete.id())) {
                    throw new DataQueryException(CONFLICT, delete.entity(), delete.id());
                }
                done.add(applier.delete(delete));
            }
        } catch (RuntimeException failure) {
            for (int i = done.size() - 1; i >= 0; i--) {
                applier.revert(done.get(i));
            }
            throw failure;
        }
        return done;
    }
}
