package com.example.infra;

import com.pulumi.Context;
import com.pulumi.Pulumi;
import com.pulumi.aws.ec2.Instance;
import com.pulumi.aws.s3.BucketV2;

public class App {

    public static void main(String[] args) {
        Pulumi.run(App::stack);
    }

    private static void stack(Context ctx) {
        // --- S3 ---
        BucketV2 bucket = StorageResources.createPlaygroundBucket(ctx);

        // --- Networking (security group for the instance) ---
        var securityGroup = NetworkResources.createWebSecurityGroup(ctx);

        // --- EC2 ---
        Instance instance = ComputeResources.createPlaygroundInstance(ctx, securityGroup.id());

        // --- Outputs (printed after `pulumi up`, viewable via `pulumi stack output`) ---
        ctx.export("bucketName", bucket.bucket());
        ctx.export("instanceId", instance.id());
        ctx.export("instancePublicIp", instance.publicIp());
    }
}
