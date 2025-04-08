package com.example.springboot101.service.impl;

import com.example.springboot101.repository.MerchantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;

@Service
public class DatabaseInitializationService implements CommandLineRunner {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private MerchantRepository merchantRepository;

    @Override
    public void run(String... args) {
        if (merchantRepository.count() == 0) {
            // 如果数据库为空，则执行初始化脚本
            ResourceDatabasePopulator resourceDatabasePopulator = new ResourceDatabasePopulator(false, false, "UTF-8", new ClassPathResource("data.sql"));
            resourceDatabasePopulator.execute(dataSource);
        }
    }
}