package com.example.infra;

import com.pulumi.Context;
import com.pulumi.Config;
import com.pulumi.aws.s3.BucketV2;
import com.pulumi.aws.s3.BucketV2Args;
import com.pulumi.aws.s3.BucketVersioningV2;
import com.pulumi.aws.s3.BucketVersioningV2Args;
import com.pulumi.aws.s3.inputs.BucketVersioningV2VersioningConfigurationArgs;

/**
 * Anything S3-related lives here. Keeping storage separate from compute
 * makes it obvious where to look when you're only touching buckets.
 */
final class StorageResources {

    private StorageResources() {
    }

    static BucketV2 createPlaygroundBucket(Context ctx) {
        Config config = ctx.config();
        String prefix = config.get("bucketNamePrefix").orElse("pulumi-playground-bucket");

        // Note: bucket names must be globally unique across ALL of AWS.
        // Pulumi will auto-suffix this prefix with a random string unless
        // you set an explicit "bucket" name yourself.
        BucketV2 bucket = new BucketV2("playground-bucket", BucketV2Args.builder()
                .bucketPrefix(prefix + "-")
                .tags(java.util.Map.of(
                        "Environment", "dev",
                        "ManagedBy", "pulumi"
                ))
                .build());

        // Versioning as a separate resource is the modern aws provider pattern
        // (it used to be a nested block on the bucket itself).
        new BucketVersioningV2("playground-bucket-versioning", BucketVersioningV2Args.builder()
                .bucket(bucket.id())
                .versioningConfiguration(BucketVersioningV2VersioningConfigurationArgs.builder()
                        .status("Enabled")
                        .build())
                .build());

        return bucket;
    }
}
