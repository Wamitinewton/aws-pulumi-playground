package com.example.infra;

import com.pulumi.Context;
import com.pulumi.aws.ec2.SecurityGroup;
import com.pulumi.aws.ec2.SecurityGroupArgs;
import com.pulumi.aws.ec2.inputs.SecurityGroupEgressArgs;
import com.pulumi.aws.ec2.inputs.SecurityGroupIngressArgs;

/**
 * Networking primitives (security groups, and later VPCs/subnets if you
 * outgrow the default VPC) live here.
 */
final class NetworkResources {

    private NetworkResources() {
    }

    static SecurityGroup createWebSecurityGroup(Context ctx) {
        return new SecurityGroup("playground-sg", SecurityGroupArgs.builder()
                .description("Allow SSH (22) and HTTP (80) inbound, all outbound")
                .ingress(
                        SecurityGroupIngressArgs.builder()
                                .protocol("tcp")
                                .fromPort(22)
                                .toPort(22)
                                // Tighten this to your own IP/CIDR before leaving it running.
                                .cidrBlocks("0.0.0.0/0")
                                .build(),
                        SecurityGroupIngressArgs.builder()
                                .protocol("tcp")
                                .fromPort(80)
                                .toPort(80)
                                .cidrBlocks("0.0.0.0/0")
                                .build()
                )
                .egress(
                        SecurityGroupEgressArgs.builder()
                                .protocol("-1")
                                .fromPort(0)
                                .toPort(0)
                                .cidrBlocks("0.0.0.0/0")
                                .build()
                )
                .tags(java.util.Map.of("Environment", "dev"))
                .build());
    }
}
