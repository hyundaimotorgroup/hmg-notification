package com.hmg.notification.integration.batch.notification.step.kakaotalk;

import com.hmg.notification.base.domain.kakaotalk.template.model.dto.KakaotalkTemplateDetailDto;
import com.hmg.notification.base.domain.kakaotalk.template.model.entity.KakaotalkTemplateEntity;
import com.hmg.notification.integration.batch.notification.processor.kakaotalk.KakaotalkTemplateProcessor;
import com.hmg.notification.integration.batch.notification.reader.kakaotalk.KakaotalkTemplateReader;
import com.hmg.notification.integration.batch.notification.writer.kakotalk.KakaotalkTemplateWriter;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.configuration.annotation.JobScope;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.stereotype.Component;

import static com.hmg.notification.integration.batch.notification.job.TemplateJobConfiguration.DEFAULT_CHUNK_SIZE;

@Slf4j
@Component
public class KakaoTemplateStep {

    public static final String KAKAO_TEMPLATE_SAVE_STEP_NAME = "kakaotalkTemplateSaveStep";

    private final KakaotalkTemplateProcessor kakaotalkTemplateProcessor;
    private final KakaotalkTemplateWriter kakaotalkTemplateWriter;
    private final KakaotalkTemplateReader kakaotalkTemplateReader;

    KakaoTemplateStep(
            @NonNull final KakaotalkTemplateProcessor kakaotalkTemplateProcessor,
            @NonNull final KakaotalkTemplateWriter kakaotalkTemplateWriter,
            @NonNull final KakaotalkTemplateReader kakaotalkTemplateReader) {
        this.kakaotalkTemplateProcessor = kakaotalkTemplateProcessor;
        this.kakaotalkTemplateWriter = kakaotalkTemplateWriter;
        this.kakaotalkTemplateReader = kakaotalkTemplateReader;
    }

    @Bean(KAKAO_TEMPLATE_SAVE_STEP_NAME)
    @JobScope
    public Step kakaotalkTemplateSaveStep(
            @Value("#{jobParameters[chunkSize]}") final Integer chunkSize,
            JobRepository jobRepository, JpaTransactionManager jpaTransactionManager) {
        return new StepBuilder(KAKAO_TEMPLATE_SAVE_STEP_NAME, jobRepository)
                .<KakaotalkTemplateEntity, KakaotalkTemplateDetailDto>chunk(
                        chunkSize != null ? chunkSize : DEFAULT_CHUNK_SIZE,
                        jpaTransactionManager)
                .reader(kakaotalkTemplateReader.kakaotalkEnableTemplateReader())
                .processor(kakaotalkTemplateProcessor.getKakaotalkTemplateProcessor())
                .writer(kakaotalkTemplateWriter.kakaotalkTemplateSaveWriter())
                .build();
    }
}
