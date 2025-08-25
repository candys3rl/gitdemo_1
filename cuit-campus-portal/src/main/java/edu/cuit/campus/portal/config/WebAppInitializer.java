package edu.cuit.campus.portal.config;

import jakarta.servlet.Filter;
import jakarta.servlet.MultipartConfigElement;
import jakarta.servlet.ServletRegistration;
import org.springframework.web.filter.CharacterEncodingFilter;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

public class WebAppInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {

    // 配置根容器的配置类（如数据源、事务等非Web层配置）
    @Override
    protected Class<?>[] getRootConfigClasses() {
        return new Class[]{SpringConfig.class};
    }


    // 配置Spring MVC容器的配置类（如控制器、视图解析器等Web层配置）
    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class[]{WebConfig.class};
    }

    // 配置DispatcherServlet的映射路径
    @Override
    protected String[] getServletMappings() {
        return new String[]{"/"};
    }

    // 配置 Multipart 支持（文件上传）
    @Override
    protected void customizeRegistration(ServletRegistration.Dynamic registration) {
        String tempDir = System.getProperty("java.io.tmpdir");
        // 配置文件上传参数
        MultipartConfigElement multipartConfig = new MultipartConfigElement(
                tempDir,                  // 临时目录
                10 * 1024 * 1024,         // 单个文件最大 10MB
                50 * 1024 * 1024,         // 总请求最大 50MB
                0                         // 所有文件直接写入临时目录
        );
        registration.setMultipartConfig(multipartConfig);
    }

    // 配置字符编码过滤器（可选，解决中文乱码）
    @Override
    protected Filter[] getServletFilters() {
        CharacterEncodingFilter encodingFilter = new CharacterEncodingFilter();
        encodingFilter.setEncoding("UTF-8");
        encodingFilter.setForceEncoding(true);
        return new Filter[]{encodingFilter};
    }
}