package com.hmg.notification.base.domain.sms.record;

import com.hmg.notification.infra.datasource.rdbms.privacy.EncryptedColumnConverter;
import jakarta.persistence.Convert;
import jakarta.persistence.Converts;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "sms_records")
@Converts({
    @Convert(converter = EncryptedColumnConverter.class, attributeName = "recipientNumber"),
    @Convert(converter = EncryptedColumnConverter.class, attributeName = "title"),
    @Convert(converter = EncryptedColumnConverter.class, attributeName = "body"),
})
@SuperBuilder
@AllArgsConstructor(access = AccessLevel.PROTECTED)
public class SmsRecordEntity extends SmsRecord {

}
