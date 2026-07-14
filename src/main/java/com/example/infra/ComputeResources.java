package com.example.infra;

import com.pulumi.Context;
import com.pulumi.Config;
import com.pulumi.core.Output;
import com.pulumi.aws.ec2.Instance;
import com.pulumi.aws.ec2.InstanceArgs;
import com.pulumi.aws.ec2.Ec2Functions;
import com.pulumi.aws.ec2.inputs.GetAmiArgs;
import com.pulumi.aws.ec2.inputs.GetAmiFilterArgs;

import java.util.List;

/**
 * EC2 (and later ECS/EKS/etc.) resources live here.
 */
final class ComputeResources {

    private ComputeResources() {
    }

    static Instance createPlaygroundInstance(Context ctx, Output<String> securityGroupId) {
        Config config = ctx.config();
        String instanceType = config.get("instanceType").orElse("t3.micro");

        // Look up the latest Amazon Linux 2023 AMI instead of hardcoding an AMI id,
        // which would silently go stale or break in another region.
        var latestAmazonLinux = Ec2Functions.getAmi(GetAmiArgs.builder()
                .mostRecent(true)
                .owners(List.of("amazon"))
                .filters(
                        GetAmiFilterArgs.builder()
                                .name("name")
                                .values("al2023-ami-*-x86_64")
                                .build(),
                        GetAmiFilterArgs.builder()
                                .name("architecture")
                                .values("x86_64")
                                .build()
                )
                .build());

        return new Instance("playground-instance", InstanceArgs.builder()
                .ami(latestAmazonLinux.applyValue(ami -> ami.id()))
                .instanceType(instanceType)
                .vpcSecurityGroupIds(securityGroupId.applyValue(List::of))
                .tags(java.util.Map.of(
                        "Name", "pulumi-playground-instance",
                        "Environment", "dev"
                ))
                .build());
    }
}
