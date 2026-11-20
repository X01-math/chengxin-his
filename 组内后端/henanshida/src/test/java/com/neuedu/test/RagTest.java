package com.neuedu.test;

import com.neuedu.App;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentTransformer;
import dev.langchain4j.data.document.loader.ClassPathDocumentLoader;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.Query;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.boot.test.context.SpringBootTest;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RAG 全链路测试：文档解析 -> 切割 -> 向量化入库(pgvector) -> 检索。
 * 文档 3.8.5.3 ~ 3.8.5.7
 */
@SpringBootTest(classes = App.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class RagTest {

    @Resource
    DataSource dataSource;

    @Resource
    EmbeddingModel embeddingModel;

    @Resource
    DocumentTransformer documentTransformer;

    @Resource(name = "pgstore")
    EmbeddingStore pgstore;

    @Resource
    ContentRetriever contentRetriever;

    @Order(1)
    @Test
    public void ingest() throws Exception {
        // 先创建/复用向量表，再清空旧数据（文档要求：重建知识库前先删除旧内容，避免存两份）
        PgVectorEmbeddingStore store = PgVectorEmbeddingStore.datasourceBuilder()
                .datasource(dataSource)
                .dimension(embeddingModel.dimension())
                .table("embedding_table")
                .createTable(true)
                .build();
        try (Connection con = dataSource.getConnection(); Statement st = con.createStatement()) {
            st.execute("DELETE FROM embedding_table");
        }

        // 加载 docs 目录下全部文档
        List<Document> docs = ClassPathDocumentLoader.loadDocuments("docs");
        assertFalse(docs.isEmpty(), "docs 目录下至少要有一个知识库文档");

        // 切割 + 向量化 + 入库
        EmbeddingStoreIngestor.builder()
                .embeddingStore(store)
                .documentSplitter(DocumentSplitters.recursive(300, 100))
                .embeddingModel(embeddingModel)
                .documentTransformer(documentTransformer)
                .build()
                .ingest(docs);

        try (Connection con = dataSource.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT count(*) FROM embedding_table")) {
            rs.next();
            assertTrue(rs.getLong(1) > 0, "入库后向量表应有数据");
        }
    }

    @Order(2)
    @Test
    public void retrieve() {
        List<Content> contents = contentRetriever.retrieve(Query.from("校规第十条是什么"));
        assertFalse(contents.isEmpty(), "检索应返回相关内容");
        assertTrue(contents.get(0).textSegment().text().contains("第十条"),
                "检索结果应包含第十条内容");
    }
}
