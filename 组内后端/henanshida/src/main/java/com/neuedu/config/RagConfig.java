package com.neuedu.config;

import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

import javax.sql.DataSource;

/**
 * RAG 检索增强生成配置：pgvector 向量存储 + 内容检索器。
 * 文档 3.8.5.7
 */
@Configuration
public class RagConfig {

    @Resource
    DataSource dataSource;

    @Resource
    EmbeddingModel embeddingModel;

    // @Lazy：避免 embedding key 无效时拖垮整个应用启动；RAG 实际使用时才初始化
    @Bean(name = "pgstore")
    @Lazy
    EmbeddingStore getEmbeddingStore() {
        PgVectorEmbeddingStore store = PgVectorEmbeddingStore.datasourceBuilder()
                .datasource(dataSource)
                .dimension(embeddingModel.dimension())
                .table("embedding_table")
                .build();
        return store;
    }

    @Bean
    @Lazy
    ContentRetriever getContentRetriever(@Qualifier("pgstore") EmbeddingStore embeddingStore) {
        ContentRetriever retriever = EmbeddingStoreContentRetriever
                .builder()
                .embeddingModel(embeddingModel)
                .embeddingStore(embeddingStore)
                .maxResults(5)
                .minScore(0.5)
                .build();
        return retriever;
    }
}
