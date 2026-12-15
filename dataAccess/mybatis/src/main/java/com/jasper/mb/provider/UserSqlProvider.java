package com.jasper.mb.provider;

import com.jasper.mb.dto.UserQuery;
import com.jasper.mb.entity.User;
import org.apache.ibatis.jdbc.SQL;

import java.util.Map;

/**
 * 知识点：MyBatis 自带的 {@link SQL} 构建器 + Provider 方法。
 *
 * <p>{@code @SelectProvider(type=..., method=...)} 会在运行时调用这里的方法拿到 SQL 字符串，
 * 再交给 LanguageDriver 解析。返回的字符串既可以是不带标签的静态 SQL，
 * 也可以是 {@code <script>...</script>} 动态 SQL（见 {@link #selectByScript}）。</p>
 *
 * <p>坑：{@code SQL} 里的 #{...} 原样保留，由后续 ParameterMapping 解析；
 * 不要在这里手工拼参数值（既破坏预编译又会 SQL 注入）。动态排序列仍必须走白名单。</p>
 */
public class UserSqlProvider {

    /** 知识点：SQL 构建器按条件拼 WHERE；#{userName} 的取值来自 Mapper 方法的参数对象。 */
    public String selectByCondition(UserQuery query) {
        return new SQL() {{
            SELECT("id, user_name, nick_name, state_cd, salary");
            FROM("mb_user");
            if (query.getUserName() != null && !query.getUserName().isEmpty()) {
                WHERE("user_name LIKE CONCAT('%', #{userName}, '%')");
            }
            if (query.getMinSalary() != null) {
                WHERE("salary >= #{minSalary}");
            }
            ORDER_BY("id");
        }}.toString();
    }

    /** 知识点：Provider 返回 {@code <script>}，让 XMLLanguageDriver 继续解析动态标签。 */
    public String selectByScript(UserQuery query) {
        return "<script>"
                + "SELECT id, user_name, nick_name, state_cd FROM mb_user "
                + "<where>"
                + "<if test='userName != null'> AND user_name LIKE CONCAT('%', #{userName}, '%')</if>"
                + "<if test='stateCd != null'> AND state_cd = #{stateCd}</if>"
                + "</where>"
                + "ORDER BY id"
                + "</script>";
    }

    public String countAll() {
        return "SELECT COUNT(*) FROM mb_user";
    }

    public String insertUser(User user) {
        return new SQL() {{
            INSERT_INTO("mb_user");
            VALUES("user_name", "#{userName}");
            VALUES("pwd", "#{pwd}");
            VALUES("state_cd", "#{stateCd}");
            VALUES("created_at", "CURRENT_TIMESTAMP");
        }}.toString();
    }

    /** 知识点：Mapper 方法的多个 @Param 会被打包成 Map 传给 Provider。 */
    public String updateNickName(Map<String, Object> params) {
        return "UPDATE mb_user SET nick_name = #{nickName} WHERE id = #{id}";
    }

    public String deleteById(Long id) {
        return "DELETE FROM mb_user WHERE id = #{id}";
    }
}
