package com.jasper.mb;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.session.SqlSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.jasper.mb.dto.UserQuery;
import com.jasper.mb.entity.User;
import com.jasper.mb.entity.UserStatus;
import com.jasper.mb.mapper.UserMapper;

/** 知识点：动态 SQL 全标签（if / choose / where / set / trim / foreach / bind / sql+include） 与 OGNL、#{} / ${} 的真实行为。 */
class DynamicSqlTest {

    @BeforeEach
    void reset() {
        Bootstrap.resetDb();
    }

    @Test
    void ifWhereBindAndOgnlStringComparison() {
        try (SqlSession session = Bootstrap.newFactory().openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);

            // 空条件：<include activeOnly> + <choose><otherwise> 排除 dept_id IS NULL 的 frank
            assertThat(mapper.selectByCondition(new UserQuery())).hasSize(5);

            UserQuery byName = new UserQuery();
            byName.setUserName("alice");
            assertThat(mapper.selectByCondition(byName)).extracting(User::getUserName).containsExactly("alice");

            // <bind> 生成 LIKE '%...%'，匹配 user_name 或 nick_name
            UserQuery byKeyword = new UserQuery();
            byKeyword.setKeyword("a");
            assertThat(mapper.selectByCondition(byKeyword))
                    .allSatisfy(u -> assertThat(u.getUserName() + u.getNickName()).contains("a"));

            // OGNL 坑：必须写 'A'.toString()（或 "A"），写成 'A' 是 char，恒为 false
            UserQuery active = new UserQuery();
            active.setStateCd("A");
            assertThat(mapper.selectByCondition(active))
                    .hasSize(3)
                    .allSatisfy(u -> assertThat(u.getStateCd()).isEqualTo(UserStatus.ACTIVE));

            UserQuery disabled = new UserQuery();
            disabled.setStateCd("D");
            // 条件不成立 → 不会拼 state_cd 过滤，结果仍是 5 条
            assertThat(mapper.selectByCondition(disabled)).hasSize(5);
        }
    }

    @Test
    void chooseForeachTrimAndRawOrder() {
        try (SqlSession session = Bootstrap.newFactory().openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);

            UserQuery chooseActive = new UserQuery();
            chooseActive.setOnlyActive(true);
            assertThat(mapper.selectByChoose(chooseActive)).hasSize(4);

            UserQuery chooseDisabled = new UserQuery();
            chooseDisabled.setStateCd("D");
            assertThat(mapper.selectByChoose(chooseDisabled)).extracting(User::getUserName).containsExactly("carol");

            assertThat(mapper.selectByChoose(new UserQuery())).hasSize(5);

            // <foreach> IN 查询
            assertThat(mapper.selectByForeachIds(List.of(1L, 3L, 5L))).hasSize(3);

            // <foreach> 遍历 Map：index=key、item=value，${k} 拼列名（仅内部白名单可用）
            UserQuery withMap = new UserQuery();
            Map<String, Object> extra = new HashMap<>();
            extra.put("del_flag", 0);
            withMap.setExtra(extra);
            assertThat(mapper.selectByCondition(withMap)).hasSize(5);

            // ${} 排序列：调用方必须做白名单校验
            assertThat(mapper.selectByRawOrder("user_name ASC")).extracting(User::getUserName).startsWith("alice");

            // <trim> 可选列插入 + useGeneratedKeys 回填
            User selective = new User();
            selective.setUserName("selective");
            selective.setStateCd(UserStatus.ACTIVE);
            assertThat(mapper.insertSelective(selective)).isEqualTo(1);
            assertThat(selective.getId()).isNotNull();
            assertThat(mapper.selectById(selective.getId()).getEmail()).isNull();

            // <set> 动态更新
            User patch = new User();
            patch.setId(1L);
            patch.setEmail("new@lab.com");
            patch.setSalary(new BigDecimal("12345.67"));
            assertThat(mapper.updateSelective(patch)).isEqualTo(1);
            User updated = mapper.selectById(1L);
            assertThat(updated.getEmail()).isEqualTo("new@lab.com");
            assertThat(updated.getSalary()).isEqualByComparingTo("12345.67");
            session.commit();
        }
    }

    @Test
    void foreachBatchInsertAndDelete() {
        try (SqlSession session = Bootstrap.newFactory().openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);
            int before = mapper.countAll();

            User a = new User();
            a.setUserName("batch-a");
            a.setPwd("p");
            a.setStateCd(UserStatus.ACTIVE);
            a.setSalary(BigDecimal.ONE);
            User b = new User();
            b.setUserName("batch-b");
            b.setPwd("p");
            b.setStateCd(UserStatus.DISABLED);
            b.setSalary(BigDecimal.TEN);

            mapper.batchInsert(List.of(a, b));
            assertThat(mapper.countAll()).isEqualTo(before + 2);

            assertThat(mapper.deleteByIds(List.of(1L, 2L))).isEqualTo(2);
            assertThat(mapper.countAll()).isEqualTo(before);
            session.commit();
        }
    }
}
