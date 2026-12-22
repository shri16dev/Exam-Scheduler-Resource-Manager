package com.srikar_dev.ExamSchedulerResourceManager.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.*;
import org.springframework.core.env.Environment;

import javax.sql.DataSource;
import java.net.URI;

@Configuration
public class DataSourceConfig {
    @Bean
    @Primary
    public DataSource dataSource(Environment env) {
        String url=env.getProperty("SPRING_DATASOURCE_URL");
        String user=env.getProperty("SPRING_DATASOURCE_USERNAME");
        String password=env.getProperty("SPRING_DATASOURCE_PASSWORD");
        if(url==null||url.isBlank()) {
            String databaseUrl=env.getProperty("DATABASE_URL");
            if(databaseUrl!=null&&databaseUrl.startsWith("postgres")) {
                URI uri=URI.create(databaseUrl);
                String host=uri.getHost();
                int port=uri.getPort()<0?5432:uri.getPort();
                String db=uri.getPath().startsWith("/")?uri.getPath().substring(1):uri.getPath();
                url="jdbc:postgresql://"+host+":"+port+"/"+db;
                if(uri.getUserInfo()!=null) {
                    String[] parts=uri.getUserInfo().split(":",2);
                    user=parts[0];
                    if(parts.length>1) password=parts[1];
                }
            }
        }
        if(url==null||url.isBlank()) {
            String host=env.getProperty("DB_HOST","localhost");
            String port=env.getProperty("DB_PORT","5432");
            String db=env.getProperty("DB_NAME","exam_scheduler");
            url="jdbc:postgresql://"+host+":"+port+"/"+db;
            user=env.getProperty("DB_USERNAME","postgres");
            password=env.getProperty("DB_PASSWORD","postgres");
        }
        HikariDataSource ds=new HikariDataSource();
        ds.setJdbcUrl(url);
        ds.setUsername(user);
        ds.setPassword(password);
        ds.setMaximumPoolSize(10);
        ds.setMinimumIdle(2);
        ds.setPoolName("exam-scheduler");
        return ds;
    }
}
