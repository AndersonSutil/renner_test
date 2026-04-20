package com.renner.bank;

import org.springframework.boot.SpringApplication;

public class TestBankApplication {

    static void main(String[] args) {
        SpringApplication.from(BankApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
