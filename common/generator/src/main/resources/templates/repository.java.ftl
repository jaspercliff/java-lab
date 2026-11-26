package ${repositoryPackage};

import ${package.Entity}.${entity};
import com.baomidou.mybatisplus.extension.repository.IRepository;

/**
 * <p>
 * ${table.comment!} 数据访问接口（Repository）
 * </p>
 *
 * <p>只放查询与持久化，不含业务规则、不声明事务边界；业务用例由
 * ${package.Service}.${table.serviceName} 编排。</p>
 *
 * @author ${author}
 * @since ${date}
 */
public interface ${repositoryName} extends IRepository<${entity}> {

}
