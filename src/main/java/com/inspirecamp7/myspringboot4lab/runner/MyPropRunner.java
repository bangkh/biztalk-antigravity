package com.inspirecamp7.myspringboot4lab.runner;

import com.inspirecamp7.myspringboot4lab.config.MyEnvironment;
import com.inspirecamp7.myspringboot4lab.properties.MyPropProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class MyPropRunner implements ApplicationRunner {
    private static final Logger logger = LoggerFactory.getLogger(MyPropRunner.class);

    @Value("${myprop.username}")
    private String username;

    @Value("${myprop.port}")
    private int port;

    private final MyPropProperties properties;
    private final MyEnvironment myEnvironment;

    public MyPropRunner(MyPropProperties properties, MyEnvironment myEnvironment) {
        this.properties = properties;
        this.myEnvironment = myEnvironment;
    }

    @Override
    public void run(ApplicationArguments args) {
        logger.info("@Value username = {}", username);
        logger.debug("@Value port = {}", port);
        logger.info("@ConfigurationProperties username = {}", properties.getUsername());
        logger.debug("@ConfigurationProperties port = {}", properties.getPort());
        logger.info("현재 Profile 환경 = {}", myEnvironment.getMode());
    }
}
