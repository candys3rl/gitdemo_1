package edu.cuit.campus.portal.config;

import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;
import java.io.IOException;

@Configuration
// 扫描 repository 层的 Mapper 接口（你的 UserMapper 所在包）
@MapperScan("edu.cuit.campus.repository.mapper")
public class MyBatisConfig {

    // 1. 配置数据源（使用 HikariCP 连接池，性能优异）
    @Bean
    public DataSource dataSource() {
        HikariConfig config = new HikariConfig();
        config.setDriverClassName("com.mysql.cj.jdbc.Driver");
        config.setJdbcUrl("jdbc:mysql:///cuit_document?useUnicode=true&characterEncoding=utf-8");
        config.setUsername("root");
        config.setPassword("root");
        config.setMaximumPoolSize(10);
        return new HikariDataSource(config);
    }

    // 2. 配置 SqlSessionFactory
    @Bean
    public SqlSessionFactoryBean sqlSessionFactory(DataSource dataSource) throws IOException {
        SqlSessionFactoryBean sessionFactory = new SqlSessionFactoryBean();
        sessionFactory.setDataSource(dataSource);

        // 修改为 mapper/*.xml 路径
        sessionFactory.setMapperLocations(
                new PathMatchingResourcePatternResolver()
                        .getResources("classpath:mapper/*.xml")  // 注意是 classpath: 而非 classpath*:
        );

        sessionFactory.setTypeAliasesPackage("edu.cuit.campus.entity.po");
        return sessionFactory;
    }

    // 3. 配置事务管理器（配合 @Transactional 注解使用）
    @Bean
    public PlatformTransactionManager transactionManager(DataSource dataSource) {
        // 基于 JDBC 的事务管理器，管理数据库事务
        return new DataSourceTransactionManager(dataSource);
    }
}