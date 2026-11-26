package jasper;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.DataSourceConfig;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.config.builder.CustomFile;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;
import com.baomidou.mybatisplus.generator.keywords.MySqlKeyWordsHandler;

import java.util.Collections;

/**
 * MyBatis-Plus 代码生成器：一次产出完整四层骨架。
 *
 * <p>3.5.9+ 起官方把通用 CRUD 抽象由 IService 迁移到 IRepository，因此这里把
 * 「业务」与「数据访问」彻底拆开：
 *
 * <ul>
 *   <li>内置 service / serviceImpl 模板 → 业务 Service 接口与实现（不继承任何 MP 接口）</li>
 *   <li>InjectionConfig 自定义模板 → Repository 接口与实现（IRepository / CrudRepository）</li>
 *   <li>Controller 只注入业务 Service</li>
 * </ul>
 *
 * <p>生成结果的分层：{@code Controller -> Service(业务) -> Repository(数据) -> Mapper}。
 */
public class Generator {

    private static final String JDBC_URL = "jdbc:mysql://127.0.0.1:3307/java-lab";
    private static final String JDBC_USERNAME = "root";
    private static final String JDBC_PASSWORD = "passwd";

    public static final String USER_HOME = System.getProperty("user.home");
    public static final String PROJECT_PATH = USER_HOME + "/code/java/person/java-lab";
    public static final String PARENT_PACKAGE = "generator";
    public static final String TABLE_NAME = "sys_user_role";

    private static final String JAVA_OUTPUT_DIR = PROJECT_PATH + "/src/main/java";
    private static final String XML_OUTPUT_DIR = PROJECT_PATH + "/src/main/resources/mappers";
    private static final String AUTHOR = "jasper";
    private static final String COMMENT_DATE_PATTERN = "yyyy-MM-dd";

    private static final String PACKAGE_ENTITY = "models.entity";
    private static final String PACKAGE_CONTROLLER = "controller";
    private static final String PACKAGE_MAPPER = "mapper";
    private static final String PACKAGE_SERVICE = "service";
    private static final String PACKAGE_SERVICE_IMPL = "service.impl";
    private static final String PACKAGE_REPOSITORY = "repository";
    private static final String PACKAGE_REPOSITORY_IMPL = "repository.impl";

    private static final String SERVICE_FILE_NAME_FORMAT = "I%sService";
    private static final String SERVICE_IMPL_FILE_NAME_FORMAT = "%sServiceImpl";
    private static final String REPOSITORY_FILE_NAME_FORMAT = "I%sRepository";
    private static final String REPOSITORY_IMPL_FILE_NAME_FORMAT = "%sRepository";

    private static final String REPOSITORY_TEMPLATE = "/templates/repository.java.ftl";
    private static final String REPOSITORY_IMPL_TEMPLATE = "/templates/repositoryImpl.java.ftl";
    private static final String JAVA_FILE_SUFFIX = ".java";

    private static final String KEY_REPOSITORY_PACKAGE = "repositoryPackage";
    private static final String KEY_REPOSITORY_IMPL_PACKAGE = "repositoryImplPackage";
    private static final String KEY_REPOSITORY_NAME = "repositoryName";
    private static final String KEY_REPOSITORY_IMPL_NAME = "repositoryImplName";

    private static final String GENERATION_DONE_MESSAGE = "代码生成完成！输出路径：" + PROJECT_PATH;

    /** 数据源配置 */
    private static final DataSourceConfig.Builder DATA_SOURCE_CONFIG =
            new DataSourceConfig.Builder(JDBC_URL, JDBC_USERNAME, JDBC_PASSWORD)
                    .keyWordsHandler(new MySqlKeyWordsHandler());

    private Generator() {
    }

    public static void main(String[] args) {
        FastAutoGenerator.create(DATA_SOURCE_CONFIG)
                .globalConfig(builder -> builder.author(AUTHOR)
                        .commentDate(COMMENT_DATE_PATTERN)
                        // Java 代码的输出根目录（不包含 src/main/java）
                        .outputDir(JAVA_OUTPUT_DIR)
                        .disableOpenDir())
                .packageConfig(builder -> builder.parent(PARENT_PACKAGE)
                        .entity(PACKAGE_ENTITY)
                        .controller(PACKAGE_CONTROLLER)
                        .mapper(PACKAGE_MAPPER)
                        .service(PACKAGE_SERVICE)
                        .serviceImpl(PACKAGE_SERVICE_IMPL)
                        // 将 XML 导出到 resources 目录
                        .pathInfo(Collections.singletonMap(OutputFile.xml, XML_OUTPUT_DIR)))
                .strategyConfig(builder -> {
                    builder.addInclude(TABLE_NAME);
                    builder.entityBuilder().enableLombok().enableTableFieldAnnotation();
                    // 内置 service/serviceImpl 模板产出业务层，文件名与 MP 的通用 CRUD 接口彻底区分
                    builder.serviceBuilder()
                            .formatServiceFileName(SERVICE_FILE_NAME_FORMAT)
                            .formatServiceImplFileName(SERVICE_IMPL_FILE_NAME_FORMAT);
                    builder.controllerBuilder().enableRestStyle();
                })
                .injectionConfig(builder -> builder
                        .beforeOutputFile((tableInfo, objectMap) -> {
                            objectMap.put(KEY_REPOSITORY_PACKAGE, fullPackage(PACKAGE_REPOSITORY));
                            objectMap.put(KEY_REPOSITORY_IMPL_PACKAGE,
                                    fullPackage(PACKAGE_REPOSITORY_IMPL));
                            objectMap.put(KEY_REPOSITORY_NAME,
                                    String.format(REPOSITORY_FILE_NAME_FORMAT,
                                            tableInfo.getEntityName()));
                            objectMap.put(KEY_REPOSITORY_IMPL_NAME,
                                    String.format(REPOSITORY_IMPL_FILE_NAME_FORMAT,
                                            tableInfo.getEntityName()));
                        })
                        // 额外输出 Repository 接口与实现，构成数据访问层
                        .customFile(customFile(REPOSITORY_TEMPLATE, PACKAGE_REPOSITORY,
                                REPOSITORY_FILE_NAME_FORMAT))
                        .customFile(customFile(REPOSITORY_IMPL_TEMPLATE, PACKAGE_REPOSITORY_IMPL,
                                REPOSITORY_IMPL_FILE_NAME_FORMAT)))
                .templateEngine(new FreemarkerTemplateEngine())
                .execute();

        System.out.println(GENERATION_DONE_MESSAGE);
    }

    private static CustomFile customFile(
            String templatePath, String subPackage, String nameFormat) {
        return new CustomFile.Builder()
                .formatNameFunction(tableInfo ->
                        String.format(nameFormat, tableInfo.getEntityName()))
                .fileName(JAVA_FILE_SUFFIX)
                .templatePath(templatePath)
                .filePath(outputPath(subPackage))
                .enableFileOverride()
                .build();
    }

    private static String fullPackage(String subPackage) {
        return PARENT_PACKAGE + "." + subPackage;
    }

    private static String outputPath(String subPackage) {
        return JAVA_OUTPUT_DIR + "/" + PARENT_PACKAGE.replace('.', '/') + "/" + subPackage;
    }
}
