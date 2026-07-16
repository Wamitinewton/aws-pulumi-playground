package com.example.infra;

import com.pulumi.core.Output;
import com.pulumi.test.PulumiTest;
import com.pulumi.test.TestOptions;
import com.pulumi.test.TestResult;
import com.pulumi.test.internal.PulumiTestInternal;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ComputeResourcesTest extends AbstractInfraTest {

    @Test
    void defaultsToT3MicroWhenNoConfigIsSet() {
        TestResult result = PulumiTest.withMocks(mocks).runTest(ctx -> {
            var instance = ComputeResources.createPlaygroundInstance(ctx, Output.of("sg-12345"));

            String instanceType = PulumiTest.extractValue(instance.instanceType());
            String ami = PulumiTest.extractValue(instance.ami());
            List<String> sgIds = PulumiTest.extractValue(instance.vpcSecurityGroupIds());

            assertThat(instanceType).isEqualTo("t3.micro");
            assertThat(ami).isEqualTo("ami-0123456789abcdef0");
            assertThat(sgIds).containsExactly("sg-12345");
        });

        result.throwOnError();
    }

    @Test
    void usesInstanceTypeFromConfigWhenSet() {
        TestResult result = PulumiTestInternal.builder()
                .options(TestOptions.builder().projectName("pulumi-aws-java").build())
                .mocks(mocks)
                .config(Map.of("pulumi-aws-java:instanceType", "t3.large"))
                .build()
                .runTest(ctx -> {
                    var instance = ComputeResources.createPlaygroundInstance(ctx, Output.of("sg-12345"));
                    String instanceType = PulumiTest.extractValue(instance.instanceType());
                    assertThat(instanceType).isEqualTo("t3.large");
                });

        result.throwOnError();
    }

    @Test
    void isTaggedWithNameAndEnvironment() {
        TestResult result = PulumiTest.withMocks(mocks).runTest(ctx -> {
            var instance = ComputeResources.createPlaygroundInstance(ctx, Output.of("sg-12345"));
            var tags = PulumiTest.extractValue(instance.tags());

            assertThat(tags).isPresent();
            assertThat(tags.get())
                    .containsEntry("Name", "pulumi-playground-instance")
                    .containsEntry("Environment", "dev");
        });

        result.throwOnError();
    }
}
