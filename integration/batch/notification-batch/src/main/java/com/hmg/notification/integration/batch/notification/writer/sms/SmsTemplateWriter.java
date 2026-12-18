package com.hmg.notification.integration.batch.notification.writer.sms;

import com.hmg.notification.base.common.utils.LambdaUtils.LambdaTuple2;
import com.hmg.notification.base.common.utils.ObjectMapperUtils;
import com.hmg.notification.base.domain.sms.template.model.dto.SmsTemplateWithPayloadsDetailDto;
import com.hmg.notification.infra.datasource.redis.SimpleCacheRepository;
import io.micrometer.common.util.StringUtils;
import lombok.NonNull;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

import static com.hmg.notification.integration.batch.notification.job.TemplateJobConfiguration.TEMPLATE_KEY_FORMAT;

@Component
public class SmsTemplateWriter {

    private final SimpleCacheRepository simpleCacheRepository;

    SmsTemplateWriter(@NonNull final SimpleCacheRepository simpleCacheRepository) {
        this.simpleCacheRepository = simpleCacheRepository;
    }

    @Bean
    @StepScope
    public ItemWriter<SmsTemplateWithPayloadsDetailDto> smsTemplateSaveWriter() {
        return (templates) -> {
            templates.getItems().stream()
                    .filter(SmsTemplateWithPayloadsDetailDto::enabled)
                    .filter(template -> template.productId() != null)
                    .collect(Collectors.groupingBy(SmsTemplateWithPayloadsDetailDto::productId))
                    .forEach((key, value) -> saveTemplates(value));

            templates.getItems().stream()
                    .filter(template -> !template.enabled())
                    .filter(template -> template.productId() != null)
                    .collect(Collectors.groupingBy(SmsTemplateWithPayloadsDetailDto::productId))
                    .forEach((key, value) -> deleteTemplates(value));
        };
    }

    private void deleteTemplates(List<? extends SmsTemplateWithPayloadsDetailDto> templates) {
        var keys = templates.stream()
                .map(template -> String.format(TEMPLATE_KEY_FORMAT, "sms", template.productId(),
                        template.entryId()))
                .toList();

        simpleCacheRepository.unlink(keys);
    }

    private void saveTemplates(List<? extends SmsTemplateWithPayloadsDetailDto> templates) {
        var result = templates.stream()
                .map(this::ofLambdaTuples)
                .filter(template -> !StringUtils.isBlank(template.elem2()));
        simpleCacheRepository.saveAll(result);
    }

    private LambdaTuple2<String, String> ofLambdaTuples(
            SmsTemplateWithPayloadsDetailDto template) {
        final String key = String.format(TEMPLATE_KEY_FORMAT, "sms", template.productId(),
                template.entryId());
        final String value = ObjectMapperUtils.serializedToString(template);
        return new LambdaTuple2<>(key, value);
    }
}
