package com.hmg.notification.backends.sms;

import com.hmg.notification.modules.csp.nhn.NhnCloudConfig;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackageClasses = {NhnCloudConfig.class, NhnSmsClient.class})
public class SmsApplication {

}
