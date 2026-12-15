package com.jasper.mb;

import static org.assertj.core.api.Assertions.assertThatCode;

import com.jasper.mb.demo.MybatisKnowledgeDemo;

import org.junit.jupiter.api.Test;

/** 知识点：保证「可运行的演示入口」不是摆设 —— 直接把 {@link MybatisKnowledgeDemo#main} 跑一遍。 main 内部会重置数据库、依次执行九个知识点的查询/写入/缓存/插件演示。 */
class KnowledgeDemoTest {

    @Test
    void mainRunsEndToEnd() {
        assertThatCode(() -> MybatisKnowledgeDemo.main(new String[0])).doesNotThrowAnyException();
    }
}
