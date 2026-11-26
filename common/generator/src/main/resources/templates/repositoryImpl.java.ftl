package ${repositoryImplPackage};

import ${package.Entity}.${entity};
import ${package.Mapper}.${table.mapperName};
import ${repositoryPackage}.${repositoryName};
import com.baomidou.mybatisplus.spring.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 * <p>
 * ${table.comment!} 数据访问实现（Repository）
 * </p>
 *
 * <p>父类 CrudRepository 由 MP 注入 BaseMapper，本类只放扩展数据操作。</p>
 *
 * @author ${author}
 * @since ${date}
 */
@Repository
public class ${repositoryImplName} extends CrudRepository<${table.mapperName}, ${entity}>
        implements ${repositoryName} {

}
