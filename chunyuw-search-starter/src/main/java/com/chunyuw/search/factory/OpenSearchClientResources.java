package com.chunyuw.search.factory;

import org.opensearch.client.RestClient;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.transport.rest_client.RestClientTransport;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;

public final class OpenSearchClientResources implements AutoCloseable {
    private final RestClientTransport transport;
    private final OpenSearchClient client;
    private final RestClient restClient;
    private final AtomicBoolean closed = new AtomicBoolean();

    OpenSearchClientResources(RestClientTransport transport) {
        this.transport = transport;
        this.client = new OpenSearchClient(transport);
        this.restClient = transport.restClient();
    }

    public OpenSearchClient client() {
        return client;
    }

    public RestClient restClient() {
        return restClient;
    }

    @Override
    public void close() throws IOException {
        if (closed.compareAndSet(false, true)) {
            transport.close();
        }
    }
}
