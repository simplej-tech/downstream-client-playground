package com.example.social;

import com.example.social.api.SocialApi;
import com.example.social.invoker.ApiException;
import com.example.social.model.SocialApiRequest;
import com.example.social.model.SocialApiResponse;

/**
 * Adapter over the generated okhttp-gson {@link SocialApi}. Maps the hand-written {@link SocialRequest}
 * / {@link SocialResponse} DTOs to/from the generated wire models and wraps {@link ApiException} in
 * {@link SocialException} (preserving it as the cause). Classification of which failures should open
 * the breaker is left to the consumer-side error classifier.
 */
public class SocialClientImpl implements SocialClient {

    private final SocialApi socialApi;

    public SocialClientImpl(SocialApi socialApi) {
        this.socialApi = socialApi;
    }

    @Override
    public SocialResponse lookup(SocialRequest request) {
        try {
            SocialApiResponse response = socialApi.lookup(
                    new SocialApiRequest().id(request.id()).handle(request.handle()));
            return new SocialResponse(response.getId(), response.getStatus(), response.getReach());
        } catch (ApiException e) {
            throw new SocialException("social call failed for id=" + request.id(), e);
        }
    }
}
