package config;

import org.springframework.context.annotation.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.init.DatabasePopulatorUtils;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import javax.sql.DataSource;

@ComponentScan(basePackages = {"repositories", "utils", "controllers", })
@PropertySource("classpath:application.properties")
public class Config {

    @Bean
    public JdbcClient jdbcClient(DataSource dataSource) {
        var populator = new ResourceDatabasePopulator(new ClassPathResource("schema.sql"));
        DatabasePopulatorUtils.execute(populator, dataSource);

        return JdbcClient.create(dataSource);
    }

}