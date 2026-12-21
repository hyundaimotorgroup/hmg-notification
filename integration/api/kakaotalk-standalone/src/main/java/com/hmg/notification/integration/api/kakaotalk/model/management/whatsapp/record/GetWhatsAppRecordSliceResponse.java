package com.hmg.notification.integration.api.kakaotalk.model.management.whatsapp.record;

import com.hmg.notification.base.common.api.response.SliceResponse;
import java.util.List;
import lombok.Builder;

@Builder
public record GetWhatsAppRecordSliceResponse(
    List<GetWhatsAppRecordMaskedSingleResponse> records,
    boolean hasPrevious,
    boolean hasNext) implements SliceResponse<GetWhatsAppRecordMaskedSingleResponse> {

  @Override
  public List<GetWhatsAppRecordMaskedSingleResponse> items() {
    return records;
  }

}