# pulumi-aws-java

Playground Pulumi project (Java) provisioning an S3 bucket + versioning,
a security group, and an EC2 instance on AWS.

## Structure

```
pulumi-aws-java/
├── Pulumi.yaml                  # project manifest (points at the built jar)
├── Pulumi.dev.yaml              # dev stack config (region, instance type, etc.)
├── pom.xml                      # Maven build, produces a shaded (fat) jar
└── src/main/java/com/example/infra/
    ├── App.java                 # entry point / orchestration only
    ├── StorageResources.java    # S3 bucket + versioning
    ├── NetworkResources.java    # security group
    └── ComputeResources.java    # EC2 instance, latest-AMI lookup
```

Each AWS concern (storage, network, compute) lives in its own class.
`App.java` just wires them together and exports outputs — it doesn't
define resources itself. As you add RDS, VPCs, IAM roles, etc., add a
new `XResources.java` file rather than growing an existing one.

## Prerequisites

- AWS CLI authenticated (`aws sts get-caller-identity` should succeed)
- Java 21 + Maven installed
- Pulumi CLI installed and logged in (`pulumi login` or `pulumi login --local`)

## Running it

```bash
# from inside pulumi-aws-java/
mvn -q clean package       # builds target/pulumi-aws-java.jar

pulumi stack select dev    # or: pulumi stack init dev, first time
pulumi preview              # shows what WILL be created, changes nothing
pulumi up                   # actually creates the resources (asks for confirmation)
```

After `pulumi up` succeeds:

```bash
pulumi stack output                 # see bucketName, instanceId, instancePublicIp
```

## Tearing down (important — avoid surprise charges)

```bash
pulumi destroy
```

This deletes everything Pulumi created in this stack. Confirm the
resources are gone in the AWS Console if you're not 100% sure.

## Notes

- The security group opens SSH (22) and HTTP (80) to `0.0.0.0/0` for
  convenience while learning. Tighten the CIDR to your own IP before
  leaving an instance running for any length of time.
- The AMI is looked up dynamically (latest Amazon Linux 2023) instead
  of hardcoded, so it won't silently break if you switch regions.
- `t3.micro` is Free Tier eligible in most accounts/regions — double
  check your account's Free Tier status if cost is a concern.
