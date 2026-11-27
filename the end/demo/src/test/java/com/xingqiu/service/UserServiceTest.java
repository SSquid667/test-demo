package com.xingqiu.service;
import com.xingqiu.pojo.domain.User;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.util.DigestUtils;

@SpringBootTest
class UserServiceTest {
    @Resource
    private UserService userService;//依赖注入，这里的userService就是userServiceImpl类的实例对象
    @Test
    public void testAddUser(){
        User user = new User();
        user.setUserName("张伟");
        user.setUserAccount("123");
        user.setAvatarUrl("https://www.codefather.cn/_next/static/media/bcdh_avatar.b1e9883d.webp");
        user.setGender(0);
        user.setUserPassword("xxx");
        user.setPhone("123");
        user.setEmail("456");
        user.setUserStatus(0);
        Boolean result = userService.save(user);
        System.out.println(user.getId());
        Assertions.assertEquals(true,result);
    }

    @Test
    void testDigest(){
        final String SALT = "yupi";
        String newPassword = DigestUtils.md5DigestAsHex((SALT+"mypassword").getBytes());
        System.out.println(newPassword);
    }

    @Test
    void userRegister(){
        String planetCode = "1";
        long result = userService.userRegister("yupi", "", "12345678",planetCode);//密码为空
        Assertions.assertEquals(-1,result);
        result = userService.userRegister("yu", "12345678", "12345678",planetCode);//用户名不足4
        Assertions.assertEquals(-1,result);
        result = userService.userRegister("yupi", "12345678", "12345678",planetCode);//账户重复
        Assertions.assertEquals(-1,result);
        result = userService.userRegister("yupi", "12345678", "123456789",planetCode);//校验不符
        Assertions.assertEquals(-1,result);
        result = userService.userRegister("张伟是笨蛋", "12345678", "12345678",planetCode);//新数据
        Assertions.assertEquals(result<0,false);
    }
}