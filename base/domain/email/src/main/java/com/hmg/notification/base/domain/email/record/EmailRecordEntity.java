package com.hmg.notification.base.domain.email.record;

import com.hmg.notification.infra.datasource.rdbms.privacy.EncryptedColumnConverter;
import jakarta.persistence.Convert;
import jakarta.persistence.Converts;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "email_records")
@Converts({
    @Convert(converter = EncryptedColumnConverter.class, attributeName = "recipientEmail"),
    @Convert(converter = EncryptedColumnConverter.class, attributeName = "recipientName"),
    @Convert(converter = EncryptedColumnConverter.class, attributeName = "subject"),
    @Convert(converter = EncryptedColumnConverter.class, attributeName = "text"),
    @Convert(converter = EncryptedColumnConverter.class, attributeName = "html")
})
@SuperBuilder
@AllArgsConstructor
public class EmailRecordEntity extends EmailRecord {

}
