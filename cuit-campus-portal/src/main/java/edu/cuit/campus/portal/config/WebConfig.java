package edu.cuit.campus.portal.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.multipart.MultipartResolver;
import org.springframework.web.multipart.support.StandardServletMultipartResolver;
import org.springframework.web.servlet.DispatcherServlet;
import org.springframework.web.servlet.config.annotation.*;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import java.util.Map;

/**
 * Spring MVC 配置类（Web 层核心配置）
 * 负责处理 HTTP 请求映射、参数解析、静态资源等
 */
@Configuration
@EnableWebMvc
@ComponentScan("edu.cuit.campus.portal")  // 启用 Spring MVC 功能（必须添加，否则 @Controller 等注解无效）
public class WebConfig implements WebMvcConfigurer {

    // 1. 配置视图解析器（如果需要 JSP 视图，可添加此配置；纯接口项目可省略）
    @Bean
    public InternalResourceViewResolver viewResolver() {
        InternalResourceViewResolver resolver = new InternalResourceViewResolver();
        resolver.setPrefix("/WEB-INF/views/");  // JSP 视图路径前缀
        resolver.setSuffix(".jsp");             // 视图后缀
        return resolver;
    }

    // 2. 配置静态资源处理（如 CSS、JS、图片等，避免被 DispatcherServlet 拦截）
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/static/**")
                .addResourceLocations("/static/");
    }

    // 3. 可选：配置消息转换器（如 JSON 解析，默认已集成 Jackson，可自定义）
    // 如果需要自定义 JSON 解析（如日期格式），可重写 extendMessageConverters 方法
    /*
    @Override
    public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        // 配置 Jackson 消息转换器，处理 JSON 序列化
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
        ObjectMapper objectMapper = new ObjectMapper();
        // 示例：全局日期格式
        objectMapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
        converter.setObjectMapper(objectMapper);
        converters.add(0, converter);  // 放在首位，优先使用
    }
    */
    /**
     * 全局跨域设置
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("http://localhost:63342")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("Content-Type")
                .maxAge(3600)
                .allowCredentials(true);
    }

    @Autowired
    private AuthInterceptor authInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/static/test.html")
                .addPathPatterns("/api/**");
    }


    // 仅保留 Multipart 解析器，依赖 web.xml 配置
    @Bean(name = "multipartResolver")
    public MultipartResolver multipartResolver() {
        return new StandardServletMultipartResolver();
    }


}
