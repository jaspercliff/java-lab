package ${package.Service};

import ${package.Entity}.${entity};

import java.util.List;

/**
 * <p>
 * ${table.comment!} 业务接口（Service）
 * </p>
 *
 * <p>MP 3.5.9+ 起通用 CRUD 抽象改为 IRepository / CrudRepository，业务 Service 不再继承
 * IService。本层只放参数校验、业务规则、事务边界与多步编排，数据访问一律委托
 * ${repositoryName}，不注入 Mapper、不拼 Wrapper。</p>
 *
 * @author ${author}
 * @since ${date}
 */
public interface ${table.serviceName} {

    /** 按主键查询：可在此叠加业务校验与权限判断。 */
    ${entity} findById(Long id);

    /** 列表查询：可在此做业务过滤与编排。 */
    List<${entity}> listAll();
}
