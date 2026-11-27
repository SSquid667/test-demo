package com.xingqiu.Configuration;
import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
//配置MP内置的分页插件MybatisPlusInterceptor
@Configuration//表明配置类!!!
public class MybatisPlusConfig {
    @Bean//将拦截器交给Spring管理！！！
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor i = new MybatisPlusInterceptor();//创建 MybatisPlusInterceptor 总拦截器，里面加入分页内部插件 PaginationInnerInterceptor；它基于 MyBatis 插件机制拦截 SQL 执行，识别分页查询，自动生成 count 统计语句，并且给原始查询 SQL 拼接分页 limit
        i.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));//向总拦截器中添加分页内部拦截器PaginationInnerInterceptor，这一步是分页查询生效的关键
        return i;
    }
}