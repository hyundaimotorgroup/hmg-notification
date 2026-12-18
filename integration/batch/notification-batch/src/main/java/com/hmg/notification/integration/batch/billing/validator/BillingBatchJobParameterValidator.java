package com.hmg.notification.integration.batch.billing.validator;

import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.InvalidJobParametersException;
import org.springframework.batch.core.job.parameters.JobParametersValidator;

public class BillingBatchJobParameterValidator implements JobParametersValidator {

    @Override
    public void validate(final JobParameters parameters) throws InvalidJobParametersException {
        if (parameters != null) {
            final var timeUnit = parameters.getParameter("timeUnit");
            if (timeUnit == null) {
                throw new InvalidJobParametersException("Parameter 'timeUnit' is required");
            }
//      if (timeUnit.getType() != TimeUnit.class) {
//        throw new InvalidJobParametersException("Parameter 'timeUnit' is not of type " + TimeUnit.class.getName());
//      }
        }
    }
}
