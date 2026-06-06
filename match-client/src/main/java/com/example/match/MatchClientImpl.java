package com.example.match;

import com.example.match.api.MatchApi;
import com.example.match.invoker.ApiException;
import com.example.match.model.MatchApiRequest;
import com.example.match.model.MatchApiResponse;

/**
 * Adapter over the generated okhttp-gson {@link MatchApi}. Maps the hand-written {@link MatchRequest}
 * / {@link MatchResponse} DTOs to/from the generated wire models and wraps {@link ApiException} in
 * {@link MatchException} (preserving it as the cause). Classification of which failures should open
 * the breaker is left to the consumer-side error classifier.
 */
public class MatchClientImpl implements MatchClient {

    private final MatchApi matchApi;

    public MatchClientImpl(MatchApi matchApi) {
        this.matchApi = matchApi;
    }

    @Override
    public MatchResponse match(MatchRequest request) {
        try {
            MatchApiResponse response = matchApi.match(
                    new MatchApiRequest().id(request.id()).query(request.query()));
            return new MatchResponse(response.getId(), response.getStatus(), response.getScore());
        } catch (ApiException e) {
            throw new MatchException("match call failed for id=" + request.id(), e);
        }
    }
}
