package com.example.infra;

import com.pulumi.aws.ec2.outputs.SecurityGroupEgress;
import com.pulumi.aws.ec2.outputs.SecurityGroupIngress;
import com.pulumi.test.PulumiTest;
import com.pulumi.test.TestResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

class NetworkResourcesTest extends AbstractInfraTest {

    @Test
    void allowsSshAndHttpInboundAndAllOutbound() {
        TestResult result = PulumiTest.withMocks(mocks).runTest(ctx -> {
            var sg = NetworkResources.createWebSecurityGroup(ctx);

            List<SecurityGroupIngress> ingress = PulumiTest.extractValue(sg.ingress());
            List<SecurityGroupEgress> egress = PulumiTest.extractValue(sg.egress());

            assertThat(ingress)
                    .extracting(SecurityGroupIngress::protocol, SecurityGroupIngress::fromPort, SecurityGroupIngress::toPort)
                    .containsExactlyInAnyOrder(
                            tuple("tcp", 22, 22),
                            tuple("tcp", 80, 80)
                    );
            assertThat(ingress)
                    .allSatisfy(rule -> assertThat(rule.cidrBlocks()).containsExactly("0.0.0.0/0"));

            assertThat(egress).hasSize(1);
            assertThat(egress.get(0).protocol()).isEqualTo("-1");
            assertThat(egress.get(0).cidrBlocks()).containsExactly("0.0.0.0/0");
        });

        result.throwOnError();
    }

    @Test
    void isTaggedAsDevEnvironment() {
        TestResult result = PulumiTest.withMocks(mocks).runTest(ctx -> {
            var sg = NetworkResources.createWebSecurityGroup(ctx);
            var tags = PulumiTest.extractValue(sg.tags());

            assertThat(tags).isPresent();
            assertThat(tags.get()).containsEntry("Environment", "dev");
        });

        result.throwOnError();
    }
}