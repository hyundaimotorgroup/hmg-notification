package com.hmg.notification.base.domain.push;

import com.hmg.notification.infra.datasource.rdbms.RdbmsConfig;
import com.hmg.notification.infra.datasource.rdbms.privacy.CipherService;
import com.hmg.notification.infra.datasource.opensearch.OpenSearchConfig;
import com.hmg.notification.base.domain.push.record.PushRecordService;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackageClasses = {OpenSearchConfig.class, PushRecordService.class, RdbmsConfig.class, CipherService.class})
public class PushApplicationTest {

}
