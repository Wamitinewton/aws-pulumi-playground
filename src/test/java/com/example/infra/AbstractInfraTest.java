package com.example.infra;

import org.junit.jupiter.api.AfterEach;

import com.pulumi.test.PulumiTest;

abstract class AbstractInfraTest {

    protected final TestMocks mocks = new TestMocks();


    @AfterEach
    void cleanUp() {

        PulumiTest.cleanup();
    }

}
