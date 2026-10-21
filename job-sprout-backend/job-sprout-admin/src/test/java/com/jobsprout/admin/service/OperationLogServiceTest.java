package com.jobsprout.admin.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import com.jobsprout.admin.mapper.OperationLogMapper;
import com.jobsprout.common.exception.BusinessException;
import org.apache.ibatis.session.SqlSessionFactory;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.*;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.web.context.request.*;
import javax.sql.DataSource;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

/** 使用真实事务和 SQL 验证业务变更与日志原子提交，不依赖运行中的 Nacos/MySQL。 */
@SpringJUnitConfig(OperationLogServiceTest.Config.class)
class OperationLogServiceTest {
    @Configuration
    @EnableTransactionManagement
    static class Config {
        @Bean DataSource dataSource() {
            JdbcDataSource source = new JdbcDataSource();
            source.setURL("jdbc:h2:mem:operationlog;MODE=MySQL;DB_CLOSE_DELAY=-1");
            return source;
        }
        @Bean PlatformTransactionManager transactionManager(DataSource source) {
            return new DataSourceTransactionManager(source);
        }
        @Bean SqlSessionFactory sqlSessionFactory(DataSource source) throws Exception {
            MybatisConfiguration configuration = new MybatisConfiguration();
            configuration.setMapUnderscoreToCamelCase(true);
            configuration.addMapper(OperationLogMapper.class);
            MybatisSqlSessionFactoryBean factory = new MybatisSqlSessionFactoryBean();
            factory.setDataSource(source);
            factory.setConfiguration(configuration);
            return factory.getObject();
        }
        @Bean OperationLogMapper mapper(SqlSessionFactory factory) {
            return new SqlSessionTemplate(factory).getMapper(OperationLogMapper.class);
        }
        @Bean OperationLogService service(OperationLogMapper mapper) {
            return new OperationLogService(mapper);
        }
    }
    @Autowired OperationLogService service;
    @Autowired DataSource dataSource;
    JdbcTemplate jdbc;

    @BeforeEach void setup() throws Exception {
        jdbc = new JdbcTemplate(dataSource);
        jdbc.execute("DROP ALL OBJECTS");
        jdbc.execute("CREATE TABLE sys_user(id BIGINT PRIMARY KEY, username VARCHAR(50), deleted INT)");
        jdbc.update("INSERT INTO sys_user VALUES (1, 'admin-test', 0)");
        jdbc.execute("CREATE TABLE business_state(id INT PRIMARY KEY, status INT)");
        jdbc.update("INSERT INTO business_state VALUES (1, 0)");
        // 使用项目实际初始化 SQL，避免手工测试表与部署表各自演变。
        Path sqlPath = Path.of(System.getProperty("basedir", "."), "../sql/init.sql");
        String sql = Files.readString(sqlPath);
        int begin = sql.indexOf("CREATE TABLE operation_log (");
        String ddl = sql.substring(begin, sql.indexOf(";", begin) + 1);
        jdbc.execute(ddl);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setMethod("PATCH");
        request.setRequestURI("/api/admin/users/2/status");
        request.addHeader("X-User-Id", "1");
        request.addHeader("X-Role", "ADMIN");
        request.addHeader("X-Client-IP", "127.0.0.1");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }
    @AfterEach void clear() { RequestContextHolder.resetRequestAttributes(); }

    @Test void successPersistsOperatorAndBusinessChange() {
        service.execute("修改状态", "用户", 2L, "状态=1", () -> jdbc.update("UPDATE business_state SET status=1"));
        assertEquals(1, jdbc.queryForObject("SELECT status FROM business_state", Integer.class));
        assertEquals("admin-test", jdbc.queryForObject("SELECT operator_name FROM operation_log", String.class));
        assertEquals("ADMIN", jdbc.queryForObject("SELECT role FROM operation_log", String.class));
        assertEquals("用户", jdbc.queryForObject("SELECT module FROM operation_log", String.class));
        assertEquals("目标 ID=2；状态=1", jdbc.queryForObject("SELECT request_param FROM operation_log", String.class));
        assertEquals("PATCH", jdbc.queryForObject("SELECT request_method FROM operation_log", String.class));
        assertEquals("/api/admin/users/2/status", jdbc.queryForObject("SELECT request_url FROM operation_log", String.class));
        assertEquals(1, service.page(1, 10, "修改状态").getRecords().size());
        assertEquals(1, service.page(1, 10, "用户").getRecords().size());
        assertThrows(BusinessException.class, () -> service.page(1, 101, null));
    }

    @Test void toleratesExtraNullableOperatorRoleColumnInExistingDatabase() {
        jdbc.execute("ALTER TABLE operation_log ADD COLUMN operator_role VARCHAR(50) NULL");
        service.execute("审核企业", "企业", 12L, "审核=approve", () -> {});
        assertEquals("ADMIN", service.page(1, 10, null).getRecords().get(0).getRole());
    }

    @Test void failedBusinessOperationRollsBackAndDoesNotRecordSuccess() {
        assertThrows(BusinessException.class, () -> service.execute("修改状态", "用户", 2L, "状态=1", () -> {
            jdbc.update("UPDATE business_state SET status=1");
            throw new BusinessException("模拟业务失败");
        }));
        assertEquals(0, jdbc.queryForObject("SELECT status FROM business_state", Integer.class));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM operation_log", Integer.class));
    }

    @Test void logFailureRollsBackBusinessChange() {
        jdbc.execute("DROP TABLE operation_log");
        assertThrows(RuntimeException.class, () -> service.execute("修改状态", "用户", 2L, "状态=1",
                () -> jdbc.update("UPDATE business_state SET status=1")));
        assertEquals(0, jdbc.queryForObject("SELECT status FROM business_state", Integer.class));
    }

    @Test void nonAdminCannotPerformAuditedOperation() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-User-Id", "1");
        request.addHeader("X-Role", "STUDENT");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        assertThrows(BusinessException.class, () -> service.execute("修改状态", "用户", 2L, "状态=1",
                () -> jdbc.update("UPDATE business_state SET status=1")));
        assertEquals(0, jdbc.queryForObject("SELECT status FROM business_state", Integer.class));
    }
}
