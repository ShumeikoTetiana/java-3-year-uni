package com.gallery.batch;

import com.gallery.model.Album;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.listener.SkipListener;
import org.springframework.batch.core.listener.StepExecutionListener;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.infrastructure.item.file.FlatFileParseException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class AlbumImportListener implements StepExecutionListener, SkipListener<AlbumRow, Album> {
    public static final String IMPORT_USER = "csv-import";

    @Override
    public void beforeStep(StepExecution stepExecution) {
        SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken
                .authenticated(IMPORT_USER, null, List.of(new SimpleGrantedAuthority("ROLE_IMPORT"))));
    }

    @Override
    public void onSkipInRead(Throwable t) {
        if (t instanceof FlatFileParseException e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            log.warn("Import: line {} skipped - {}", e.getLineNumber(), cause.getMessage());
        } else {
            log.warn("Import: row skipped while reading - {}", t.getMessage());
        }
    }

    @Override
    public void onSkipInProcess(AlbumRow item, Throwable t) {
        log.warn("Import: line {} skipped - {}", item.getLineNumber(), t.getMessage());
    }
}
