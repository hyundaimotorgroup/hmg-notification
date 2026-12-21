package com.hmg.notification.integration.batch.notification.writer.email;

import com.hmg.notification.base.common.utils.LambdaUtils.LambdaTuple2;
import com.hmg.notification.base.common.utils.ObjectMapperUtils;
import com.hmg.notification.base.domain.email.template.model.dto.EmailTemplateEntryPayloadsDetailDto;
import com.hmg.notification.infra.datasource.redis.SimpleCacheRepository;
import io.micrometer.common.util.StringUtils;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

import static com.hmg.notification.integration.batch.notification.job.TemplateJobConfiguration.TEMPLATE_KEY_FORMAT;

@Component
@Slf4j
public class EmailTemplateWriter {

    private final SimpleCacheRepository simpleCacheRepository;

    EmailTemplateWriter(@NonNull final SimpleCacheRepository simpleCacheRepository) {
        this.simpleCacheRepository = simpleCacheRepository;
    }

    @Bean
    @StepScope
    public ItemWriter<EmailTemplateEntryPayloadsDetailDto> emailTemplateSaveWriter() {
        return (templates) -> {
            templates.getItems().stream()
                    .filter(EmailTemplateEntryPayloadsDetailDto::enabled)
                    .filter(template -> template.productId() != null)
                    .collect(Collectors.groupingBy(EmailTemplateEntryPayloadsDetailDto::productId))
                    .forEach((key, value) -> saveTemplates(value));

            templates.getItems().stream()
                    .filter(template -> !template.enabled())
                    .filter(template -> template.productId() != null)
                    .collect(Collectors.groupingBy(EmailTemplateEntryPayloadsDetailDto::productId))
                    .forEach((key, value) -> deleteTemplates(value));
        };
    }

    private void deleteTemplates(List<? extends EmailTemplateEntryPayloadsDetailDto> templates) {
        var keys = templates.stream()
                .map(template -> String.format(TEMPLATE_KEY_FORMAT, "email",
                        template.productId(),
                        template.entryId()))
                .toList();

        simpleCacheRepository.unlink(keys);
    }

    private void saveTemplates(
            List<? extends EmailTemplateEntryPayloadsDetailDto> templates) {
        var result = templates.stream()
                .map(this::ofLambdaTuples)
                .filter(item -> !StringUtils.isBlank(item.elem2()));

        simpleCacheRepository.saveAll(result);
    }

    private LambdaTuple2<String, String> ofLambdaTuples(EmailTemplateEntryPayloadsDetailDto template) {
        final String key = String.format(TEMPLATE_KEY_FORMAT, "email",
                template.productId(),
                template.entryId());
        final String value = ObjectMapperUtils.serializedToString(template);
        return new LambdaTuple2<>(key, value);
    }
}
