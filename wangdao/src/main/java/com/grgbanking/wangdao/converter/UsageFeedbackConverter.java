package com.grgbanking.wangdao.converter;

import com.grgbanking.wangdao.domain.model.UsageFeedback;
import com.grgbanking.wangdao.domain.param.usage.GetUsageFeedbackListResponse;
import com.grgbanking.wangdao.domain.param.usage.SaveUsageFeedbackRequest;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UsageFeedbackConverter {

    UsageFeedback saveRequestToEntity(SaveUsageFeedbackRequest request);

    List<GetUsageFeedbackListResponse> entitiesToListResponses(List<UsageFeedback> entity);

    GetUsageFeedbackListResponse entityToDetailResponse(UsageFeedback entity);
}
