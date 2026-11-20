package com.neuedu.chat;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentTransformer;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import dev.langchain4j.data.document.parser.apache.poi.ApachePoiDocumentParser;
import lombok.SneakyThrows;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileInputStream;
import java.net.URLDecoder;

/**
 * 文档转换器：doc/docx 用 POI 解析，pdf 用 PdfBox 解析，其他格式原样返回。
 * 文档 3.8.5.6
 */
@Component
public class DocumentTransformerImpl implements DocumentTransformer {
    @SneakyThrows
    @Override
    public Document transform(Document document) {
        // 获取meta信息
        Metadata metadata = document.metadata();
        // 获取文件名
        String file_name = URLDecoder.decode(metadata.getString("file_name"));
        // 获取后缀名
        String extension = FilenameUtils.getExtension(file_name);
        // 获取路径
        String url = URLDecoder.decode(metadata.getString("url"));
        // 获取输入字节流
        FileInputStream fileInputStream = FileUtils.openInputStream(new File(url));
        if ("doc".equalsIgnoreCase(extension) || "docx".equalsIgnoreCase(extension)) {
            ApachePoiDocumentParser parser = new ApachePoiDocumentParser();
            return parser.parse(fileInputStream);
        }
        if ("pdf".equalsIgnoreCase(extension)) {
            ApachePdfBoxDocumentParser parser = new ApachePdfBoxDocumentParser();
            return parser.parse(fileInputStream);
        }
        return document;
    }
}
