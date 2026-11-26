package ${package.ServiceImpl};

import ${package.Entity}.${entity};
import ${package.Service}.${table.serviceName};
import ${repositoryPackage}.${repositoryName};
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * <p>
 * ${table.comment!} 业务实现（Service）
 * </p>
 *
 * <p>类级只读事务，写方法单独声明可回滚事务；所有持久化动作委托 ${repositoryName}。</p>
 *
 * @author ${author}
 * @since ${date}
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ${table.serviceImplName} implements ${table.serviceName} {

    private final ${repositoryName} repository;

    @Override
    public ${entity} findById(Long id) {
        return repository.getById(id);
    }

    @Override
    public List<${entity}> listAll() {
        return repository.list();
    }
}
