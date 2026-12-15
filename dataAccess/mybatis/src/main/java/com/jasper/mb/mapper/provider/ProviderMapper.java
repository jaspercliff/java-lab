package com.jasper.mb.mapper.provider;

import com.jasper.mb.dto.UserQuery;
import com.jasper.mb.entity.User;
import com.jasper.mb.provider.UserSqlProvider;
import org.apache.ibatis.annotations.DeleteProvider;
import org.apache.ibatis.annotations.InsertProvider;
import org.apache.ibatis.annotations.Lang;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.annotations.UpdateProvider;
import org.apache.ibatis.scripting.xmltags.XMLLanguageDriver;

import java.util.List;

/**
 * 知识点：{@code @XxxProvider} 把 SQL 生成逻辑搬到 Java 类里（动态 SQL 的第三种写法：
 * XML 标签 / 注解 {@code <script>} / Provider）。
 *
 * <p>Provider 方法的参数绑定规则（坑）：Mapper 方法只有一个参数时，Provider 方法可以声明
 * 为同一个类型；多个 @Param 参数会被打包成 {@code MapperMethod.ParamMap}，此时 Provider
 * 方法要声明一个 {@code Map<String,Object>} 参数；无参数方法则声明零参数。</p>
 */
public interface ProviderMapper {

    @SelectProvider(type = UserSqlProvider.class, method = "selectByCondition")
    List<User> selectByCondition(UserQuery query);

    /** 知识点：Provider 也能返回 {@code <script>} 字符串，配合 @Lang 再走 XMLLanguageDriver。 */
    @Lang(XMLLanguageDriver.class)
    @SelectProvider(type = UserSqlProvider.class, method = "selectByScript")
    List<User> selectByScript(UserQuery query);

    @SelectProvider(type = UserSqlProvider.class, method = "countAll")
    long countAll();

    @InsertProvider(type = UserSqlProvider.class, method = "insertUser")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insert(User user);

    @UpdateProvider(type = UserSqlProvider.class, method = "updateNickName")
    int updateNickName(@Param("id") Long id, @Param("nickName") String nickName);

    @DeleteProvider(type = UserSqlProvider.class, method = "deleteById")
    int deleteById(Long id);
}
