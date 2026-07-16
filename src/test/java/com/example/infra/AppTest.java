package com.example.infra;

import com.pulumi.test.PulumiTest;
import com.pulumi.test.TestResult;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AppTest extends AbstractInfraTest {

    @Test
    void stackExportsBucketNameInstanceIdAndPublicIp() {
        TestResult result = PulumiTest.withMocks(mocks).runTest(App::stack);
        result.throwOnError();

        String bucketName = PulumiTest.extractValue(result.output("bucketName", String.class));
        String instanceId = PulumiTest.extractValue(result.output("instanceId", String.class));
        String instancePublicIp = PulumiTest.extractValue(result.output("instancePublicIp", String.class));

        assertThat(bucketName).startsWith("pulumi-playground-bucket-");
        assertThat(instanceId).isEqualTo("playground-instance_id");
        assertThat(instancePublicIp).isEqualTo("203.0.113.10");
    }

    @Test
    void stackRegistersAllFourResources() {
        TestResult result = PulumiTest.withMocks(mocks).runTest(App::stack);
        result.throwOnError();

        // root Stack + BucketV2 + BucketVersioningV2 + SecurityGroup + Instance
        assertThat(result.resources()).hasSize(5);
    }
}
