package com.example.infra;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import com.pulumi.test.Mocks;

public class TestMocks implements Mocks {

    @Override
    public CompletableFuture<ResourceResult> newResourceAsync(ResourceArgs args) {
        var state = new HashMap<String, Object>();
        if (args.inputs != null) {
            state.putAll(args.inputs);
        }

        String id = args.name + "_id";

        switch (args.type) {
                     case "aws:s3/bucketV2:BucketV2" -> {
                String prefix = (String) state.getOrDefault("bucketPrefix", "bucket-");
                String bucketName = prefix + "abc123";
                state.put("bucket", bucketName);
                state.put("arn", "arn:aws:s3:::" + bucketName);
                id = bucketName;
            }
            case "aws:ec2/instance:Instance" -> {
                state.put("publicIp", "203.0.113.10");
                state.put("privateIp", "10.0.0.10");
                state.put("arn", "arn:aws:ec2:us-east-1:123456789012:instance/" + id);
            }
            case "aws:ec2/securityGroup:SecurityGroup" -> {
                state.put("arn", "arn:aws:ec2:us-east-1:123456789012:security-group/" + id);
            }

            default -> {
                // For other resource types, we can just return the state as-is.
            }
        }
        return CompletableFuture.completedFuture(ResourceResult.of(Optional.of(id), state));
    }


    @Override
    public CompletableFuture<Map<String, Object>> callAsync(CallArgs args) {
       if ("aws:ec2/getAmi:getAmi".equals(args.token)) {
            // Return a fake AMI result for testing purposes
            return CompletableFuture.completedFuture(fakeAmiResult());
        }
        // For other calls, return an empty map
        return CompletableFuture.completedFuture(Map.of());
    }




    private static Map<String, Object> fakeAmiResult() {
        Map<String, Object> result = new HashMap<>();
        result.put("architecture", "x86_64");
        result.put("arn", "arn:aws:ec2:us-east-1::image/ami-0123456789abcdef0");
        result.put("blockDeviceMappings", List.of());
        result.put("bootMode", "uefi");
        result.put("creationDate", "2024-01-01T00:00:00.000Z");
        result.put("deprecationTime", "2026-01-01T00:00:00.000Z");
        result.put("description", "Fake AL2023 AMI for tests");
        result.put("enaSupport", true);
        result.put("hypervisor", "xen");
        result.put("id", "ami-0123456789abcdef0");
        result.put("imageId", "ami-0123456789abcdef0");
        result.put("imageLocation", "amazon/al2023-ami-test");
        result.put("imageOwnerAlias", "amazon");
        result.put("imageType", "machine");
        result.put("imdsSupport", "v2.0");
        result.put("kernelId", "");
        result.put("name", "al2023-ami-test-x86_64");
        result.put("ownerId", "137112412989");
        result.put("platform", "");
        result.put("platformDetails", "Linux/UNIX");
        result.put("productCodes", List.of());
        result.put("public", true);
        result.put("ramdiskId", "");
        result.put("rootDeviceName", "/dev/xvda");
        result.put("rootDeviceType", "ebs");
        result.put("rootSnapshotId", "snap-0123456789abcdef0");
        result.put("sriovNetSupport", "simple");
        result.put("state", "available");
        result.put("stateReason", Map.of());
        result.put("tags", Map.of());
        result.put("tpmSupport", "");
        result.put("usageOperation", "RunInstances");
        result.put("virtualizationType", "hvm");
        return result;
    }
    
}
