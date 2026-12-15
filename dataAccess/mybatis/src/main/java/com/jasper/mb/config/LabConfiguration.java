package com.jasper.mb.config;

import org.apache.ibatis.session.Configuration;

/**
 * 知识点：{@code <setting name="configurationFactory" value="..."/>} 需要一个
 * {@link Configuration} 的子类，用于 MyBatis 在「反序列化 Configuration」时重建实例
 * （默认实现是 {@link Configuration} 自己）。
 *
 * <p>本类只是把扩展点做成一个可被 XML 解析的合法类型，正常 CRUD 流程不会实例化它；
 * 真正的用法见 mybatis-config.xml 的 configurationFactory 注释与 README §12。</p>
 */
public class LabConfiguration extends Configuration {

    public LabConfiguration() {
        super();
    }
}
