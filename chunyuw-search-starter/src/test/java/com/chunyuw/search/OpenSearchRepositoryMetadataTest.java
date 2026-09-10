package com.chunyuw.search;

import com.chunyuw.search.annotation.OpenSearchDocument;
import com.chunyuw.search.annotation.OpenSearchId;
import com.chunyuw.search.repository.OpenSearchRepository;
import com.chunyuw.search.service.OpenSearchService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class OpenSearchRepositoryMetadataTest {
    @Test
    void rejectsMultipleIdsBeforeWrite() {
        Repo repo = new Repo(new FakeService());
        assertThrows(IllegalArgumentException.class, () -> repo.save(new User()));
    }

    @OpenSearchDocument(indexName = "users", createIndex = false)
    static class User {
        @OpenSearchId
        String first;
        @OpenSearchId
        String second;
    }

    static class Repo extends OpenSearchRepository<User> {
        Repo(OpenSearchService s) {
            super(s, new ObjectMapper(), User.class);
        }
    }

    static class FakeService extends OpenSearchService {
        FakeService() {
            super(null, new ObjectMapper(), 100);
        }

        @Override
        public boolean indexExists(String index) {
            return true;
        }

        @Override
        public void addDocument(String index, String id, Object document) {
            throw new AssertionError("write must not be called");
        }
    }
}
