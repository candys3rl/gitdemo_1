package edu.cuit.campus.portal.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
@PropertySource("classpath:application.properties") // 显式加载配置文件
@ComponentScan({
        "edu.cuit.campus.portal.controller",
        "edu.cuit.campus.portal.service"
})
@Import({MyBatisConfig.class, MultipartConfig.class})
@EnableTransactionManagement
public class SpringConfig {

    @Autowired
    private Environment env;


    @PostConstruct
    public void init() throws IOException {
        String uploadDir = env.getProperty("file.upload-dir");
        Path path = Paths.get(uploadDir);

        // 检查上传目录
        if (!Files.exists(path)) {
            Files.createDirectories(path);
        }
        System.out.println("文件上传目录: " + path.toAbsolutePath());
        System.out.println("可写: " + Files.isWritable(path));

        // 检查临时目录
        String tempDir = env.getProperty("spring.servlet.multipart.location");
        System.out.println("临时目录: " + tempDir);
        System.out.println("可写: " + Files.isWritable(Paths.get(tempDir)));
    }
}