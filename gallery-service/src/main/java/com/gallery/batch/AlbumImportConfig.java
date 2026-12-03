package com.gallery.batch;

import com.gallery.model.Album;
import com.gallery.repository.AlbumRepository;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.listener.SkipListener;
import org.springframework.batch.core.listener.StepExecutionListener;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.FlatFileParseException;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class AlbumImportConfig {
    public static final String JOB_NAME = "albumImport";

    @Bean
    public Job albumImportJob(JobRepository jobRepository, Step albumImportStep) {
        return new JobBuilder(JOB_NAME, jobRepository).start(albumImportStep).build();
    }

    @Bean
    public Step albumImportStep(JobRepository jobRepository,
                                PlatformTransactionManager transactionManager,
                                FlatFileItemReader<AlbumRow> albumRowReader,
                                AlbumImportProcessor processor,
                                ItemWriter<Album> albumWriter,
                                AlbumImportListener listener,
                                @Value("${gallery.import.chunk-size}") int chunkSize,
                                @Value("${gallery.import.skip-limit}") int skipLimit) {
        StepExecutionListener stepListener = listener;
        SkipListener<AlbumRow, Album> skipListener = listener;
        return new StepBuilder("albumImportStep", jobRepository)
                .<AlbumRow, Album>chunk(chunkSize)
                .transactionManager(transactionManager)
                .reader(albumRowReader)
                .processor(processor)
                .writer(albumWriter)
                .listener(stepListener)
                .faultTolerant()
                .skip(FlatFileParseException.class)
                .skip(InvalidRowException.class)
                .skipLimit(skipLimit)
                .listener(skipListener)
                .build();
    }

    @Bean
    @StepScope
    public FlatFileItemReader<AlbumRow> albumRowReader(@Value("#{jobParameters['path']}") String path) {
        return new FlatFileItemReaderBuilder<AlbumRow>()
                .name("albumRowReader")
                .resource(new FileSystemResource(path))
                .linesToSkip(1)
                .delimited()
                .names("name", "description", "owner")
                .fieldSetMapper(fieldSet -> {
                    AlbumRow row = new AlbumRow();
                    row.setName(fieldSet.readString("name"));
                    row.setDescription(fieldSet.readString("description"));
                    row.setOwner(fieldSet.readString("owner"));
                    return row;
                })
                .build();
    }

    @Bean
    public ItemWriter<Album> albumWriter(AlbumRepository albumRepository) {
        return chunk -> albumRepository.saveAll(chunk.getItems());
    }
}
