package com.jobsprout.job.mapper;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import com.jobsprout.job.entity.JobEntity;
import com.jobsprout.job.service.impl.JobServiceImpl;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.util.ReflectionTestUtils;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** 使用 init.sql 的真实收藏表约束验证重复请求、软删除与恢复。 */
class FavoritePersistenceTest {
    @Test
    void repeatedFavoriteAndUnfavoriteRemainIdempotent() throws Exception {
        JdbcDataSource source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:favorites;MODE=MySQL;DB_CLOSE_DELAY=-1");
        JdbcTemplate jdbc = new JdbcTemplate(source);
        String sql = Files.readString(Path.of(System.getProperty("basedir", "."), "../sql/init.sql"));
        int begin = sql.indexOf("CREATE TABLE job_favorite (");
        jdbc.execute(sql.substring(begin, sql.indexOf(';', begin) + 1));
        MybatisConfiguration config = new MybatisConfiguration();
        config.setMapUnderscoreToCamelCase(true);
        config.addMapper(JobFavoriteMapper.class);
        MybatisSqlSessionFactoryBean factory = new MybatisSqlSessionFactoryBean();
        factory.setConfiguration(config);
        factory.setDataSource(source);
        var mapper = new SqlSessionTemplate(factory.getObject()).getMapper(JobFavoriteMapper.class);
        JobMapper jobs = mock(JobMapper.class);
        when(jobs.selectById(20L)).thenReturn(new JobEntity());
        var service = new JobServiceImpl(mock(CompanyMapper.class), mapper, mock(JobApplyMapper.class));
        ReflectionTestUtils.setField(service, "baseMapper", jobs);
        service.setFavorite(3L, 20L, true);
        service.setFavorite(3L, 20L, true);
        assertTrue(service.isFavorited(3L, 20L));
        service.setFavorite(3L, 20L, false);
        service.setFavorite(3L, 20L, false);
        assertFalse(service.isFavorited(3L, 20L));
        service.setFavorite(3L, 20L, true);
        assertTrue(service.isFavorited(3L, 20L));
        assertFalse(service.isFavorited(4L, 20L));
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM job_favorite", Integer.class));
    }
}
