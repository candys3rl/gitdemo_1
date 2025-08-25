package edu.cuit.campus.portal;

import edu.cuit.campus.portal.config.SpringConfig;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class PortalApplication {
    public static void main(String[] args) {
        // 加载 Spring 配置类，初始化容器
        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(SpringConfig.class);
        context.registerShutdownHook(); // 程序退出时优雅关闭容器
        System.out.println("应用启动成功！");
    }
}
