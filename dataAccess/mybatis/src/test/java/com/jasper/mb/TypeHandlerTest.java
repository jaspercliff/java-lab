package com.jasper.mb;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.jasper.mb.entity.Gender;
import com.jasper.mb.entity.User;
import com.jasper.mb.entity.UserStatus;
import com.jasper.mb.mapper.UserMapper;

/**
 * 知识点：TypeHandler 全览 —— 局部指定（加密 / trim / JSON）与全局注册（枚举 code），外加 MyBatis 内置的枚举 handler。
 *
 * <ul>
 *   <li>{@code EncryptStringTypeHandler}：写入侧 Base64 编码、读取侧解码，resultMap 与 {@code #{...}} 两端都局部指定；
 *   <li>{@code TrimStringTypeHandler}：写入前 trim、读出后 trim，并用未指定 handler 的自动映射做对照；
 *   <li>{@code JsonListTypeHandler} / {@code JsonMapTypeHandler}：List / Map ↔ JSON 文本，读写两端局部指定；
 *   <li>{@code UserStatusCodeHandler}：{@code @MappedTypes + @MappedJdbcTypes} 全局注册，{@code #{stateCd}} 不写 jdbcType 也能命中；
 *   <li>{@code EnumTypeHandler} / {@code EnumOrdinalTypeHandler}：MyBatis 内置，gender_cd 存 name、gender_no 存序号。
 * </ul>
 *
 * <p>trim / 加密 / JSON 三个 handler 都<strong>不</strong>全局注册（{@code String/List/Map} 太宽泛，会污染所有同类型字段）， 只在 {@code
 * UserMapper.xml} 的 resultMap 与 {@code #{...}} 上指定。
 *
 * <p>公共夹具在 {@link #setUp()} 里插入同一条用户数据，各用例共用；{@code secret} 列留给用例自己写入， 这样写入侧 / 读取侧都能在同一行上验证。 其余 handler 同样用「Mapper 写入 +
 * 裸 JDBC 读库」的方式确认写入侧真正生效，用「裸 JDBC 写入 + Mapper 读取」确认读取侧真正生效。
 */
public class TypeHandlerTest {

    private static final String PLAIN_SECRET = "top-secret-passwd";

    private SqlSessionFactory factory;

    /** 公共夹具：每条用例前重新插入的那条用户数据的主键。 */
    private Long userId;

    @BeforeEach
    void setUp() {
        Bootstrap.resetDb();
        // 每个用例独立的 Configuration / 连接池，互不污染
        factory = Bootstrap.newFactory();

        try (SqlSession session = factory.openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);

            // insert 语句不含 secret 列，所以公共夹具里的 secret 先保持 NULL
            User user = new User();
            user.setUserName("typehandler-demo");
            user.setPwd("p");
            user.setStateCd(UserStatus.ACTIVE);
            user.setGenderCd(Gender.FEMALE);
            user.setSalary(new BigDecimal("100.00"));
            assertThat(mapper.insert(user)).isEqualTo(1);
            assertThat(user.getId()).isNotNull();
            userId = user.getId();

            session.commit();
        }
    }

    /**
     * 绕过 MyBatis 用裸 JDBC 读一列的原始值，验证 handler 真正落库的内容。
     *
     * <p>column 只能是本测试内写死的列名，不要用它接收外部输入。
     */
    private String queryRawString(String column, long id) throws SQLException {
        try (Connection conn = Bootstrap.openJdbc();
                PreparedStatement ps = conn.prepareStatement("SELECT " + column + " FROM mb_user WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                assertThat(rs.next()).isTrue();
                return rs.getString(column);
            }
        }
    }

    /** 绕过 MyBatis 直接写库：制造「库里已有、但不合 handler 约定」的原始数据，用于单独验证读取侧。 */
    private void executeRaw(String sql, Object... args) throws SQLException {
        try (Connection conn = Bootstrap.openJdbc();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) {
                ps.setObject(i + 1, args[i]);
            }
            assertThat(ps.executeUpdate()).isEqualTo(1);
        }
    }

    @Test
    public void testEncryptStringTypeHandler() throws SQLException {
        try (SqlSession session = factory.openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);

            // 读取侧对 NULL 是安全的：decode(null) 直接返回 null，不会抛异常
            assertThat(mapper.selectDetailById(userId).getSecret()).isNull();

            // 写入侧：handler 把明文编码成密文后落库
            assertThat(mapper.updateSecret(userId, PLAIN_SECRET)).isEqualTo(1);
            // 读取侧：resultMap 里同一个 handler 把密文解码回明文
            assertThat(mapper.selectDetailById(userId).getSecret()).isEqualTo(PLAIN_SECRET);

            session.commit();
        }

        // 绕过 MyBatis 用裸 JDBC 读库：库里存的必须是 Base64 密文，而不是明文
        String rawSecret;
        // 提交后再用另一条连接读，避免读到（或误以为读到）未提交的数据
        try (Connection conn = Bootstrap.openJdbc();
                PreparedStatement ps = conn.prepareStatement("SELECT secret FROM mb_user WHERE id = ?")) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                assertThat(rs.next()).isTrue();
                rawSecret = rs.getString("secret");
            }
        }

        assertThat(rawSecret)
                .isNotEqualTo(PLAIN_SECRET)
                .isEqualTo(Base64.getEncoder().encodeToString(PLAIN_SECRET.getBytes(StandardCharsets.UTF_8)));
    }

    /**
     * TrimStringTypeHandler：写入前 trim、读出后 trim，两段分开验证才不会互相掩盖。
     *
     * <p>关键对照：读取侧用 {@code selectDetailById}（resultMap 指定了 handler）会 trim； 用 {@code selectById}（resultType 自动映射、没指定
     * handler）原样返回。
     */
    @Test
    public void testTrimStringTypeHandler() throws SQLException {
        try (SqlSession session = factory.openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);

            // 写入侧：handler 在 setString 之前 trim，库里不应留下前后空格
            // 在 #{} 上局部指定 TypeHandler（写入侧）
            assertThat(mapper.updateNickName(userId, "  padded  ")).isEqualTo(1);
            session.commit();
        }
        assertThat(queryRawString("nick_name", userId)).isEqualTo("padded");

        // 读取侧：绕过 MyBatis 塞入带空格的原始数据，避免写入侧的 trim 掩盖读取侧的 trim
        executeRaw("UPDATE mb_user SET nick_name = ? WHERE id = ?", "  raw-padded  ", userId);

        try (SqlSession session = factory.openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);

            // resultMap 上局部指定的 handler 生效
            assertThat(mapper.selectDetailById(userId).getNickName()).isEqualTo("raw-padded");
            // 自动映射没有显式 handler，拿到的是原始字符串（空格还在）
            assertThat(mapper.selectById(userId).getNickName()).isEqualTo("  raw-padded  ");
        }
    }

    /**
     * JsonListTypeHandler / JsonMapTypeHandler：List / Map ↔ JSON 文本。
     *
     * <p>写入侧在 {@code #{...}} 上指定 handler，读取侧在 resultMap 上指定； 再用 resultType 自动映射做对照：List / Map 没有全局 handler，未知列会被 {@code
     * autoMappingUnknownColumnBehavior=NONE} 静默跳过。
     */
    @Test
    public void testJsonTypeHandlers() throws SQLException {
        List<String> tags = List.of("vip", "early");
        // LinkedHashMap 固定 JSON 文本的 key 顺序，便于断言裸 JDBC 读到的原始字符串
        Map<String, Object> profile = new LinkedHashMap<>();
        profile.put("city", "SZ");
        profile.put("level", 3);

        try (SqlSession session = factory.openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);

            // 写入侧：handler 把集合序列化成 JSON 文本再 setString
            assertThat(mapper.updateTags(userId, tags)).isEqualTo(1);
            assertThat(mapper.updateProfile(userId, profile)).isEqualTo(1);
            session.commit();
        }

        // 库里存的是 JSON 文本，不是 Java 对象
        assertThat(queryRawString("tags", userId)).isEqualTo("[\"vip\",\"early\"]");
        assertThat(queryRawString("profile", userId)).isEqualTo("{\"city\":\"SZ\",\"level\":3}");

        try (SqlSession session = factory.openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);

            // 读取侧：resultMap 上的 JSON handler 反序列化回集合
            User detail = mapper.selectDetailById(userId);
            assertThat(detail.getTags()).containsExactly("vip", "early");
            assertThat(detail.getProfile()).containsEntry("city", "SZ").containsEntry("level", 3);

            // 对照：自动映射时 List / Map 没有全局 handler，字段被静默跳过而不是报错
            User autoMapped = mapper.selectById(userId);
            assertThat(autoMapped.getTags()).isNull();
            assertThat(autoMapped.getProfile()).isNull();
        }
    }

    /** UserStatusCodeHandler：{@code @MappedTypes + @MappedJdbcTypes(includeNullJdbcType=true)} 的全局注册。 */
    @Test
    public void testUserStatusCodeHandler() throws SQLException {
        // 写入侧：落库的是业务 code 'A'，不是枚举名 ACTIVE，也不是序号 0
        assertThat(queryRawString("state_cd", userId)).isEqualTo("A");

        try (SqlSession session = factory.openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);

            // 读取侧：自动映射 + 全局 handler，不需要 <result typeHandler=...>
            assertThat(mapper.selectById(userId).getStateCd()).isEqualTo(UserStatus.ACTIVE);

            // updateSelective 的 #{stateCd} 同样没有 jdbcType，也走全局 handler
            User patch = new User();
            patch.setId(userId);
            patch.setStateCd(UserStatus.LOCKED);
            assertThat(mapper.updateSelective(patch)).isEqualTo(1);
            session.commit();
        }

        assertThat(queryRawString("state_cd", userId)).isEqualTo("L");
    }

    /**
     * MyBatis 内置的两种枚举 handler：{@code EnumTypeHandler} 存 name、{@code EnumOrdinalTypeHandler} 存 ordinal。
     *
     * <p>gender_no 故意映射到 {@code genderOrdinal}（而不是 genderNo），自动映射按 mapUnderscoreToCamelCase 只找 genderNo， 找不到就静默跳过；只有显式
     * resultMap 指定 EnumOrdinalTypeHandler 才能填充。
     */
    @Test
    public void testBuiltInEnumTypeHandlers() throws SQLException {
        // 写入侧：insert 的 #{genderCd} 没有显式 handler，默认 EnumTypeHandler 存 name
        assertThat(queryRawString("gender_cd", userId)).isEqualTo("FEMALE");
        // insert 不写 gender_no，所以先是 NULL
        assertThat(queryRawString("gender_no", userId)).isNull();

        // 读取侧：塞入 ordinal（1 = FEMALE，和枚举声明顺序绑定，这也是生产禁用 ordinal 的原因）
        executeRaw("UPDATE mb_user SET gender_no = ? WHERE id = ?", Gender.FEMALE.ordinal(), userId);

        try (SqlSession session = factory.openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);

            assertThat(mapper.selectDetailById(userId).getGenderCd()).isEqualTo(Gender.FEMALE);
            // 显式 resultMap 里 EnumOrdinalTypeHandler 把 1 还原成 FEMALE
            assertThat(mapper.selectDetailById(userId).getGenderOrdinal()).isEqualTo(Gender.FEMALE);
            // autoMappingUnknownColumnBehavior=NONE
            // 对照：自动映射找不到 genderNo 属性，gender_no 被静默跳过
            assertThat(mapper.selectById(userId).getGenderOrdinal()).isNull();
        }
    }
}
