
import edu.cuit.campus.commons.Utils.PasswordUtils;
import edu.cuit.campus.entity.po.User;
import edu.cuit.campus.entity.po.UserFile;
import edu.cuit.campus.portal.service.UserFileService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import edu.cuit.campus.portal.config.SpringConfig;
import edu.cuit.campus.repository.mapper.UserMapper;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Date; // 确保导入的是 java.util.Date

import static org.junit.jupiter.api.Assertions.*;


// 使用 JUnit 5 的扩展（替换原来的 JUnit 4 注解）
@ExtendWith(SpringExtension.class)  // 集成 Spring 和 JUnit 5
@ContextConfiguration(classes = SpringConfig.class)  // 加载 Spring 配置
@WebAppConfiguration  // 关键：启用 Web 应用上下文，提供 ServletContext
public class MyBatisTest {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private UserFileService userFileService;
    @Test
    public void testInsertUser() {
        // 1. 构造测试用户数据
        User newUser = new User();
        newUser.setUsername("111");
        newUser.setPassword(PasswordUtils.hashPassword("123456"));
        newUser.setEmail("1111@example.com");
        newUser.setCreateTime(new Date());
        newUser.setStatus(1); // 1-正常用户

        // 2. 执行插入操作
        int affectedRows = userMapper.insert(newUser);
        System.out.println("插入影响的行数: " + affectedRows);

        // 3. 验证密码是否可匹配
        User dbUser = userMapper.selectByUsername(newUser.getUsername());
        assertTrue(PasswordUtils.checkPassword("123456", dbUser.getPassword()));
    }
    @Test
    public void testMapper() {
        System.out.println("临时目录路径: " + System.getProperty("java.io.tmpdir"));
    }
    @Test
    public void testSelectUser() {
        // 测试实际SQL执行
        User user = userMapper.selectByUsername("11");
        System.out.println(user);
    }


    @Test
    void testUploadFile() throws IOException {
        // 1. 准备测试数据
        String fileName = "test_file.txt";
        String fileContent = "This is a test file content";
        Long userId = 1L; // 假设用户ID为1

        // 2. 创建模拟文件
        MultipartFile mockFile = new MockMultipartFile(
                "file",
                fileName,
                "text/plain",
                fileContent.getBytes(StandardCharsets.UTF_8)
        );

        // 3. 调用上传方法
        UserFile uploadedFile = userFileService.uploadFile(mockFile, userId);

        // 4. 验证结果
        assertNotNull(uploadedFile.getId(), "文件ID不应为空");
        assertEquals(fileName, uploadedFile.getFileName(), "文件名不匹配");
        assertNotNull(uploadedFile.getFilePath(), "文件路径不应为空");
        assertEquals(mockFile.getSize(), uploadedFile.getFileSize(), "文件大小不匹配");
        assertEquals("text/plain", uploadedFile.getFileType(), "文件类型不匹配");
        assertNotNull(uploadedFile.getUploadTime(), "上传时间不应为空");
        assertFalse(uploadedFile.getIsFolder(), "不应是文件夹");
    }
}