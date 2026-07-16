package com.example.infra;

import com.pulumi.test.PulumiTest;
import com.pulumi.test.TestResult;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class StorageResourcesTest extends AbstractInfraTest {

    @Test
    void bucketUsesDefaultPrefixAndTags() {
        TestResult result = PulumiTest.withMocks(mocks).runTest(ctx -> {
            var bucket = StorageResources.createPlaygroundBucket(ctx);

            String bucketPrefix = PulumiTest.extractValue(bucket.bucketPrefix());
            Optional<java.util.Map<String, String>> tags = PulumiTest.extractValue(bucket.tags());

            assertThat(bucketPrefix).isEqualTo("pulumi-playground-bucket-");
            assertThat(tags).isPresent();
            assertThat(tags.get())
                    .containsEntry("Environment", "dev")
                    .containsEntry("ManagedBy", "pulumi");
        });

        result.throwOnError();
    }

    @Test
    void versioningResourceIsAlsoCreated() {
        TestResult result = PulumiTest.withMocks(mocks).runTest(
                StorageResources::createPlaygroundBucket
        );

        result.throwOnError();
        // root Stack + BucketV2 + BucketVersioningV2
        assertThat(result.resources()).hasSize(3);
    }
}