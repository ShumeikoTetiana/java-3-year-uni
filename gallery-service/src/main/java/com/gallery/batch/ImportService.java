package com.gallery.batch;

import com.gallery.dto.ImportStatus;
import com.gallery.exception.ConflictException;
import com.gallery.exception.NotFoundException;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.launch.support.JobOperatorFactoryBean;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.context.ApplicationContext;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.stereotype.Service;

import java.nio.file.Path;

@Service
public class ImportService {
    private final Job job;
    private final JobRepository jobRepository;
    private final ImportFiles files;
    private final JobOperator operator;

    public ImportService(Job albumImportJob, JobRepository jobRepository, ImportFiles files,
                         ApplicationContext context) throws Exception {
        this.job = albumImportJob;
        this.jobRepository = jobRepository;
        this.files = files;
        JobOperatorFactoryBean factory = new JobOperatorFactoryBean();
        factory.setApplicationContext(context);
        factory.setJobRepository(jobRepository);
        factory.setTaskExecutor(new SimpleAsyncTaskExecutor("album-import-"));
        factory.afterPropertiesSet();
        this.operator = factory.getObject();
    }

    public long start(String fileName, boolean force, String requestedBy) {
        Path file = files.resolve(fileName);
        JobParametersBuilder builder = new JobParametersBuilder()
                .addString("file", fileName)
                .addString("hash", files.sha256(file))
                .addString("path", file.toString(), false)
                .addString("requestedBy", requestedBy, false);
        if (force) {
            builder.addLong("run.id", System.currentTimeMillis());
        }
        JobParameters parameters = builder.toJobParameters();
        JobExecution last = jobRepository.getLastJobExecution(AlbumImportConfig.JOB_NAME, parameters);
        if (last != null && "COMPLETED".equals(String.valueOf(last.getStatus()))) {
            throw new ConflictException("File " + fileName + " was already imported (use force=true to import again)");
        }
        try {
            return operator.start(job, parameters).getId();
        } catch (Exception e) {
            throw new IllegalStateException("Cannot start import: " + e.getMessage(), e);
        }
    }

    public ImportStatus status(long executionId) {
        JobExecution execution = jobRepository.getJobExecution(executionId);
        if (execution == null) {
            throw new NotFoundException("Import execution not found: " + executionId);
        }
        long read = 0, write = 0, filter = 0, skip = 0;
        for (StepExecution step : execution.getStepExecutions()) {
            read += step.getReadCount();
            write += step.getWriteCount();
            filter += step.getFilterCount();
            skip += step.getSkipCount();
        }
        return new ImportStatus(executionId, String.valueOf(execution.getStatus()),
                execution.getExitStatus().getExitCode(), read, write, filter, skip);
    }
}
