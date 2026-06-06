package com.example.bio;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.util.EntityUtils;
import org.elasticsearch.client.Request;
import org.elasticsearch.client.Response;
import org.elasticsearch.client.ResponseException;
import org.elasticsearch.client.RestClient;

import java.io.IOException;

/**
 * Talks to the bio downstream over the low-level Elasticsearch {@link RestClient}. The client throws
 * {@link ResponseException} (an {@link IOException}) for any non-2xx response; we split that into a
 * recordable {@link BioQueryException} (5xx) vs a non-recordable {@link BioQueryClientErrorException}
 * (4xx), so the consumer's circuit breaker only opens on genuine downstream failures.
 */
public class BioQueryClientImpl implements BioQueryClient {

    private final RestClient restClient;
    private final ObjectMapper mapper;

    public BioQueryClientImpl(RestClient restClient, ObjectMapper mapper) {
        this.restClient = restClient;
        this.mapper = mapper;
    }

    @Override
    public ProcessResponse process(ProcessRequest request) {
        try {
            Request req = new Request("POST", "/process");
            req.setJsonEntity(mapper.writeValueAsString(request));
            Response response = restClient.performRequest(req);
            String body = EntityUtils.toString(response.getEntity());
            return mapper.readValue(body, ProcessResponse.class);
        } catch (ResponseException e) {
            int status = e.getResponse().getStatusLine().getStatusCode();
            if (status >= 500) {
                throw new BioQueryException("bio downstream " + status + " for id=" + request.id(), e);
            }
            throw new BioQueryClientErrorException(status, "bio downstream " + status + " for id=" + request.id(), e);
        } catch (IOException e) {
            throw new BioQueryException("bio downstream call failed for id=" + request.id(), e);
        }
    }
}
